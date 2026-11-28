package com.example.todolist

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.ApiClient
import com.example.todolist.data.ApiService
import com.example.todolist.data.CambioContrasena
import com.example.todolist.data.FotoNueva
import com.example.todolist.data.NombreNuevo
import com.example.todolist.data.Perfil
import com.example.todolist.data.Login
import com.example.todolist.data.ModoTema
import com.example.todolist.data.TemaNuevo
import com.example.todolist.data.NuevaSolicitud
import com.example.todolist.data.Preferencias
import com.example.todolist.data.Registro
import com.example.todolist.data.Sesion
import com.example.todolist.data.Solicitud
import com.example.todolist.data.Solicitudes
import com.example.todolist.data.Tarea
import com.example.todolist.data.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.ByteArrayOutputStream
import kotlin.math.min

/** Estado de la conexión con el servidor. */
enum class Conexion { CONECTANDO, EN_LINEA, SIN_CONEXION }

/**
 * Lógica de la app (patrón MVVM): sesión, mis tareas y tareas compartidas.
 * Las pantallas solo muestran datos; aquí se llama a la API del backend.
 */
class TareaViewModel(app: Application) : AndroidViewModel(app) {

    private val preferencias = Preferencias(app)

    // ---------- Sesión ----------
    // Al abrir la app se entra directo solo si se marcó "Mantener sesión iniciada".
    // La sesión guardada se sigue usando en segundo plano para los recordatorios.
    private val _usuario = MutableStateFlow(
        if (preferencias.mantenerSesion) preferencias.sesion?.usuario else null
    )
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

    // ---------- Perfil ----------
    private val _perfil = MutableStateFlow<Perfil?>(null)
    val perfil: StateFlow<Perfil?> = _perfil.asStateFlow()

    private val _subiendoFoto = MutableStateFlow(false)
    val subiendoFoto: StateFlow<Boolean> = _subiendoFoto.asStateFlow()

    /** Tema de la cuenta con sesión iniciada (el inicio de sesión tiene sus propios colores). */
    private val _tema = MutableStateFlow(_usuario.value?.let { preferencias.temaDe(it.id) } ?: ModoTema.SISTEMA)
    val tema: StateFlow<ModoTema> = _tema.asStateFlow()

    private val _mostrarConexion = MutableStateFlow(preferencias.mostrarConexion)
    val mostrarConexion: StateFlow<Boolean> = _mostrarConexion.asStateFlow()

    /** Mensaje breve para mostrar al usuario (se limpia al mostrarse). */
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        if (_usuario.value != null) {
            ApiClient.token = preferencias.sesion?.token
            cargar()
            cargarCompartir()
            cargarPerfil()
        }
    }

    private fun api(): ApiService = ApiClient.api(_servidor.value)

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    // =====================================================================
    // Sesión
    // =====================================================================

    fun iniciarSesion(usuario: String, contrasena: String, mantener: Boolean) = acceder(mantener) {
        api().iniciarSesion(Login(usuario.trim().lowercase(), contrasena))
    }

    fun registrarse(usuario: String, nombre: String, contrasena: String, mantener: Boolean) = acceder(mantener) {
        api().registrar(Registro(usuario.trim().lowercase(), nombre.trim(), contrasena))
    }

    fun limpiarErrorAcceso() {
        _errorAcceso.value = null
    }

    private fun acceder(mantener: Boolean, llamada: suspend () -> Sesion) {
        viewModelScope.launch {
            _cargandoAcceso.value = true
            _errorAcceso.value = null
            try {
                val sesion = llamada()
                preferencias.sesion = sesion
                preferencias.mantenerSesion = mantener
                ApiClient.token = sesion.token
                _usuario.value = sesion.usuario
                // Se aplica de inmediato el tema guardado de esta cuenta; el perfil trae el del servidor.
                _tema.value = preferencias.temaDe(sesion.usuario.id)
                cargar()
                cargarCompartir()
                cargarPerfil()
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
        _perfil.value = null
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

    // =====================================================================
    // Perfil
    // =====================================================================

    fun cargarPerfil() {
        if (_usuario.value == null) return
        viewModelScope.launch {
            try {
                val p = api().perfil()
                _perfil.value = p
                p.tema?.let { nombre ->
                    runCatching { ModoTema.valueOf(nombre) }.getOrNull()?.let { modo ->
                        _tema.value = modo
                        preferencias.guardarTema(p.id, modo)
                    }
                }
                actualizarUsuario(Usuario(p.id, p.usuario, p.nombre, p.foto))
            } catch (e: Exception) {
                val texto = mensajeDeError(e, "No se pudo cargar el perfil")
                if (e is HttpException) _mensaje.value = texto
            }
        }
    }

    fun cambiarNombre(nombre: String) {
        if (nombre.isBlank()) return
        perfilAccion("No se pudo guardar el nombre", "Nombre actualizado") {
            actualizarUsuario(api().cambiarNombre(NombreNuevo(nombre.trim())))
        }
    }

    fun quitarFoto() = perfilAccion("No se pudo quitar la foto", "Foto eliminada") {
        actualizarUsuario(api().quitarFoto())
    }

    /** Reduce la foto elegida a 320x320 (JPEG) y la sube al servidor. */
    fun subirFoto(uri: Uri) {
        viewModelScope.launch {
            _subiendoFoto.value = true
            try {
                val base64 = withContext(Dispatchers.IO) { prepararFoto(uri) }
                actualizarUsuario(api().subirFoto(FotoNueva(base64)))
                _mensaje.value = "Foto actualizada"
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, "No se pudo subir la foto")
            } finally {
                _subiendoFoto.value = false
            }
            cargarPerfil()
        }
    }

    /** Cambia la contraseña; avisa con alTerminar(true) si salió bien. */
    fun cambiarContrasena(actual: String, nueva: String, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val respuesta = api().cambiarContrasena(CambioContrasena(actual, nueva))
                if (!respuesta.isSuccessful) throw HttpException(respuesta)
                _mensaje.value = "Contraseña actualizada"
                alTerminar(true)
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, "No se pudo cambiar la contraseña")
                alTerminar(false)
            }
        }
    }

    /** Cambia el tema de esta cuenta y lo guarda en el teléfono y en el servidor. */
    fun cambiarTema(modo: ModoTema) {
        val yo = _usuario.value ?: return
        _tema.value = modo
        preferencias.guardarTema(yo.id, modo)
        viewModelScope.launch {
            runCatching { api().cambiarTema(TemaNuevo(modo.name)) }
        }
    }

    fun cambiarMostrarConexion(mostrar: Boolean) {
        preferencias.mostrarConexion = mostrar
        _mostrarConexion.value = mostrar
    }

    private fun perfilAccion(error: String, exito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                accion()
                _mensaje.value = exito
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e, error)
            }
            cargarPerfil()
        }
    }

    /** Guarda los datos nuevos del usuario (nombre y foto) en pantalla y en el teléfono. */
    private fun actualizarUsuario(nuevo: Usuario) {
        _usuario.value = nuevo
        preferencias.sesion?.let { preferencias.sesion = it.copy(usuario = nuevo.copy(foto = null)) }
    }

    /** Lee la imagen, la recorta en cuadrado, la reduce a 320 px y la convierte a Base64. */
    private fun prepararFoto(uri: Uri): String {
        val resolver = getApplication<Application>().contentResolver
        val original: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder respeta la orientación de las fotos de la cámara.
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val lado = min(info.size.width, info.size.height)
                if (lado > 1280) decoder.setTargetSampleSize(lado / 1280)
            }
        } else {
            val opciones = BitmapFactory.Options().apply { inSampleSize = 4 }
            resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, opciones) }
                ?: error("No se pudo leer la imagen")
        }
        val lado = min(original.width, original.height)
        val cuadrada = Bitmap.createBitmap(original, (original.width - lado) / 2, (original.height - lado) / 2, lado, lado)
        val pequena = Bitmap.createScaledBitmap(cuadrada, 320, 320, true)
        val bytes = ByteArrayOutputStream().use { salida ->
            pequena.compress(Bitmap.CompressFormat.JPEG, 82, salida)
            salida.toByteArray()
        }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private companion object {
        const val TAG = "TareaViewModel"
    }
}
