package mx.edu.utez.zancada.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.edu.utez.zancada.ZancadaApplication
import mx.edu.utez.zancada.data.local.RecorridoEntity
import mx.edu.utez.zancada.data.repository.ZancadaRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ZancadaViewModel(private val repository: ZancadaRepository) : ViewModel() {

    val usuario = repository.usuarioActivo.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val recorridos = repository.todosLosRecorridos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val favoritos = repository.favoritos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val misiones = repository.misiones.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    init {
        viewModelScope.launch {
            repository.inicializarDatosBase()
        }
    }

    fun guardarRecorrido(
        nombreRuta: String,
        distanciaKm: Double,
        duracionSegundos: Long,
        esFavorito: Boolean
    ) {
        viewModelScope.launch {
            val fechaHoy = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            repository.registrarRecorridoYActualizarProgreso(
                nombreRuta = nombreRuta.ifBlank { "Caminata Zancada" },
                distanciaKm = distanciaKm,
                duracionSegundos = duracionSegundos,
                fecha = fechaHoy,
                esFavorito = esFavorito
            )
        }
    }

    fun alternarFavorito(recorrido: RecorridoEntity) {
        viewModelScope.launch {
            repository.toggleFavorito(
                idLocal = recorrido.idLocal,
                idRemoto = recorrido.idRemoto,
                nuevoEstado = !recorrido.isFavorite
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ZancadaApplication)
                ZancadaViewModel(app.container.repository)
            }
        }
    }

    fun guardarDatosPerfil(nombre: String, edad: Int, pesoKg: Float) {
        viewModelScope.launch {
            val actual = usuario.value
            val usuarioActualizado = actual?.copy(
                nombre = nombre.trim(),
                edad = edad,
                pesoKg = pesoKg
            ) ?: mx.edu.utez.zancada.data.local.UsuarioEntity(
                id = 1L,
                nombre = nombre.trim(),
                correo = "usuario@utez.edu.mx",
                edad = edad,
                pesoKg = pesoKg,
                distanciaTotalKm = 0.0,
                misionesCompletadas = 0
            )
            repository.actualizarPerfil(usuarioActualizado)
        }
    }
    init {
        viewModelScope.launch {
            repository.inicializarDatosBase()
            repository.sincronizarRecorridosPendientes()
        }
    }

    fun sincronizarAhora() {
        viewModelScope.launch {
            repository.sincronizarRecorridosPendientes()
        }
    }
}