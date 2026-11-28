package com.example.todolist.data

/** Datos públicos de una persona registrada. */
data class Usuario(
    val id: Long,
    val usuario: String,
    val nombre: String,
    /** Foto de perfil en JPEG codificado en Base64 (null = sin foto). */
    val foto: String? = null
)

/** Mi perfil con un resumen. */
data class Perfil(
    val id: Long,
    val usuario: String,
    val nombre: String,
    val foto: String?,
    val creado: String?,
    /** SISTEMA, CLARO u OSCURO */
    val tema: String?,
    val tareas: Long,
    val completadas: Long,
    /** Personas que pueden ver mis tareas. */
    val compartesCon: Long,
    /** Personas cuyas tareas puedo ver. */
    val vesA: Long
)

data class NombreNuevo(val nombre: String)

data class TemaNuevo(val tema: String)

data class FotoNueva(val foto: String)

data class CambioContrasena(val actual: String, val nueva: String)

/** Datos para crear una cuenta. */
data class Registro(val usuario: String, val nombre: String, val contrasena: String)

/** Datos para iniciar sesión. */
data class Login(val usuario: String, val contrasena: String)

/** Respuesta del servidor al iniciar sesión: el token y quién eres. */
data class Sesion(val token: String, val usuario: Usuario)

/**
 * Solicitud de acceso: el "solicitante" pide ver las tareas del "destinatario".
 * estado: PENDIENTE, ACEPTADA o RECHAZADA.
 */
data class Solicitud(
    val id: Long,
    val solicitante: Usuario,
    val destinatario: Usuario,
    val estado: String,
    val fecha: String?
) {
    val pendiente get() = estado == "PENDIENTE"
    val aceptada get() = estado == "ACEPTADA"
}

/** Solicitudes que recibí y las que envié. */
data class Solicitudes(
    val recibidas: List<Solicitud> = emptyList(),
    val enviadas: List<Solicitud> = emptyList()
)

/** Cuerpo para pedir acceso a otra persona. */
data class NuevaSolicitud(val usuario: String)
