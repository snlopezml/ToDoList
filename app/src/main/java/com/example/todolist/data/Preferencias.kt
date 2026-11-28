package com.example.todolist.data

import android.content.Context

enum class ModoTema { SISTEMA, CLARO, OSCURO }

/** Ajustes que se guardan en el teléfono (sobreviven al cerrar la app). */
class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences("todolist_ajustes", Context.MODE_PRIVATE)

    var servidor: String
        get() = prefs.getString(CLAVE_SERVIDOR, SERVIDOR_POR_DEFECTO) ?: SERVIDOR_POR_DEFECTO
        set(valor) = prefs.edit().putString(CLAVE_SERVIDOR, ApiClient.normalizar(valor)).apply()

    var tema: ModoTema
        get() = runCatching { ModoTema.valueOf(prefs.getString(CLAVE_TEMA, null) ?: "") }
            .getOrDefault(ModoTema.SISTEMA)
        set(valor) = prefs.edit().putString(CLAVE_TEMA, valor.name).apply()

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
            } else {
                editor.putString(CLAVE_TOKEN, valor.token)
                    .putLong(CLAVE_USUARIO_ID, valor.usuario.id)
                    .putString(CLAVE_USUARIO, valor.usuario.usuario)
                    .putString(CLAVE_NOMBRE, valor.usuario.nombre)
            }
            editor.apply()
        }

    companion object {
        /** Servidor en la red local. Se puede cambiar desde Ajustes sin recompilar. */
        const val SERVIDOR_POR_DEFECTO = "http://192.168.1.48:8080/"
        private const val CLAVE_SERVIDOR = "servidor"
        private const val CLAVE_TEMA = "tema"
        private const val CLAVE_TOKEN = "token"
        private const val CLAVE_USUARIO_ID = "usuario_id"
        private const val CLAVE_USUARIO = "usuario"
        private const val CLAVE_NOMBRE = "nombre"
    }
}
