package mx.edu.utez.zancada.data.remoto


data class LoginRequest(
    val correo: String,
    val password: String
)

data class UpdateProfileRequest(
    val nombre: String,
    val edad: Int,
    val pesoKg: Float
)


data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val edad: Int,
    val pesoKg: Float,
    val distanciaTotalKm: Double,
    val misionesCompletadas: Int
)


data class RecorridoDto(
    val id: Long? = null,
    val usuarioId: Long,
    val nombreRuta: String,
    val distanciaKm: Double,
    val duracionSegundos: Long,
    val fecha: String,
    val isFavorite: Boolean = false
)


data class MisionDto(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val metaKm: Double
)

data class RegisterRequest(
    val nombre: String,
    val correo: String,
    val password: String,
    val edad: Int,
    val pesoKg: Float
)