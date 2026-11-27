package mx.edu.utez.zancada.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recorridos")
data class RecorridoEntity(
    @PrimaryKey(autoGenerate = true) val idLocal: Long = 0,
    val idRemoto: Long? = null,
    val usuarioId: Long,
    val nombreRuta: String,
    val distanciaKm: Double,
    val duracionSegundos: Long,
    val fecha: String,
    val isFavorite: Boolean = false,
    val isSynced: Boolean = false
)