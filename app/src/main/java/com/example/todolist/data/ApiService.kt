package com.example.todolist.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del backend Spring Boot. */
interface ApiService {

    // ---------- Cuenta ----------
    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: Registro): Sesion

    @POST("api/auth/login")
    suspend fun iniciarSesion(@Body datos: Login): Sesion

    @POST("api/auth/salir")
    suspend fun salir(): Response<Unit>

    // ---------- Perfil ----------
    @GET("api/perfil")
    suspend fun perfil(): Perfil

    @PUT("api/perfil")
    suspend fun cambiarNombre(@Body datos: NombreNuevo): Usuario

    @PUT("api/perfil/foto")
    suspend fun subirFoto(@Body datos: FotoNueva): Usuario

    @DELETE("api/perfil/foto")
    suspend fun quitarFoto(): Usuario

    @PUT("api/perfil/tema")
    suspend fun cambiarTema(@Body datos: TemaNuevo): Response<Unit>

    @PUT("api/perfil/contrasena")
    suspend fun cambiarContrasena(@Body datos: CambioContrasena): Response<Unit>

    // ---------- Mis tareas ----------
    @GET("api/tareas")
    suspend fun obtenerTodas(): List<Tarea>

    @POST("api/tareas")
    suspend fun crear(@Body tarea: Tarea): Tarea

    @PUT("api/tareas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body tarea: Tarea): Tarea

    @DELETE("api/tareas/{id}")
    suspend fun borrar(@Path("id") id: Long): Response<Unit>

    // ---------- Compartir ----------
    @GET("api/solicitudes")
    suspend fun solicitudes(): Solicitudes

    @POST("api/solicitudes")
    suspend fun enviarSolicitud(@Body datos: NuevaSolicitud): Solicitud

    @PUT("api/solicitudes/{id}/aceptar")
    suspend fun aceptar(@Path("id") id: Long): Solicitud

    @PUT("api/solicitudes/{id}/rechazar")
    suspend fun rechazar(@Path("id") id: Long): Solicitud

    @DELETE("api/solicitudes/{id}")
    suspend fun quitarSolicitud(@Path("id") id: Long): Response<Unit>

    @GET("api/compartidas")
    suspend fun compartidas(): List<Usuario>

    @GET("api/compartidas/{id}/tareas")
    suspend fun tareasDe(@Path("id") usuarioId: Long): List<Tarea>
}
