package com.example.todolist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Colores de la app. Neutros con un solo acento azul marino. */
@Immutable
data class Colores(
    val fondo: Color,
    val superficie: Color,
    val superficieAlta: Color,
    val borde: Color,
    val texto: Color,
    val textoSecundario: Color,
    val acento: Color,
    val sobreAcento: Color,
    val acentoSuave: Color,
    val exito: Color,
    val error: Color,
    val oscuro: Boolean
)

val ColoresClaros = Colores(
    fondo = Color(0xFFF5F5F3),
    superficie = Color(0xFFFFFFFF),
    superficieAlta = Color(0xFFEFEFEC),
    borde = Color(0xFFE3E3DF),
    texto = Color(0xFF16181D),
    textoSecundario = Color(0xFF6B7079),
    acento = Color(0xFF1F3A5F),
    sobreAcento = Color(0xFFFFFFFF),
    acentoSuave = Color(0xFFE6EBF2),
    exito = Color(0xFF2E7D5B),
    error = Color(0xFFB3261E),
    oscuro = false
)

val ColoresOscuros = Colores(
    fondo = Color(0xFF0E1013),
    superficie = Color(0xFF16191E),
    superficieAlta = Color(0xFF1E2228),
    borde = Color(0xFF272B32),
    texto = Color(0xFFE7E9EC),
    textoSecundario = Color(0xFF8B919B),
    acento = Color(0xFF8DB0E6),
    sobreAcento = Color(0xFF0E1013),
    acentoSuave = Color(0xFF1C2635),
    exito = Color(0xFF5CC197),
    error = Color(0xFFF2B8B5),
    oscuro = true
)

val LocalColores = staticCompositionLocalOf { ColoresClaros }

/** Acceso corto: Tema.colores.texto */
object Tema {
    val colores: Colores
        @Composable get() = LocalColores.current
}

private val Tipografia = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.6.sp)
)

@Composable
fun ToDoListTheme(oscuro: Boolean, content: @Composable () -> Unit) {
    val c = if (oscuro) ColoresOscuros else ColoresClaros
    val esquema = if (oscuro) {
        darkColorScheme(
            primary = c.acento, onPrimary = c.sobreAcento,
            background = c.fondo, onBackground = c.texto,
            surface = c.superficie, onSurface = c.texto,
            surfaceVariant = c.superficieAlta, onSurfaceVariant = c.textoSecundario,
            outline = c.borde, outlineVariant = c.borde, error = c.error
        )
    } else {
        lightColorScheme(
            primary = c.acento, onPrimary = c.sobreAcento,
            background = c.fondo, onBackground = c.texto,
            surface = c.superficie, onSurface = c.texto,
            surfaceVariant = c.superficieAlta, onSurfaceVariant = c.textoSecundario,
            outline = c.borde, outlineVariant = c.borde, error = c.error
        )
    }
    CompositionLocalProvider(LocalColores provides c) {
        MaterialTheme(colorScheme = esquema, typography = Tipografia, content = content)
    }
}
