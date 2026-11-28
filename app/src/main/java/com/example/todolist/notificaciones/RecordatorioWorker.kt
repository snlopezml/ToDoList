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

        // "Probar ahora" siempre muestra algo, para saber que funciona.
        val prueba = inputData.getBoolean(PRUEBA, false)

        val tareas = try {
            ApiClient.api(preferencias.servidor).obtenerTodas()
        } catch (e: Exception) {
            if (prueba) {
                avisar("No se pudo conectar con el servidor", "Revisa que el backend esté encendido y la dirección en Ajustes.")
                return Result.success()
            }
            return Result.retry() // Servidor apagado o sin internet: se intenta más tarde
        }

        val pendientes = tareas.filter { !it.completada }
        if (pendientes.isEmpty()) {
            if (prueba) avisar("¡Todo al día!", "No tienes tareas pendientes.")
            return Result.success()
        }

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

    private fun avisar(titulo: String, texto: String) = Notificaciones.mostrar(
        applicationContext, Notificaciones.ID_RECORDATORIO, Notificaciones.CANAL_RECORDATORIOS, titulo, texto
    )

    companion object {
        const val PRUEBA = "prueba"
    }
}
