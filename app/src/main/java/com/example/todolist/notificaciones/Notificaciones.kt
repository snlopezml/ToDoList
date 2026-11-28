package com.example.todolist.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.todolist.MainActivity
import com.example.todolist.R

/** Crea los canales y muestra las notificaciones de la app. */
object Notificaciones {

    // Canales con prioridad alta: muestran el aviso emergente arriba de la pantalla.
    // (La prioridad de un canal no se puede cambiar después de creado; por eso llevan "_v2".)
    const val CANAL_RECORDATORIOS = "recordatorios_v2"
    const val CANAL_COMPARTIR = "compartir_v2"
    private val canalesViejos = listOf("recordatorios", "compartir")

    const val ID_RECORDATORIO = 1001

    /** Los canales aparecen en Ajustes del teléfono → Notificaciones de la app. */
    fun crearCanales(contexto: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val gestor = contexto.getSystemService(NotificationManager::class.java)
        canalesViejos.forEach { gestor.deleteNotificationChannel(it) }
        gestor.createNotificationChannel(
            NotificationChannel(CANAL_RECORDATORIOS, "Recordatorios de tareas", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Aviso diario con tus tareas pendientes" }
        )
        gestor.createNotificationChannel(
            NotificationChannel(CANAL_COMPARTIR, "Tareas compartidas", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Solicitudes nuevas y solicitudes aceptadas" }
        )
    }

    /** En Android 13 o superior el usuario debe dar permiso para mostrar notificaciones. */
    fun permitidas(contexto: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun mostrar(
        contexto: Context,
        id: Int,
        canal: String,
        titulo: String,
        texto: String,
        lineas: List<String> = emptyList()
    ) {
        if (!permitidas(contexto)) return
        crearCanales(contexto)

        // Al tocar la notificación se abre la app.
        val abrirApp = PendingIntent.getActivity(
            contexto,
            0,
            Intent(contexto, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val constructor = NotificationCompat.Builder(contexto, canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(0xFF1F3A5F.toInt())
            .setContentTitle(titulo)
            .setContentText(texto)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)

        if (lineas.isNotEmpty()) {
            val estilo = NotificationCompat.InboxStyle().setBigContentTitle(titulo)
            lineas.forEach { estilo.addLine(it) }
            constructor.setStyle(estilo)
        }

        try {
            val gestor = NotificationManagerCompat.from(contexto)
            // Se quita la anterior para que la nueva vuelva a aparecer como aviso emergente.
            gestor.cancel(id)
            gestor.notify(id, constructor.build())
        } catch (e: SecurityException) {
            // El usuario quitó el permiso: no se muestra nada.
        }
    }
}
