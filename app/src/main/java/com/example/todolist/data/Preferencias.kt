package com.example.todolist.data

import android.content.Context

enum class ModoTema { SISTEMA, CLARO, OSCURO }

/** Ajustes que se guardan en el teléfono (sobreviven al cerrar la app). */
class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences("todolist_ajustes", Context.MODE_PRIVATE)

    var servidor: String
        get() = prefs.getString(CLAVE_SERVIDOR, SERVIDOR_POR_DEFECTO) ?: SERVIDOR_POR_DEFECTO
        set(valor) = prefs.edit().putString(CLAVE_SERVIDOR, ApiClient.normalizar(valor)).apply()

    /** Tema guardado en este teléfono para cada cuenta (copia del que está en el servidor). */
    fun temaDe(usuarioId: Long): ModoTema = runCatching {
        ModoTema.valueOf(prefs.getString("${CLAVE_TEMA}_$usuarioId", null) ?: prefs.getString(CLAVE_TEMA, null) ?: "")
    }.getOrDefault(ModoTema.SISTEMA)

    fun guardarTema(usuarioId: Long, tema: ModoTema) =
        prefs.edit().putString("${CLAVE_TEMA}_$usuarioId", tema.name).apply()

    /** Sesión guardada para no pedir la contraseña cada vez que se abre la app. */
    var sesion: Sesion?
        get() {
            val token = prefs.getString(CLAVE_TOKEN, null) ?: return null
            val usuario = prefs.getString(CLAVE_USUARIO, null) ?: return null
            return Sesion(
                token = token,
                usuario = Usuario(
                    id = prefs.getLong(CLAVE_USUARIO_ID, -1L),
                    usuario = usuario,
                    nombre = prefs.getString(CLAVE_NOMBRE, usuario) ?: usuario
                )
            )
        }
        set(valor) {
            val editor = prefs.edit()
            if (valor == null) {
                editor.remove(CLAVE_TOKEN).remove(CLAVE_USUARIO_ID).remove(CLAVE_USUARIO).remove(CLAVE_NOMBRE)
                    .remove(CLAVE_AVISADAS)
            } else {
                editor.putString(CLAVE_TOKEN, valor.token)
                    .putLong(CLAVE_USUARIO_ID, valor.usuario.id)
                    .putString(CLAVE_USUARIO, valor.usuario.usuario)
                    .putString(CLAVE_NOMBRE, valor.usuario.nombre)
            }
            editor.apply()
        }

    /** Si es false, al abrir la app siempre se pide iniciar sesión. */
    var mantenerSesion: Boolean
        get() = prefs.getBoolean(CLAVE_MANTENER, false)
        set(valor) = prefs.edit().putBoolean(CLAVE_MANTENER, valor).apply()

    /** Mostrar el indicador "En línea" en la pantalla de tareas. */
    var mostrarConexion: Boolean
        get() = prefs.getBoolean(CLAVE_CONEXION, true)
        set(valor) = prefs.edit().putBoolean(CLAVE_CONEXION, valor).apply()

    /** Recordatorio diario de tareas pendientes. */
    var recordatorioActivo: Boolean
        get() = prefs.getBoolean(CLAVE_RECORDATORIO, false)
        set(valor) = prefs.edit().putBoolean(CLAVE_RECORDATORIO, valor).apply()

    /** Hora del recordatorio (0–23). */
    var horaRecordatorio: Int
        get() = prefs.getInt(CLAVE_HORA, 18)
        set(valor) = prefs.edit().putInt(CLAVE_HORA, valor).apply()

    /** Avisar cuando alguien pide acceso o acepta una solicitud. */
    var avisosSolicitudes: Boolean
        get() = prefs.getBoolean(CLAVE_AVISOS, false)
        set(valor) = prefs.edit().putBoolean(CLAVE_AVISOS, valor).apply()

    /** Solicitudes de las que ya se avisó (para no repetir la notificación). */
    var solicitudesAvisadas: Set<String>
        get() = prefs.getStringSet(CLAVE_AVISADAS, emptySet())?.toSet() ?: emptySet()
        set(valor) = prefs.edit().putStringSet(CLAVE_AVISADAS, valor).apply()

    companion object {
        /** Servidor en la nube (Render + Neon): funciona desde cualquier lugar. */
        const val SERVIDOR_NUBE = "https://todolist-api-rdom.onrender.com/"

        /** Backend corriendo en la PC de Susan (misma red Wi-Fi), para pruebas. */
        const val SERVIDOR_PC = "http://192.168.1.48:8080/"

        /** Las instalaciones nuevas usan la nube. Se puede cambiar desde Ajustes sin recompilar. */
        const val SERVIDOR_POR_DEFECTO = SERVIDOR_NUBE
        private const val CLAVE_SERVIDOR = "servidor"
        private const val CLAVE_TEMA = "tema"
        private const val CLAVE_TOKEN = "token"
        private const val CLAVE_USUARIO_ID = "usuario_id"
        private const val CLAVE_USUARIO = "usuario"
        private const val CLAVE_NOMBRE = "nombre"
        private const val CLAVE_RECORDATORIO = "recordatorio_activo"
        private const val CLAVE_CONEXION = "mostrar_conexion"
        private const val CLAVE_MANTENER = "mantener_sesion"
        private const val CLAVE_HORA = "recordatorio_hora"
        private const val CLAVE_AVISOS = "avisos_solicitudes"
        private const val CLAVE_AVISADAS = "solicitudes_avisadas"
    }
}
