package com.example.todolist

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ApiClient
import com.example.todolist.data.ApiService
import com.example.todolist.data.Login
import com.example.todolist.data.NuevaSolicitud
import com.example.todolist.data.Preferencias
import com.example.todolist.data.Registro
import com.example.todolist.data.Sesion
import com.example.todolist.data.Solicitud
import com.example.todolist.data.Solicitudes
import com.example.todolist.data.Tarea
import com.example.todolist.data.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** Estado de la conexión con el servidor. */
enum class Conexion { CONECTANDO, EN_LINEA, SIN_CONEXION }

/**
 * Lógica de la app (patrón MVVM): sesión, mis tareas y tareas compartidas.
 * Las pantallas solo muestran datos; aquí se llama a la API del backend.
 */
class TareaViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)

    // ---------- Sesión ----------
    private val _usuario = MutableStateFlow(preferencias.sesion?.usuario)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _cargandoAcceso = MutableStateFlow(false)
    val cargandoAcceso: StateFlow<Boolean> = _cargandoAcceso.asStateFlow()

    private val _errorAcceso = MutableStateFlow<String?>(null)
    val errorAcceso: StateFlow<String?> = _errorAcceso.asStateFlow()

    // ---------- Mis tareas ----------
    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())
    val tareas: StateFlow<List<Tarea>> = _tareas.asStateFlow()

    private val _conexion = MutableStateFlow(Conexion.CONECTANDO)
    val conexion: StateFlow<Conexion> = _conexion.asStateFlow()

    private val _servidor = MutableStateFlow(preferencias.servidor)
    val servidor: StateFlow<String> = _servidor.asStateFlow()

    // ---------- Compartir ----------
    private val _solicitudes = MutableStateFlow(Solicitudes())
    val solicitudes: StateFlow<Solicitudes> = _solicitudes.asStateFlow()

    /** Personas que me dieron acceso a sus tareas. */
    private val _compartidas = MutableStateFlow<List<Usuario>>(emptyList())
    val compartidas: StateFlow<List<Usuario>> = _compartidas.asStateFlow()

    /** Persona cuyas tareas estoy viendo (null = ninguna). */
    private val _viendo = MutableStateFlow<Usuario?>(null)
    val viendo: StateFlow<Usuario?> = _viendo.asStateFlow()

    private val _tareasAjenas = MutableStateFlow<List<Tarea>?>(null)
    val tareasAjenas: StateFlow<List<Tarea>?> = _tareasAjenas.asStateFlow()

    /** Mensaje breve para mostrar al usuario (se limpia al mostrarse). */
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        ApiClient.token = preferencias.sesion?.token
        if (_usuario.value != null) {
            cargar()
            cargarCompartir()
        }
    }

    private fun api(): ApiService = ApiClient.api(_servidor.value)

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    // =====================================================================
    // Sesión
    // =====================================================================

    fun iniciarSesion(usuario: String, contrasena: String) = acceder {
        api().iniciarSesion(Login(usuario.trim().lowercase(), contrasena))
    }

    fun registrarse(usuario: String, nombre: String, contrasena: String) = acceder {
        api().registrar(Registro(usuario.trim().lowercase(), nombre.trim(), contrasena))
    }

    fun limpiarErrorAcceso() {
        _errorAcceso.value = null
    }

    private fun acceder(llamada: suspend () -> Sesion) {
        viewModelScope.launch {
            _cargandoAcceso.value = true
            _errorAcceso.value = null
            try {
                val sesion = llamada()
                preferencias.sesion = sesion
                ApiClient.token = sesion.token
                _usuario.value = sesion.usuario
                cargar()
                cargarCompartir()
            } catch (e: HttpException) {
                _errorAcceso.value = ApiClient.mensajeDe(e) ?: "No se pudo iniciar sesión (error ${e.code()})."
            } catch (e: Exception) {
                Log.e(TAG, "Error al iniciar sesión", e)
                _errorAcceso.value = "No hay conexión con el servidor. Revisa la dirección."
            } finally {
                _cargandoAcceso.value = false
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            runCatching { api().salir() }
            cerrarSesionLocal()
        }
    }

    private fun cerrarSesionLocal() {
        preferencias.sesion = null
        ApiClient.token = null
        _usuario.value = null
        _tareas.value = emptyList()
        _solicitudes.value = Solicitudes()
        _compartidas.value = emptyList()
        _viendo.value = null
        _tareasAjenas.value = null
    }

    /**
     * Traduce un error a un mensaje. Si el servidor dice 401, la sesión venció:
     * se cierra y la app vuelve a la pantalla de inicio de sesión.
     */
    private fun mensajeDeError(e: Exception, porDefecto: String): String {
        Log.e(TAG, porDefecto, e)
        if (e is HttpException) {
            _conexion.value = Conexion.EN_LINEA
            if (e.code() == 401 && _usuario.value != null) {
                cerrarSesionLocal()
                return "Tu sesión terminó. Inicia sesión de nuevo."
            }
            return ApiClient.mensajeDe(e) ?: "$porDefecto (error ${e.code()})."
        }
        _conexion.value = Conexion.SIN_CONEXION
        return "$porDefecto. Revisa la conexión con el servidor."
    }

    // =====================================================================
    // Mis tareas
    // =====================================================================

    fun cargar() {
        if (_usuario.value == null) return
        viewModelScope.launch {
            _conexion.value = Conexion.CONECTANDO
            try {
                _tareas.value = api().obtenerTodas()
                _conexion.value = Conexion.EN_LINEA
            } catch (e: HttpException) {
                val texto = mensajeDeError(e, "No se pudieron cargar las tareas")
                if (_usuario.value == null) _mensaje.value = texto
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
                throw HttpException(respuesta)
            }
        }
    }

    /** Guarda una nueva dirección de servidor y vuelve a cargar los datos. */
    fun cambiarServidor(direccion: String) {
        if (direccion.isBlank()) return
        preferencias.servidor = direccion
        _servidor.value = preferencias.servidor
        _tareas.value = emptyList()
        cargar()
        cargarCompartir()
    }

    /** Ejecuta una operación sobre mis tareas y recarga la lista al terminar. */
    private fun ejecutar(error: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
                _conexion.value = Conexion.EN_LINEA
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, error)
            }
            cargar()
        }
    }

    // =====================================================================
    // Compartir
    // =====================================================================

    fun cargarCompartir() {
        if (_usuario.value == null) return
        viewModelScope.launch {
            try {
                _solicitudes.value = api().solicitudes()
                _compartidas.value = api().compartidas()
            } catch (e: Exception) {
                val texto = mensajeDeError(e, "No se pudieron cargar las solicitudes")
                if (e is HttpException) _mensaje.value = texto
            }
        }
    }

    fun enviarSolicitud(usuario: String) {
        val nombre = usuario.trim().removePrefix("@").lowercase()
        if (nombre.isEmpty()) return
        compartir("No se pudo enviar la solicitud", "Solicitud enviada a @$nombre") {
            api().enviarSolicitud(NuevaSolicitud(nombre))
        }
    }

    fun aceptar(solicitud: Solicitud) = compartir(
        "No se pudo aceptar", "${solicitud.solicitante.nombre} ya puede ver tus tareas"
    ) { api().aceptar(solicitud.id) }

    fun rechazar(solicitud: Solicitud) = compartir("No se pudo rechazar", "Solicitud rechazada") {
        api().rechazar(solicitud.id)
    }

    /** Cancela una solicitud enviada, deja de ver a alguien o le quita el acceso. */
    fun quitar(solicitud: Solicitud, exito: String) = compartir("No se pudo completar", exito) {
        val respuesta = api().quitarSolicitud(solicitud.id)
        if (!respuesta.isSuccessful && respuesta.code() != 404) throw HttpException(respuesta)
    }

    private fun compartir(error: String, exito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
                _mensaje.value = exito
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, error)
            }
            cargarCompartir()
        }
    }

    /** Abre las tareas de una persona que me dio acceso (solo lectura). */
    fun verTareasDe(persona: Usuario) {
        _viendo.value = persona
        _tareasAjenas.value = null
        viewModelScope.launch {
            try {
                _tareasAjenas.value = api().tareasDe(persona.id)
            } catch (e: Exception) {
                _tareasAjenas.value = emptyList()
                _mensaje.value = mensajeDeError(e, "No se pudieron cargar las tareas")
            }
        }
    }

    fun dejarDeVer() {
        _viendo.value = null
        _tareasAjenas.value = null
    }

    private companion object {
        const val TAG = "TareaViewModel"
    }
}
