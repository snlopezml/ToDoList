package com.example.todolist.notificaciones

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.todolist.data.ApiClient
import com.example.todolist.data.Preferencias

/**
 * Revisa cada 15 minutos si hay solicitudes nuevas o aceptadas
 * y avisa solo de las que todavía no se habían notificado.
 */
class SolicitudesWorker(contexto: Context, parametros: WorkerParameters) :
    CoroutineWorker(contexto, parametros) {

    override suspend fun doWork(): Result {
        val preferencias = Preferencias(applicationContext)
        val sesion = preferencias.sesion ?: return Result.success()
        ApiClient.token = sesion.token

        val solicitudes = try {
            ApiClient.api(preferencias.servidor).solicitudes()
        } catch (e: Exception) {
            return Result.success() // Se vuelve a intentar en la siguiente revisión
        }

        val avisadas = preferencias.solicitudesAvisadas.toMutableSet()
        val primeraVez = avisadas.isEmpty()

        // Alguien quiere ver mis tareas.
        solicitudes.recibidas.filter { it.pendiente }.forEach { s ->
            val clave = "r${s.id}"
            if (clave !in avisadas) {
                avisadas += clave
                if (!primeraVez) {
                    Notificaciones.mostrar(
                        applicationContext, 2000 + s.id.toInt(), Notificaciones.CANAL_COMPARTIR,
                        "${s.solicitante.nombre} quiere ver tus tareas",
                        "Abre Compartidas para aceptar o rechazar."
                    )
                }
            }
        }

        // Alguien aceptó mi solicitud.
        solicitudes.enviadas.filter { it.aceptada }.forEach { s ->
            val clave = "a${s.id}"
            if (clave !in avisadas) {
                avisadas += clave
                if (!primeraVez) {
                    Notificaciones.mostrar(
                        applicationContext, 3000 + s.id.toInt(), Notificaciones.CANAL_COMPARTIR,
                        "${s.destinatario.nombre} aceptó tu solicitud",
                        "Ya puedes ver sus tareas en Compartidas."
                    )
                }
            }
        }

        // La primera vez solo se guarda lo que ya existía, para no avisar cosas viejas.
        if (avisadas.isEmpty()) avisadas += "inicio"
        preferencias.solicitudesAvisadas = avisadas
        return Result.success()
    }
}
