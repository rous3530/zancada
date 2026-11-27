package mx.edu.utez.zancada.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import mx.edu.utez.zancada.ZancadaApplication

class SyncRecorridosWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as ZancadaApplication
            app.container.repository.sincronizarRecorridosPendientes()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}