package com.example.todolist.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todolist.Conexion
import com.example.todolist.TareaViewModel
import com.example.todolist.data.Tarea
import com.example.todolist.ui.theme.Tema
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PantallaTareas(vm: TareaViewModel, onMenu: () -> Unit, onAjustes: () -> Unit) {
    val c = Tema.colores
    val tareas by vm.tareas.collectAsState()
    val conexion by vm.conexion.collectAsState()
    val mensaje by vm.mensaje.collectAsState()
    val mostrarConexion by vm.mostrarConexion.collectAsState()

    var filtro by rememberSaveable { mutableStateOf(categoriaTodas.nombre) }
    var textoNuevo by rememberSaveable { mutableStateOf("") }
    var tareaEnEdicion by remember { mutableStateOf<Tarea?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    // Pendientes primero; completadas al final.
    val visibles = tareas
        .filter { filtro == categoriaTodas.nombre || it.categoria == filtro }
        .sortedWith(compareBy<Tarea> { it.completada }.thenByDescending { it.id ?: 0L })

    fun agregar() {
        val texto = textoNuevo.trim()
        if (texto.isEmpty()) return
        val categoria = if (filtro == categoriaTodas.nombre) adivinarCategoria(texto) else filtro
        vm.agregar(texto, categoria)
        textoNuevo = ""
    }

    tareaEnEdicion?.let { tarea ->
        HojaEditarTarea(
            tarea = tarea,
            onGuardar = { texto, categoria ->
                vm.editar(tarea, texto, categoria)
                tareaEnEdicion = null
            },
            onEliminar = {
                vm.borrar(tarea)
                tareaEnEdicion = null
            },
            onCerrar = { tareaEnEdicion = null }
        )
    }

    Scaffold(
        containerColor = c.fondo,
        topBar = {
            BarraSuperior(titulo = "Tareas", onMenu = onMenu) {
                // Se puede ocultar desde Perfil; si no hay conexión, siempre se muestra.
                if (mostrarConexion || conexion == Conexion.SIN_CONEXION) {
                    IndicadorConexion(conexion, onClick = { vm.cargar() })
                }
            }
        },
        bottomBar = {
            BarraNuevaTarea(
                texto = textoNuevo,
                onTexto = { textoNuevo = it },
                onAgregar = { agregar() }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Resumen(completadas = tareas.count { it.completada }, total = tareas.size) }
            item { FiltroCategorias(filtro) { filtro = it } }
            item { Spacer(Modifier.height(2.dp)) }

            when {
                visibles.isNotEmpty() -> items(visibles, key = { it.id ?: it.hashCode().toLong() }) { tarea ->
                    TarjetaTarea(
                        tarea = tarea,
                        onAlternar = { vm.alternar(tarea) },
                        onEditar = { tareaEnEdicion = tarea },
                        onBorrar = { vm.borrar(tarea) },
                        modifier = Modifier.animateItem()
                    )
                }
                conexion == Conexion.SIN_CONEXION -> item {
                    EstadoSinConexion(onReintentar = { vm.cargar() }, onAjustes = onAjustes)
                }
                conexion == Conexion.EN_LINEA -> item { EstadoVacio(filtro) }
            }
        }
    }
}

// ---------- Indicador de conexión con el servidor ----------
@Composable
fun IndicadorConexion(conexion: Conexion, onClick: () -> Unit) {
    val c = Tema.colores
    val (color, texto) = when (conexion) {
        Conexion.EN_LINEA -> c.exito to "En línea"
        Conexion.CONECTANDO -> c.textoSecundario to "Conectando"
        Conexion.SIN_CONEXION -> c.error to "Sin conexión"
    }
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, c.borde, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(texto, style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = c.textoSecundario)
    }
}

// ---------- Resumen: fecha y progreso ----------
@Composable
fun Resumen(completadas: Int, total: Int) {
    val c = Tema.colores
    val tipo = androidx.compose.material3.MaterialTheme.typography
    val fecha = remember {
        SimpleDateFormat("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-SV"))
            .format(Date())
            .replaceFirstChar { it.uppercase() }
    }
    val progreso = if (total == 0) 0f else completadas.toFloat() / total
    val progresoAnimado by animateFloatAsState(progreso, label = "progreso")

    Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
        Text(fecha, style = tipo.bodyMedium, color = c.textoSecundario)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$completadas", style = tipo.headlineMedium, color = c.texto)
            Text(
                " / $total completadas",
                style = tipo.bodyMedium,
                color = c.textoSecundario,
                modifier = Modifier.padding(bottom = 3.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${(progreso * 100).toInt()} %",
                style = tipo.labelMedium,
                color = c.textoSecundario,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progresoAnimado },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50)),
            color = c.acento,
            trackColor = c.borde
        )
    }
}

// ---------- Filtro por categoría ----------
@Composable
fun FiltroCategorias(seleccion: String, onSeleccion: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf(categoriaTodas) + categorias, key = { it.nombre }) { cat ->
            ChipCategoria(cat, activa = cat.nombre == seleccion) { onSeleccion(cat.nombre) }
        }
    }
}

@Composable
fun ChipCategoria(cat: Categoria, activa: Boolean, onClick: () -> Unit) {
    val c = Tema.colores
    val fondo by animateColorAsState(if (activa) c.acento else c.superficie, label = "chipFondo")
    val contenido by animateColorAsState(if (activa) c.sobreAcento else c.texto, label = "chipTexto")
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(fondo)
            .border(1.dp, if (activa) Color.Transparent else c.borde, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            cat.icono,
            contentDescription = null,
            tint = if (activa) contenido else cat.color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(cat.nombre, style = androidx.compose.material3.MaterialTheme.typography.labelLarge, color = contenido)
    }
}

// ---------- Tarjeta de una tarea ----------
@Composable
fun TarjetaTarea(
    tarea: Tarea,
    onAlternar: () -> Unit,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier,
    soloLectura: Boolean = false,
    /** Nombre del dueño cuando la tarea es de otra persona (se muestra "De …"). */
    duenio: String? = null
) {
    val c = Tema.colores
    val cat = categoriaDe(tarea.categoria)
    val tipo = androidx.compose.material3.MaterialTheme.typography

    // Las tareas de otra persona llevan un fondo con tinte azul y borde de acento.
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (soloLectura) c.acentoSuave else c.superficie,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, if (soloLectura) c.acento.copy(alpha = 0.25f) else c.borde, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !soloLectura) { onEditar() }
    ) {
        Row(
            Modifier.padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CasillaCompletar(tarea.completada, if (soloLectura) null else onAlternar)
            Column(
                Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    tarea.texto,
                    style = tipo.bodyLarge,
                    color = if (tarea.completada) c.textoSecundario else c.texto,
                    textDecoration = if (tarea.completada) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(cat.icono, contentDescription = null, tint = cat.color, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(cat.nombre, style = tipo.labelMedium, color = c.textoSecundario)
                    if (duenio != null) {
                        Text("  ·  ", style = tipo.labelMedium, color = c.textoSecundario)
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = c.acento, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "De $duenio",
                            style = tipo.labelMedium,
                            color = c.acento,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (soloLectura) {
                Icon(
                    Icons.Outlined.Lock,
                    contentDescription = "Solo lectura",
                    tint = c.textoSecundario,
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .size(16.dp)
                )
            } else {
                IconButton(onClick = onBorrar) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Eliminar tarea",
                        tint = c.textoSecundario,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/** Casilla circular para marcar una tarea como completada (sin onClick = solo lectura). */
@Composable
fun CasillaCompletar(completada: Boolean, onClick: (() -> Unit)?) {
    val c = Tema.colores
    val fondo by animateColorAsState(if (completada) c.acento else Color.Transparent, label = "casilla")
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(fondo)
                .border(1.5.dp, if (completada) c.acento else c.textoSecundario, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (completada) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = "Completada",
                    tint = c.sobreAcento,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// ---------- Estados vacíos ----------
@Composable
fun EstadoVacio(filtro: String) {
    val c = Tema.colores
    val tipo = androidx.compose.material3.MaterialTheme.typography
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.TaskAlt, contentDescription = null, tint = c.textoSecundario, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(14.dp))
        Text(
            if (filtro == categoriaTodas.nombre) "Sin tareas" else "Sin tareas en $filtro",
            style = tipo.titleMedium,
            color = c.texto
        )
        Spacer(Modifier.height(4.dp))
        Text("Escribe abajo para crear la primera.", style = tipo.bodyMedium, color = c.textoSecundario)
    }
}

@Composable
fun EstadoSinConexion(onReintentar: () -> Unit, onAjustes: () -> Unit) {
    val c = Tema.colores
    val tipo = androidx.compose.material3.MaterialTheme.typography
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = c.textoSecundario, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(14.dp))
        Text("No hay conexión con el servidor", style = tipo.titleMedium, color = c.texto)
        Spacer(Modifier.height(4.dp))
        Text(
            "Verifica que el servidor esté encendido\no revisa la dirección en Ajustes.",
            style = tipo.bodyMedium,
            color = c.textoSecundario,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onAjustes, shape = RoundedCornerShape(10.dp)) { Text("Ajustes") }
            Button(
                onClick = onReintentar,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento)
            ) { Text("Reintentar") }
        }
    }
}

// ---------- Barra inferior para crear tareas ----------
@Composable
fun BarraNuevaTarea(texto: String, onTexto: (String) -> Unit, onAgregar: () -> Unit) {
    val c = Tema.colores
    val habilitado = texto.isNotBlank()
    Surface(color = c.fondo) {
        Column {
            HorizontalDivider(color = c.borde)
            Row(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = texto,
                    onValueChange = onTexto,
                    placeholder = { Text("Nueva tarea", color = c.textoSecundario) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = c.superficie,
                        unfocusedContainerColor = c.superficie,
                        focusedBorderColor = c.acento,
                        unfocusedBorderColor = c.borde,
                        focusedTextColor = c.texto,
                        unfocusedTextColor = c.texto,
                        cursorColor = c.acento
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAgregar() }),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (habilitado) c.acento else c.superficieAlta)
                        .clickable(enabled = habilitado) { onAgregar() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = "Agregar tarea",
                        tint = if (habilitado) c.sobreAcento else c.textoSecundario
                    )
                }
            }
        }
    }
}

// ---------- Hoja inferior para editar una tarea ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaEditarTarea(
    tarea: Tarea,
    onGuardar: (String, String) -> Unit,
    onEliminar: () -> Unit,
    onCerrar: () -> Unit
) {
    val c = Tema.colores
    val tipo = androidx.compose.material3.MaterialTheme.typography
    val estado = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var texto by remember(tarea.id) { mutableStateOf(tarea.texto) }
    var categoria by remember(tarea.id) { mutableStateOf(tarea.categoria) }
    val valido = texto.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = estado,
        containerColor = c.superficie,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text("Editar tarea", style = tipo.titleLarge, color = c.texto)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Descripción") },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = c.acento,
                    unfocusedBorderColor = c.borde,
                    focusedLabelColor = c.acento,
                    cursorColor = c.acento
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(18.dp))
            Text("CATEGORÍA", style = tipo.labelSmall, color = c.textoSecundario)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categorias, key = { it.nombre }) { cat ->
                    ChipCategoria(cat, activa = cat.nombre == categoria) { categoria = cat.nombre }
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onEliminar) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = c.error, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Eliminar", color = c.error)
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onCerrar, shape = RoundedCornerShape(10.dp)) { Text("Cancelar", color = c.texto) }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onGuardar(texto, categoria) },
                    enabled = valido,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento)
                ) { Text("Guardar") }
            }
        }
    }
}
