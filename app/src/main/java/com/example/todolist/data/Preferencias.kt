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

    companion object {
        /** Servidor en la red local. Se puede cambiar desde Ajustes sin recompilar. */
        const val SERVIDOR_POR_DEFECTO = "http://192.168.1.48:8080/"
        private const val CLAVE_SERVIDOR = "servidor"
        private const val CLAVE_TEMA = "tema"
    }
}
