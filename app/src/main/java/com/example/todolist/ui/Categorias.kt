package com.example.todolist.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** Categoría con icono de línea y un color sobrio que la identifica. */
data class Categoria(val nombre: String, val icono: ImageVector, val color: Color)

val categorias = listOf(
    Categoria("Personal", Icons.Outlined.Person, Color(0xFF5B6B85)),
    Categoria("Estudio", Icons.Outlined.School, Color(0xFF4A5FC1)),
    Categoria("Trabajo", Icons.Outlined.WorkOutline, Color(0xFF2B7A78)),
    Categoria("Compras", Icons.Outlined.ShoppingCart, Color(0xFFB07A2A)),
    Categoria("Finanzas", Icons.Outlined.AccountBalanceWallet, Color(0xFF3E8E5E))
)

/** Opción del filtro que muestra todas las tareas. */
val categoriaTodas = Categoria("Todas", Icons.Outlined.Inbox, Color(0xFF6B7079))

fun categoriaDe(nombre: String): Categoria =
    categorias.firstOrNull { it.nombre == nombre } ?: categorias.first()

// ---------- Asignación automática de categoría por palabras clave ----------
private val palabrasClave = mapOf(
    "Estudio" to listOf("tarea", "parcial", "programación", "programacion", "estudiar", "clase", "examen", "proyecto", "investigación"),
    "Trabajo" to listOf("estatus", "status", "bandeja", "software", "reunión", "reunion", "informe", "ticket", "correo"),
    "Compras" to listOf("comprar", "botas", "mercado", "tienda", "súper", "super"),
    "Finanzas" to listOf("pagar", "recibo", "netflix", "disney", "vix", "claro", "deber", "deuda", "banco")
)

fun adivinarCategoria(texto: String): String {
    val t = texto.lowercase()
    for ((categoria, palabras) in palabrasClave) {
        if (palabras.any { t.contains(it) }) return categoria
    }
    return "Personal"
}
