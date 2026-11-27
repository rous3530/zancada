package mx.edu.utez.zancada.data.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import mx.edu.utez.zancada.data.local.MisionEntity
import mx.edu.utez.zancada.data.local.RecorridoEntity
import mx.edu.utez.zancada.data.local.UsuarioEntity
import mx.edu.utez.zancada.data.local.ZancadaDao
import mx.edu.utez.zancada.data.remoto.LoginRequest
import mx.edu.utez.zancada.data.remoto.RecorridoDto
import mx.edu.utez.zancada.data.remoto.RegisterRequest
import mx.edu.utez.zancada.data.remoto.UpdateProfileRequest
import mx.edu.utez.zancada.data.remoto.ZancadaApiService

@OptIn(ExperimentalCoroutinesApi::class)
class ZancadaRepository(
    private val dao: ZancadaDao,
    private val api: ZancadaApiService
) {

    val usuarioActivo: Flow<UsuarioEntity?> = dao.obtenerUsuarioActivo()

    val todosLosRecorridos: Flow<List<RecorridoEntity>> = usuarioActivo.flatMapLatest { user ->
        if (user != null) dao.obtenerRecorridosPorUsuario(user.id) else flowOf(emptyList())
    }

    val favoritos: Flow<List<RecorridoEntity>> = usuarioActivo.flatMapLatest { user ->
        if (user != null) dao.obtenerFavoritosPorUsuario(user.id) else flowOf(emptyList())
    }

    val misiones: Flow<List<MisionEntity>> = dao.obtenerMisiones()

    suspend fun inicializarDatosBase() {
        val misionesActuales = dao.obtenerMisiones().firstOrNull() ?: emptyList()
        if (misionesActuales.isEmpty()) {
            val usuario = dao.obtenerUsuarioActivo().firstOrNull()
            val kmActual = usuario?.distanciaTotalKm ?: 0.0
            val misionesBase = listOf(
                MisionEntity(1, "Primeros Pasos", "Camina tus primeros 2 km", 2.0, minOf(kmActual, 2.0), kmActual >= 2.0),
                MisionEntity(2, "Explorador Urbano", "Acumula 10 km en recorridos", 10.0, minOf(kmActual, 10.0), kmActual >= 10.0),
                MisionEntity(3, "Maratonista UTEZ", "Alcanza los 42 km totales", 42.0, minOf(kmActual, 42.0), kmActual >= 42.0)
            )
            dao.guardarMisiones(misionesBase)
        }
    }

    suspend fun register(
        nombre: String,
        correo: String,
        password: String,
        edad: Int,
        pesoKg: Float
    ): Result<Unit> {
        return try {
            val response = api.register(RegisterRequest(nombre, correo, password, edad, pesoKg))
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                val entity = UsuarioEntity(
                    id = dto.id,
                    nombre = dto.nombre,
                    correo = dto.correo,
                    password = password,
                    edad = dto.edad,
                    pesoKg = dto.pesoKg,
                    distanciaTotalKm = dto.distanciaTotalKm,
                    misionesCompletadas = dto.misionesCompletadas,
                    isLoggedIn = false
                )
                dao.guardarUsuario(entity)
                Result.success(Unit)
            } else {
                Result.failure(Exception("El correo ya está registrado"))
            }
        } catch (e: Exception) {
            val existente = dao.buscarUsuarioPorCorreo(correo)
            if (existente != null) {
                return Result.failure(Exception("Este correo ya está registrado"))
            }
            val nuevoUsuario = UsuarioEntity(
                id = System.currentTimeMillis(),
                nombre = nombre,
                correo = correo,
                password = password,
                edad = edad,
                pesoKg = pesoKg,
                distanciaTotalKm = 0.0,
                misionesCompletadas = 0,
                isLoggedIn = false
            )
            dao.guardarUsuario(nuevoUsuario)
            Result.success(Unit)
        }
    }

    suspend fun login(correo: String, password: String): Result<UsuarioEntity> {
        return try {
            val response = api.login(LoginRequest(correo, password))
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                dao.cerrarTodasLasSesiones()
                val entity = UsuarioEntity(
                    id = dto.id,
                    nombre = dto.nombre,
                    correo = dto.correo,
                    password = password,
                    edad = dto.edad,
                    pesoKg = dto.pesoKg,
                    distanciaTotalKm = dto.distanciaTotalKm,
                    misionesCompletadas = dto.misionesCompletadas,
                    isLoggedIn = true
                )
                dao.guardarUsuario(entity)
                actualizarProgresoMisiones(entity.distanciaTotalKm)
                sincronizarRecorridosPendientes()
                Result.success(entity)
            } else {
                Result.failure(Exception("Correo o contraseña incorrectos"))
            }
        } catch (e: Exception) {
            val usuarioLocal = dao.buscarUsuarioPorCorreo(correo)
            if (usuarioLocal == null) {
                return Result.failure(Exception("Usuario no encontrado. Regístrate primero."))
            }
            if (usuarioLocal.password.isNotEmpty() && usuarioLocal.password != password) {
                return Result.failure(Exception("Contraseña incorrecta"))
            }

            dao.cerrarTodasLasSesiones()
            val activo = usuarioLocal.copy(isLoggedIn = true)
            dao.guardarUsuario(activo)
            actualizarProgresoMisiones(activo.distanciaTotalKm)
            Result.success(activo)
        }
    }

    suspend fun actualizarPerfil(usuario: UsuarioEntity): Result<UsuarioEntity> {
        dao.guardarUsuario(usuario.copy(isLoggedIn = true))
        return try {
            val request = UpdateProfileRequest(usuario.nombre, usuario.edad, usuario.pesoKg)
            val response = api.actualizarPerfil(usuario.id, request)
            if (response.isSuccessful) Result.success(usuario)
            else Result.failure(Exception("Error al actualizar en servidor"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cerrarSesion() {
        dao.cerrarTodasLasSesiones()
    }

    suspend fun registrarRecorridoYActualizarProgreso(
        nombreRuta: String,
        distanciaKm: Double,
        duracionSegundos: Long,
        fecha: String,
        esFavorito: Boolean
    ) {
        val usuarioActual = dao.obtenerUsuarioActivo().firstOrNull() ?: return

        val nuevoRecorrido = RecorridoEntity(
            usuarioId = usuarioActual.id,
            nombreRuta = nombreRuta,
            distanciaKm = distanciaKm,
            duracionSegundos = duracionSegundos,
            fecha = fecha,
            isFavorite = esFavorito,
            isSynced = false
        )
        dao.insertarRecorrido(nuevoRecorrido)

        val nuevaDistanciaTotal = usuarioActual.distanciaTotalKm + distanciaKm
        val misionesCompletadas = actualizarProgresoMisiones(nuevaDistanciaTotal)

        dao.guardarUsuario(
            usuarioActual.copy(
                distanciaTotalKm = nuevaDistanciaTotal,
                misionesCompletadas = misionesCompletadas,
                isLoggedIn = true
            )
        )

        sincronizarRecorridosPendientes()
    }

    private suspend fun actualizarProgresoMisiones(distanciaAcumulada: Double): Int {
        inicializarDatosBase()
        val misionesActuales = dao.obtenerMisiones().firstOrNull() ?: return 0
        var completadasCount = 0

        val actualizadas = misionesActuales.map { mision ->
            val completada = distanciaAcumulada >= mision.metaKm
            if (completada) completadasCount++
            mision.copy(
                progresoActualKm = minOf(distanciaAcumulada, mision.metaKm),
                completada = completada
            )
        }
        dao.guardarMisiones(actualizadas)
        return completadasCount
    }

    suspend fun toggleFavorito(idLocal: Long, idRemoto: Long?, nuevoEstado: Boolean) {
        dao.marcarFavorito(idLocal, nuevoEstado)
        if (idRemoto != null) {
            try {
                api.cambiarFavorito(idRemoto, nuevoEstado)
            } catch (_: Exception) { }
        }
    }

    suspend fun sincronizarRecorridosPendientes() {
        val pendientes = dao.obtenerPendientesDeSincronizar()
        android.util.Log.d("SYNC_ZANCADA", "Recorridos pendientes encontrados: ${pendientes.size}")
        for (item in pendientes) {
            try {
                val dto = RecorridoDto(
                    usuarioId = item.usuarioId,
                    nombreRuta = item.nombreRuta,
                    distanciaKm = item.distanciaKm,
                    duracionSegundos = item.duracionSegundos,
                    fecha = item.fecha,
                    isFavorite = item.isFavorite
                )
                val response = api.guardarRecorrido(dto)
                if (response.isSuccessful && response.body()?.id != null) {
                    dao.marcarComoSincronizado(item.idLocal, response.body()!!.id!!)
                    android.util.Log.d("SYNC_ZANCADA", "Sincronizado ID local ${item.idLocal} -> remoto ${response.body()!!.id}")
                } else {
                    android.util.Log.e("SYNC_ZANCADA", "Error HTTP ${response.code()}: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                android.util.Log.e("SYNC_ZANCADA", "Fallo de conexión: ${e.message}", e)
            }
        }
    }
}