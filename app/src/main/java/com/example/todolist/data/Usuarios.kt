package com.example.todolist.data

/** Datos públicos de una persona registrada. */
data class Usuario(
    val id: Long,
    val usuario: String,
    val nombre: String
)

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
