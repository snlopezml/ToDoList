package com.example.todolist.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.todolist.TareaViewModel
import com.example.todolist.ui.theme.Tema
import java.text.SimpleDateFormat
import java.util.Locale

/** Perfil: foto, nombre, resumen, contraseña y preferencias. */
@Composable
fun PantallaPerfil(vm: TareaViewModel, onMenu: () -> Unit) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    val usuario by vm.usuario.collectAsState()
    val perfil by vm.perfil.collectAsState()
    val subiendo by vm.subiendoFoto.collectAsState()
    val mostrarConexion by vm.mostrarConexion.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val foco = LocalFocusManager.current

    val yo = usuario ?: return
    var nombre by remember(yo.nombre) { mutableStateOf(yo.nombre) }
    var cambiandoContrasena by remember { mutableStateOf(false) }

    // Selector de fotos de Android (no necesita permisos).
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.subirFoto(uri)
    }
    fun abrirGaleria() = elegirFoto.launch(
        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )

    LaunchedEffect(Unit) { vm.cargarPerfil() }
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    if (cambiandoContrasena) {
        DialogoContrasena(vm, onCerrar = { cambiandoContrasena = false })
    }

    Scaffold(
        containerColor = c.fondo,
        topBar = { BarraSuperior(titulo = "Perfil", onMenu = onMenu) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ---------- Foto y nombre ----------
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(Modifier.clickable(enabled = !subiendo) { abrirGaleria() }) {
                        Avatar(yo.nombre, tamano = 104.dp, foto = yo.foto)
                    }
                    if (subiendo) {
                        CircularProgressIndicator(
                            color = c.acento,
                            strokeWidth = 3.dp,
                            modifier = Modifier
                                .size(104.dp)
                                .align(Alignment.Center)
                        )
                    }
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(c.acento)
                            .border(3.dp, c.fondo, CircleShape)
                            .clickable(enabled = !subiendo) { abrirGaleria() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = "Cambiar foto", tint = c.sobreAcento, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(yo.nombre, style = tipo.titleLarge, color = c.texto, textAlign = TextAlign.Center)
                Text("@${yo.usuario}", style = tipo.bodyMedium, color = c.textoSecundario)
                if (yo.foto != null) {
                    TextButton(onClick = { vm.quitarFoto() }, enabled = !subiendo) {
                        Text("Quitar foto", color = c.textoSecundario)
                    }
                } else {
                    TextButton(onClick = { abrirGaleria() }, enabled = !subiendo) {
                        Text("Agregar foto", color = c.acento)
                    }
                }
            }

            // ---------- Resumen ----------
            perfil?.let { p ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Dato("${p.tareas}", "Tareas", Modifier.weight(1f))
                    Dato("${p.completadas}", "Completadas", Modifier.weight(1f))
                    Dato("${p.compartesCon}", "Ven tus tareas", Modifier.weight(1f))
                }
            }

            // ---------- Datos de la cuenta ----------
            GrupoAjustes("Datos de la cuenta") {
                Column(Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { if (it.length <= 60) nombre = it },
                        label = { Text("Nombre para mostrar") },
                        leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = coloresCampo(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (nombre.trim() != yo.nombre && nombre.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                foco.clearFocus()
                                vm.cambiarNombre(nombre)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Guardar nombre") }
                    }
                }
                HorizontalDivider(color = c.borde)
                FilaAjuste(Icons.Outlined.AlternateEmail, "Usuario", "@${yo.usuario} · no se puede cambiar")
                perfil?.creado?.let { creado ->
                    HorizontalDivider(color = c.borde)
                    FilaAjuste(Icons.Outlined.CalendarMonth, "Miembro desde", fechaBonita(creado))
                }
            }

            // ---------- Seguridad ----------
            GrupoAjustes("Seguridad") {
                FilaAjuste(Icons.Outlined.Lock, "Contraseña", "••••••••") {
                    TextButton(onClick = { cambiandoContrasena = true }) { Text("Cambiar", color = c.acento) }
                }
                Text(
                    "Tu contraseña se guarda cifrada: nadie puede verla, ni siquiera tú. Solo se puede cambiar.",
                    style = tipo.bodyMedium,
                    color = c.textoSecundario,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                )
            }

            // ---------- Preferencias ----------
            GrupoAjustes("Preferencias") {
                FilaAjuste(Icons.Outlined.Wifi, "Indicador \"En línea\"", "Mostrarlo arriba en Tareas") {
                    Switch(
                        checked = mostrarConexion,
                        onCheckedChange = { vm.cambiarMostrarConexion(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = c.sobreAcento,
                            checkedTrackColor = c.acento,
                            uncheckedThumbColor = c.textoSecundario,
                            uncheckedTrackColor = c.superficieAlta,
                            uncheckedBorderColor = c.borde
                        )
                    )
                }
            }

            // ---------- Cerrar sesión ----------
            OutlinedButton(
                onClick = { vm.cerrarSesion() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = c.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión", color = c.error)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Cuadro con un número y su etiqueta. */
@Composable
private fun Dato(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    val c = Tema.colores
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.superficie)
            .border(1.dp, c.borde, RoundedCornerShape(14.dp))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(valor, style = MaterialTheme.typography.headlineMedium, color = c.texto)
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = c.textoSecundario, textAlign = TextAlign.Center)
    }
}

/** Ventana para cambiar la contraseña. */
@Composable
private fun DialogoContrasena(vm: TareaViewModel, onCerrar: () -> Unit) {
    val c = Tema.colores
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var ver by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }

    val coinciden = nueva == confirmar
    val valido = actual.isNotEmpty() && nueva.length >= 6 && coinciden

    AlertDialog(
        onDismissRequest = { if (!guardando) onCerrar() },
        containerColor = c.superficie,
        title = { Text("Cambiar contraseña", color = c.texto) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoContrasena(actual, { actual = it }, "Contraseña actual", ver) { ver = !ver }
                CampoContrasena(nueva, { nueva = it }, "Nueva (mínimo 6)", ver) { ver = !ver }
                CampoContrasena(confirmar, { confirmar = it }, "Confirmar nueva", ver) { ver = !ver }
                if (confirmar.isNotEmpty() && !coinciden) {
                    Text("Las contraseñas no coinciden.", style = MaterialTheme.typography.bodyMedium, color = c.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    guardando = true
                    vm.cambiarContrasena(actual, nueva) { ok ->
                        guardando = false
                        if (ok) onCerrar()
                    }
                },
                enabled = valido && !guardando,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento)
            ) { Text(if (guardando) "Guardando…" else "Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !guardando) { Text("Cancelar", color = c.texto) }
        }
    )
}

@Composable
private fun CampoContrasena(valor: String, onValor: (String) -> Unit, etiqueta: String, ver: Boolean, onVer: () -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = if (ver) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onVer) {
                Icon(
                    if (ver) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (ver) "Ocultar" else "Mostrar"
                )
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = coloresCampo(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun coloresCampo() = Tema.colores.let { c ->
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = c.acento,
        unfocusedBorderColor = c.borde,
        focusedLabelColor = c.acento,
        focusedLeadingIconColor = c.acento,
        unfocusedLeadingIconColor = c.textoSecundario,
        cursorColor = c.acento
    )
}

/** "2026-11-28T15:48:21.5" -> "28 de noviembre de 2026" (funciona desde Android 7) */
private fun fechaBonita(iso: String): String = runCatching {
    val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.take(10))!!
    SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-SV")).format(fecha)
}.getOrDefault(iso.take(10))
