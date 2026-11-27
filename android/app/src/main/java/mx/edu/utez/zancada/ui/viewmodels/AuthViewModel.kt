package mx.edu.utez.zancada.ui.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.launch
import mx.edu.utez.zancada.ZancadaApplication
import mx.edu.utez.zancada.data.local.UsuarioEntity

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as ZancadaApplication).container.repository

    var correo by mutableStateOf("")
    var password by mutableStateOf("")
    var currentUser by mutableStateOf<UsuarioEntity?>(null)
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    fun login(onLoginSuccess: () -> Unit) {
        if (!correo.contains("@") || password.length < 4) {
            errorMessage = "Ingresa un correo válido y contraseña (mín. 4 caracteres)"
            return
        }

        isLoading = true
        errorMessage = null
        successMessage = null

        viewModelScope.launch {
            val result = repository.login(correo.trim(), password)
            isLoading = false
            result.onSuccess { user ->
                currentUser = user
                onLoginSuccess()
            }.onFailure { error ->
                errorMessage = error.message ?: "Error al iniciar sesión"
            }
        }
    }

    fun register(
        nombre: String,
        correoRegistro: String,
        passwordRegistro: String,
        edad: Int,
        pesoKg: Float,
        onRegistered: () -> Unit
    ) {
        if (nombre.isBlank() || !correoRegistro.contains("@") || passwordRegistro.length < 4) {
            errorMessage = "Completa todos los campos (contraseña mín. 4 caracteres)"
            return
        }
        if (edad !in 5..120 || pesoKg !in 20f..300f) {
            errorMessage = "Ingresa una edad (5-120) y peso (20-300 kg) válidos"
            return
        }

        isLoading = true
        errorMessage = null
        successMessage = null

        viewModelScope.launch {
            val result = repository.register(nombre.trim(), correoRegistro.trim(), passwordRegistro, edad, pesoKg)
            isLoading = false
            result.onSuccess {
                correo = correoRegistro.trim()
                password = ""
                successMessage = "Usuario creado exitosamente. Ahora inicia sesión."
                onRegistered()
            }.onFailure { error ->
                errorMessage = error.message ?: "Error al registrar usuario"
            }
        }
    }

    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            repository.cerrarSesion()
            currentUser = null
            correo = ""
            password = ""
            successMessage = null
            onLogout()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ZancadaApplication)
                AuthViewModel(app)
            }
        }
    }
}