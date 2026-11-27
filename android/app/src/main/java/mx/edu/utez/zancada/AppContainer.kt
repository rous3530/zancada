package mx.edu.utez.zancada

import android.content.Context
import mx.edu.utez.zancada.data.local.AppDatabase
import mx.edu.utez.zancada.data.remoto.RetrofitClient
import mx.edu.utez.zancada.data.repository.ZancadaRepository

class AppContainer(context: Context) {
    private val database by lazy { AppDatabase.getDatabase(context) }
    val repository by lazy {
        ZancadaRepository(
            dao = database.zancadaDao(),
            api = RetrofitClient.apiService
        )
    }
}