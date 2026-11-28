package com.example.todolist.notificaciones

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.todolist.data.ApiClient
import com.example.todolist.data.Preferencias

/**
 * Se ejecuta una vez al día (a la hora elegida en Ajustes):
 * consulta las tareas pendientes y, si hay, muestra un recordatorio.
 */
class RecordatorioWorker(contexto: Context, parametros: WorkerParameters) :
    CoroutineWorker(contexto, parametros) {

    override suspend fun doWork(): Result {
        val preferencias = Preferencias(applicationContext)
        val sesion = preferencias.sesion ?: return Result.success() // Sin sesión no hay nada que avisar
        ApiClient.token = sesion.token

        val tareas = try {
            ApiClient.api(preferencias.servidor).obtenerTodas()
        } catch (e: Exception) {
            return Result.retry() // Servidor apagado o sin internet: se intenta más tarde
        }

        val pendientes = tareas.filter { !it.completada }
        if (pendientes.isEmpty()) return Result.success()

        val nombre = sesion.usuario.nombre.substringBefore(" ")
        val titulo = if (pendientes.size == 1) "$nombre, te falta 1 tarea"
        else "$nombre, te faltan ${pendientes.size} tareas"

        Notificaciones.mostrar(
            contexto = applicationContext,
            id = Notificaciones.ID_RECORDATORIO,
            canal = Notificaciones.CANAL_RECORDATORIOS,
            titulo = titulo,
            texto = "No se te olvide: ${pendientes.first().texto}",
            lineas = pendientes.take(5).map { "• ${it.texto}" } +
                if (pendientes.size > 5) listOf("y ${pendientes.size - 5} más…") else emptyList()
        )
        return Result.success()
    }
}
