package mx.edu.utez.zancada.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val correo: String,
    val password: String = "",
    val edad: Int,
    val pesoKg: Float,
    val distanciaTotalKm: Double,
    val misionesCompletadas: Int,
    val isLoggedIn: Boolean = false
)