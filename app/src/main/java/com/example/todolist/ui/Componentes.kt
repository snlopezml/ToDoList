package com.example.todolist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Computer
import com.example.todolist.data.ApiClient
import com.example.todolist.data.Preferencias
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.todolist.ui.theme.Tema

/** Barra superior: botón de menú, título y acciones a la derecha. */
@Composable
fun BarraSuperior(
    titulo: String,
    onMenu: () -> Unit,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    val c = Tema.colores
    Row(
        Modifier
            .fillMaxWidth()
            .background(c.fondo)
            .statusBarsPadding()
            .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Outlined.Menu, contentDescription = "Abrir menú", tint = c.texto)
        }
        Spacer(Modifier.width(4.dp))
        Text(
            titulo,
            style = MaterialTheme.typography.titleLarge,
            color = c.texto,
            modifier = Modifier.weight(1f)
        )
        acciones()
    }
}

/** Grupo de ajustes con título en mayúsculas y borde fino. */
@Composable
fun GrupoAjustes(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    val c = Tema.colores
    Column(Modifier.fillMaxWidth()) {
        Text(
            titulo.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = c.textoSecundario,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(c.superficie)
                .border(1.dp, c.borde, RoundedCornerShape(14.dp)),
            content = contenido
        )
    }
}

/** Fila con icono, título, subtítulo y un control opcional a la derecha. */
@Composable
fun FilaAjuste(
    icono: ImageVector,
    titulo: String,
    subtitulo: String? = null,
    extra: @Composable () -> Unit = {}
) {
    val c = Tema.colores
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(c.acentoSuave),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = c.acento, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = c.texto)
            if (subtitulo != null) {
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = c.textoSecundario)
            }
        }
        extra()
    }
}

/** Foto de perfil en círculo; si no hay foto, muestra la inicial del nombre. */
@Composable
fun Avatar(nombre: String, tamano: Dp = 38.dp, foto: String? = null) {
    val c = Tema.colores
    val imagen = remember(foto) { decodificarFoto(foto) }
    Box(
        Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(c.acentoSuave),
        contentAlignment = Alignment.Center
    ) {
        if (imagen != null) {
            Image(
                bitmap = imagen,
                contentDescription = "Foto de $nombre",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(tamano)
            )
        } else {
            Text(
                nombre.trim().take(1).uppercase().ifEmpty { "?" },
                style = if (tamano >= 64.dp) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
                color = c.acento
            )
        }
    }
}

/** Convierte la foto en Base64 a una imagen (null si no hay o no es válida). */
private fun decodificarFoto(foto: String?): ImageBitmap? {
    if (foto.isNullOrBlank()) return null
    return runCatching {
        val bytes = Base64.decode(foto, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

/** Nombre corto del servidor: "Nube", "Mi PC" u "Otro". */
fun nombreServidor(direccion: String): String = when (ApiClient.normalizar(direccion)) {
    Preferencias.SERVIDOR_NUBE -> "Nube"
    Preferencias.SERVIDOR_PC -> "Mi PC"
    else -> "Otro servidor"
}

/** Botones para cambiar de servidor con un toque: ☁ Nube o 💻 Mi PC. */
@Composable
fun SelectorServidor(actual: String, onElegir: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = Tema.colores
    val opciones = listOf(
        Triple("Nube", Icons.Outlined.Cloud, Preferencias.SERVIDOR_NUBE),
        Triple("Mi PC", Icons.Outlined.Computer, Preferencias.SERVIDOR_PC)
    )
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { (nombre, icono, url) ->
            val activo = ApiClient.normalizar(actual) == url
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (activo) c.acento else c.superficie)
                    .border(1.dp, if (activo) c.acento else c.borde, RoundedCornerShape(10.dp))
                    .clickable { onElegir(url) }
                    .padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icono, contentDescription = null, tint = if (activo) c.sobreAcento else c.acento, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(nombre, style = MaterialTheme.typography.labelLarge, color = if (activo) c.sobreAcento else c.texto)
            }
        }
    }
}
