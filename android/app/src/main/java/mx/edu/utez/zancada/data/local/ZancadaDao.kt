package mx.edu.utez.zancada.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ZancadaDao {


    @Query("SELECT * FROM usuarios WHERE isLoggedIn = 1 LIMIT 1")
    fun obtenerUsuarioActivo(): Flow<UsuarioEntity?>

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarUsuarioPorCorreo(correo: String): UsuarioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarUsuario(usuario: UsuarioEntity)

    @Query("UPDATE usuarios SET isLoggedIn = 0")
    suspend fun cerrarTodasLasSesiones()


    @Query("SELECT * FROM recorridos WHERE usuarioId = :usuarioId ORDER BY idLocal DESC")
    fun obtenerRecorridosPorUsuario(usuarioId: Long): Flow<List<RecorridoEntity>>

    @Query("SELECT * FROM recorridos WHERE usuarioId = :usuarioId AND isFavorite = 1 ORDER BY idLocal DESC")
    fun obtenerFavoritosPorUsuario(usuarioId: Long): Flow<List<RecorridoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecorrido(recorrido: RecorridoEntity)

    @Query("UPDATE recorridos SET isFavorite = :esFavorito WHERE idLocal = :idLocal")
    suspend fun marcarFavorito(idLocal: Long, esFavorito: Boolean)

    @Query("SELECT * FROM recorridos WHERE isSynced = 0")
    suspend fun obtenerPendientesDeSincronizar(): List<RecorridoEntity>

    @Query("UPDATE recorridos SET isSynced = 1, idRemoto = :idRemoto WHERE idLocal = :idLocal")
    suspend fun marcarComoSincronizado(idLocal: Long, idRemoto: Long)

    @Query("SELECT * FROM misiones")
    fun obtenerMisiones(): Flow<List<MisionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarMisiones(misiones: List<MisionEntity>)
}