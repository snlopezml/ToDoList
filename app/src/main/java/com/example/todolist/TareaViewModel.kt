package com.example.todolist

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ApiClient
import com.example.todolist.data.ApiService
import com.example.todolist.data.Preferencias
import com.example.todolist.data.Tarea
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado de la conexión con el servidor. */
enum class Conexion { CONECTANDO, EN_LINEA, SIN_CONEXION }

/**
 * Lógica de la pantalla de tareas (patrón MVVM).
 * La pantalla solo muestra datos; aquí se llama a la API del backend.
 */
class TareaViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)

    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())
    val tareas: StateFlow<List<Tarea>> = _tareas.asStateFlow()

    private val _conexion = MutableStateFlow(Conexion.CONECTANDO)
    val conexion: StateFlow<Conexion> = _conexion.asStateFlow()

    private val _servidor = MutableStateFlow(preferencias.servidor)
    val servidor: StateFlow<String> = _servidor.asStateFlow()

    /** Mensaje breve para mostrar al usuario (se limpia al mostrarse). */
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    private fun api(): ApiService = ApiClient.api(_servidor.value)

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    fun cargar() {
        viewModelScope.launch {
            _conexion.value = Conexion.CONECTANDO
            try {
                _tareas.value = api().obtenerTodas()
                _conexion.value = Conexion.EN_LINEA
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar tareas", e)
                _conexion.value = Conexion.SIN_CONEXION
            }
        }
    }

    fun agregar(texto: String, categoria: String) {
        ejecutar("No se pudo crear la tarea") {
            api().crear(Tarea(texto = texto.trim(), categoria = categoria))
        }
    }

    fun editar(tarea: Tarea, texto: String, categoria: String) {
        val id = tarea.id ?: return
        ejecutar("No se pudo guardar el cambio") {
            api().actualizar(id, tarea.copy(texto = texto.trim(), categoria = categoria))
        }
    }

    fun alternar(tarea: Tarea) {
        val id = tarea.id ?: return
        // Respuesta inmediata en pantalla mientras el servidor confirma.
        _tareas.value = _tareas.value.map {
            if (it.id == id) it.copy(completada = !it.completada) else it
        }
        ejecutar("No se pudo actualizar la tarea") {
            api().actualizar(id, tarea.copy(completada = !tarea.completada))
        }
    }

    fun borrar(tarea: Tarea) {
        val id = tarea.id ?: return
        _tareas.value = _tareas.value.filterNot { it.id == id }
        ejecutar("No se pudo eliminar la tarea") {
            val respuesta = api().borrar(id)
            if (!respuesta.isSuccessful && respuesta.code() != 404) {
                error("HTTP ${respuesta.code()}")
            }
        }
    }

    /** Guarda una nueva dirección de servidor y vuelve a cargar las tareas. */
    fun cambiarServidor(direccion: String) {
        if (direccion.isBlank()) return
        preferencias.servidor = direccion
        _servidor.value = preferencias.servidor
        _tareas.value = emptyList()
        cargar()
    }

    /** Ejecuta una operación en el servidor y recarga la lista al terminar. */
    private fun ejecutar(error: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
                _conexion.value = Conexion.EN_LINEA
            } catch (e: Exception) {
                Log.e(TAG, error, e)
                _conexion.value = Conexion.SIN_CONEXION
                _mensaje.value = "$error. Revisa la conexión con el servidor."
            }
            cargar()
        }
    }

    private companion object {
        const val TAG = "TareaViewModel"
    }
}
