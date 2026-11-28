package com.example.todolist.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todolist.TareaViewModel
import com.example.todolist.data.Solicitud
import com.example.todolist.data.Tarea
import com.example.todolist.data.Usuario
import com.example.todolist.ui.theme.Tema

/**
 * Compartir tareas:
 * - pedir acceso a otra persona,
 * - aceptar o rechazar las solicitudes que me llegan,
 * - ver las tareas de quienes me dieron acceso (solo lectura),
 * - quitar el acceso a quien ya no quiero que vea mis tareas.
 */
@Composable
fun PantallaCompartidas(vm: TareaViewModel, onMenu: () -> Unit) {
    val viendo by vm.viendo.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.cargarCompartir() }
    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    val persona = viendo
    if (persona != null) {
        BackHandler { vm.dejarDeVer() }
        TareasDePersona(vm, persona, snackbar)
    } else {
        ListaCompartir(vm, onMenu, snackbar)
    }
}

@Composable
private fun ListaCompartir(vm: TareaViewModel, onMenu: () -> Unit, snackbar: SnackbarHostState) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    val solicitudes by vm.solicitudes.collectAsState()
    val compartidas by vm.compartidas.collectAsState()
    val foco = LocalFocusManager.current
    var usuarioNuevo by rememberSaveable { mutableStateOf("") }

    val pendientesRecibidas = solicitudes.recibidas.filter { it.pendiente }
    val conAcceso = solicitudes.recibidas.filter { it.aceptada }
    val enviadas = solicitudes.enviadas.filter { !it.aceptada }

    fun enviar() {
        if (usuarioNuevo.isBlank()) return
        foco.clearFocus()
        vm.enviarSolicitud(usuarioNuevo)
        usuarioNuevo = ""
    }

    Scaffold(
        containerColor = c.fondo,
        topBar = {
            BarraSuperior(titulo = "Compartidas", onMenu = onMenu) {
                IconButton(onClick = { vm.cargarCompartir() }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar", tint = c.textoSecundario)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ---------- Pedir acceso ----------
            item {
                GrupoAjustes("Pedir acceso") {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Escribe el usuario de tu compañera o compañero. Cuando acepte, verás sus tareas aquí.",
                            style = tipo.bodyMedium,
                            color = c.textoSecundario
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = usuarioNuevo,
                                onValueChange = { usuarioNuevo = it.replace(" ", "").lowercase() },
                                placeholder = { Text("usuario", color = c.textoSecundario) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.AlternateEmail, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { enviar() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = c.acento,
                                    unfocusedBorderColor = c.borde,
                                    focusedLeadingIconColor = c.acento,
                                    unfocusedLeadingIconColor = c.textoSecundario,
                                    cursorColor = c.acento
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { enviar() },
                                enabled = usuarioNuevo.isNotBlank(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento),
                                modifier = Modifier.height(52.dp)
                            ) { Text("Enviar") }
                        }
                    }
                }
            }

            // ---------- Solicitudes recibidas ----------
            if (pendientesRecibidas.isNotEmpty()) {
                item {
                    GrupoAjustes("Solicitudes recibidas · ${pendientesRecibidas.size}") {
                        pendientesRecibidas.forEachIndexed { i, s ->
                            if (i > 0) HorizontalDivider(color = c.borde)
                            FilaPersona(s.solicitante, "Quiere ver tus tareas") {
                                OutlinedButton(
                                    onClick = { vm.rechazar(s) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) { Text("Rechazar", color = c.texto) }
                                Spacer(Modifier.width(6.dp))
                                Button(
                                    onClick = { vm.aceptar(s) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento)
                                ) { Text("Aceptar") }
                            }
                        }
                    }
                }
            }

            // ---------- Compartidas conmigo ----------
            item {
                GrupoAjustes("Compartidas conmigo") {
                    if (compartidas.isEmpty()) {
                        Text(
                            "Aún nadie te ha dado acceso a sus tareas.",
                            style = tipo.bodyMedium,
                            color = c.textoSecundario,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    compartidas.forEachIndexed { i, persona ->
                        if (i > 0) HorizontalDivider(color = c.borde)
                        val solicitud = solicitudes.enviadas.firstOrNull { it.destinatario.id == persona.id }
                        FilaPersona(persona, "Ver tareas", onClick = { vm.verTareasDe(persona) }) {
                            if (solicitud != null) {
                                TextButton(onClick = {
                                    vm.quitar(solicitud, "Dejaste de ver las tareas de ${persona.nombre}")
                                }) { Text("Dejar", color = c.textoSecundario) }
                            }
                            Icon(
                                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = c.textoSecundario
                            )
                        }
                    }
                }
            }

            // ---------- Quiénes ven mis tareas ----------
            item {
                GrupoAjustes("Pueden ver mis tareas") {
                    if (conAcceso.isEmpty()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = c.textoSecundario, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tus tareas son privadas.", style = tipo.bodyMedium, color = c.textoSecundario)
                        }
                    }
                    conAcceso.forEachIndexed { i, s ->
                        if (i > 0) HorizontalDivider(color = c.borde)
                        FilaPersona(s.solicitante, "Tiene acceso a tus tareas") {
                            TextButton(onClick = {
                                vm.quitar(s, "Le quitaste el acceso a ${s.solicitante.nombre}")
                            }) { Text("Quitar", color = c.error) }
                        }
                    }
                }
            }

            // ---------- Solicitudes enviadas ----------
            if (enviadas.isNotEmpty()) {
                item {
                    GrupoAjustes("Solicitudes enviadas") {
                        enviadas.forEachIndexed { i, s ->
                            if (i > 0) HorizontalDivider(color = c.borde)
                            FilaPersona(s.destinatario, if (s.pendiente) "Pendiente" else "Rechazada") {
                                TextButton(onClick = { vm.quitar(s, "Solicitud eliminada") }) {
                                    Text(if (s.pendiente) "Cancelar" else "Quitar", color = c.textoSecundario)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tareas de otra persona, en modo solo lectura. */
@Composable
private fun TareasDePersona(vm: TareaViewModel, persona: Usuario, snackbar: SnackbarHostState) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    val tareas by vm.tareasAjenas.collectAsState()

    Scaffold(
        containerColor = c.fondo,
        topBar = {
            BarraVolver(titulo = "Tareas compartidas", subtitulo = "No son tuyas · solo lectura", onVolver = { vm.dejarDeVer() }) {
                IconButton(onClick = { vm.verTareasDe(persona) }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar", tint = c.textoSecundario)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val lista = tareas
        if (lista == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = c.acento, strokeWidth = 2.dp) }
            return@Scaffold
        }
        val ordenadas = lista.sortedWith(compareBy<Tarea> { it.completada }.thenByDescending { it.id ?: 0L })
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { CabeceraCompartida(persona, completadas = lista.count { it.completada }, total = lista.size) }
            if (ordenadas.isEmpty()) {
                item {
                    Text(
                        "${persona.nombre} no tiene tareas todavía.",
                        style = tipo.bodyMedium,
                        color = c.textoSecundario,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
            items(ordenadas, key = { it.id ?: it.hashCode().toLong() }) { tarea ->
                TarjetaTarea(
                    tarea = tarea,
                    onAlternar = {},
                    onEditar = {},
                    onBorrar = {},
                    soloLectura = true,
                    duenio = persona.nombre.substringBefore(" ")
                )
            }
        }
    }
}

/** Tarjeta superior que deja claro de quién son las tareas que se están viendo. */
@Composable
private fun CabeceraCompartida(persona: Usuario, completadas: Int, total: Int) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    val progreso = if (total == 0) 0f else completadas.toFloat() / total
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.superficie)
            .border(1.dp, c.borde, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(persona.nombre, tamano = 48.dp, foto = persona.foto)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Tareas de ${persona.nombre}", style = tipo.titleMedium, color = c.texto, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("@${persona.usuario} · compartidas contigo", style = tipo.bodyMedium, color = c.textoSecundario)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta(Icons.Outlined.Lock, "Solo lectura")
            Etiqueta(Icons.Outlined.TaskAlt, "$completadas / $total completadas")
        }
        Spacer(Modifier.height(14.dp))
        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50)),
            color = c.acento,
            trackColor = c.borde
        )
    }
}

@Composable
private fun Etiqueta(icono: ImageVector, texto: String) {
    val c = Tema.colores
    Row(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.acentoSuave)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = c.acento, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, color = c.acento)
    }
}

/** Fila con avatar, nombre, @usuario, un detalle y acciones a la derecha. */
@Composable
private fun FilaPersona(
    persona: Usuario,
    detalle: String,
    onClick: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(persona.nombre, foto = persona.foto)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(persona.nombre, style = tipo.titleMedium, color = c.texto, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "@${persona.usuario} · $detalle",
                style = tipo.bodyMedium,
                color = c.textoSecundario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        acciones()
    }
}

/** Barra superior con flecha para regresar. */
@Composable
private fun BarraVolver(
    titulo: String,
    subtitulo: String,
    onVolver: () -> Unit,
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
        IconButton(onClick = onVolver) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver", tint = c.texto)
        }
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, color = c.texto, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitulo, style = MaterialTheme.typography.labelMedium, color = c.textoSecundario)
        }
        acciones()
    }
}
