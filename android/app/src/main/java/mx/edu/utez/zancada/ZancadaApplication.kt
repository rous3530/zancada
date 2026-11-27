package mx.edu.utez.zancada

import android.app.Application
import androidx.work.*
import mx.edu.utez.zancada.workers.SyncRecorridosWorker
import java.util.concurrent.TimeUnit

class ZancadaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        programarSincronizacion()
    }

    private fun programarSincronizacion() {
        val restricciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // Solo corre cuando hay internet
            .build()

        val trabajoPeriodico = PeriodicWorkRequestBuilder<SyncRecorridosWorker>(
            15, TimeUnit.MINUTES // Intervalo mínimo permitido por Android
        )
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "sync_recorridos_zancada",
            ExistingPeriodicWorkPolicy.KEEP,
            trabajoPeriodico
        )
    }
}