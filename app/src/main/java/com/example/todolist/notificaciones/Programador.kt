package com.example.todolist.notificaciones

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Programa las tareas en segundo plano con WorkManager.
 * Siguen funcionando aunque la app esté cerrada o el teléfono se reinicie.
 */
object Programador {

    private const val RECORDATORIO = "recordatorio_diario"
    private const val SOLICITUDES = "revisar_solicitudes"
    private const val PRUEBA = "probar_recordatorio"

    private val conInternet = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Recordatorio diario a la hora indicada (0–23). */
    fun programarRecordatorio(contexto: Context, hora: Int) {
        val peticion = PeriodicWorkRequestBuilder<RecordatorioWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(milisHasta(hora), TimeUnit.MILLISECONDS)
            .setConstraints(conInternet)
            .build()
        WorkManager.getInstance(contexto)
            .enqueueUniquePeriodicWork(RECORDATORIO, ExistingPeriodicWorkPolicy.UPDATE, peticion)
    }

    fun cancelarRecordatorio(contexto: Context) {
        WorkManager.getInstance(contexto).cancelUniqueWork(RECORDATORIO)
    }

    /** Muestra el recordatorio en este momento (para probar). */
    fun probarRecordatorio(contexto: Context) {
        val peticion = OneTimeWorkRequestBuilder<RecordatorioWorker>()
            .setInputData(workDataOf(RecordatorioWorker.PRUEBA to true))
            .build()
        // REPLACE: si se toca varias veces seguidas, solo cuenta la última.
        WorkManager.getInstance(contexto)
            .enqueueUniqueWork(PRUEBA, ExistingWorkPolicy.REPLACE, peticion)
    }

    /** Revisión de solicitudes cada 15 minutos (el mínimo que permite Android). */
    fun programarSolicitudes(contexto: Context) {
        val peticion = PeriodicWorkRequestBuilder<SolicitudesWorker>(15, TimeUnit.MINUTES)
            .setConstraints(conInternet)
            .build()
        WorkManager.getInstance(contexto)
            .enqueueUniquePeriodicWork(SOLICITUDES, ExistingPeriodicWorkPolicy.KEEP, peticion)
    }

    fun cancelarSolicitudes(contexto: Context) {
        WorkManager.getInstance(contexto).cancelUniqueWork(SOLICITUDES)
    }

    /** Milisegundos que faltan para la próxima vez que el reloj marque esa hora. */
    private fun milisHasta(hora: Int): Long {
        val ahora = Calendar.getInstance()
        val objetivo = (ahora.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(ahora)) add(Calendar.DAY_OF_MONTH, 1)
        }
        return objetivo.timeInMillis - ahora.timeInMillis
    }
}
