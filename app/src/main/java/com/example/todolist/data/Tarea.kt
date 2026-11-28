package com.example.todolist.data

/**
 * Tarea tal como la envía y recibe la API del backend (/api/tareas).
 * El id lo genera el servidor; al crear una tarea se envía en null.
 */
data class Tarea(
    val id: Long? = null,
    val texto: String,
    val categoria: String,
    val completada: Boolean = false
)
