package mx.edu.utez.zancada.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "misiones")
data class MisionEntity(
    @PrimaryKey val id: Long,
    val titulo: String,
    val descripcion: String,
    val metaKm: Double,
    val progresoActualKm: Double,
    val completada: Boolean = false
)