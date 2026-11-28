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

    @GET("api/tareas")
    suspend fun obtenerTodas(): List<Tarea>

    @POST("api/tareas")
    suspend fun crear(@Body tarea: Tarea): Tarea

    @PUT("api/tareas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body tarea: Tarea): Tarea

    @DELETE("api/tareas/{id}")
    suspend fun borrar(@Path("id") id: Long): Response<Unit>
}
