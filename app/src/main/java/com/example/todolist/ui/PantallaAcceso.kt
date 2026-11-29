package com.example.todolist.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.ui.res.painterResource
import com.example.todolist.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.todolist.TareaViewModel
import com.example.todolist.ui.theme.Tema

/** Pantalla de inicio de sesión y creación de cuenta. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAcceso(vm: TareaViewModel) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    val cargando by vm.cargandoAcceso.collectAsState()
    val error by vm.errorAcceso.collectAsState()
    val servidor by vm.servidor.collectAsState()
    val foco = LocalFocusManager.current

    var registro by rememberSaveable { mutableStateOf(false) }
    var usuario by rememberSaveable { mutableStateOf("") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var verContrasena by rememberSaveable { mutableStateOf(false) }
    var mantener by rememberSaveable { mutableStateOf(false) }
    var editarServidor by rememberSaveable { mutableStateOf(false) }
    var direccion by remember(servidor) { mutableStateOf(servidor) }

    val valido = usuario.isNotBlank() && contrasena.isNotBlank() && (!registro || nombre.isNotBlank())

    fun enviar() {
        if (!valido || cargando) return
        foco.clearFocus()
        if (registro) vm.registrarse(usuario, nombre, contrasena, mantener)
        else vm.iniciarSesion(usuario, contrasena, mantener)
    }

    // Colores propios del inicio de sesión: no cambian con el tema claro/oscuro de nadie.
    val blanco = Color.White
    val blancoSuave = Color.White.copy(alpha = 0.72f)

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1F3A5F), Color(0xFF12223A))))
    ) {
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        // ---------- Marca ----------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF4F3F0)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "Logo de ToDoList",
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("ToDoList", style = tipo.titleLarge, color = blanco)
                Text("Gestor de tareas", style = tipo.bodyMedium, color = blancoSuave)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(
            "Organiza tus tareas\ny compártelas con tu equipo.",
            style = tipo.headlineMedium,
            color = blanco
        )
        Spacer(Modifier.height(24.dp))

        // ---------- Tarjeta del formulario ----------
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.superficie)
                .padding(20.dp)
        ) {
        Text(if (registro) "Crea tu cuenta" else "Bienvenida/o", style = tipo.titleLarge, color = c.texto)
        Spacer(Modifier.height(4.dp))
        Text(
            if (registro) "Tus tareas son privadas. Tú decides con quién compartirlas."
            else "Inicia sesión para ver tus tareas.",
            style = tipo.bodyMedium,
            color = c.textoSecundario
        )
        Spacer(Modifier.height(20.dp))

        // ---------- Iniciar sesión / Crear cuenta ----------
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(false to "Iniciar sesión", true to "Crear cuenta").forEachIndexed { i, (esRegistro, texto) ->
                SegmentedButton(
                    selected = registro == esRegistro,
                    onClick = {
                        registro = esRegistro
                        vm.limpiarErrorAcceso()
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = c.acentoSuave,
                        activeContentColor = c.acento,
                        inactiveContainerColor = c.superficie,
                        inactiveContentColor = c.texto,
                        activeBorderColor = c.borde,
                        inactiveBorderColor = c.borde
                    ),
                    icon = {},
                    label = { Text(texto) }
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        // ---------- Campos ----------
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoAcceso(
                valor = usuario,
                onValor = { usuario = it.replace(" ", "").lowercase() },
                etiqueta = "Usuario",
                icono = Icons.Outlined.AlternateEmail,
                ayuda = if (registro) "De 3 a 20 caracteres: letras, números, punto o guion bajo." else null
            )
            AnimatedVisibility(registro) {
                CampoAcceso(
                    valor = nombre,
                    onValor = { nombre = it },
                    etiqueta = "Nombre para mostrar",
                    icono = Icons.Outlined.Badge
                )
            }
            CampoAcceso(
                valor = contrasena,
                onValor = { contrasena = it },
                etiqueta = "Contraseña",
                icono = Icons.Outlined.Lock,
                ayuda = if (registro) "Mínimo 6 caracteres." else null,
                contrasena = true,
                verContrasena = verContrasena,
                onVerContrasena = { verContrasena = !verContrasena },
                alTerminar = { enviar() }
            )
        }

        // ---------- Mantener sesión ----------
        Row(
            Modifier
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { mantener = !mantener }
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = mantener,
                onCheckedChange = { mantener = it },
                colors = CheckboxDefaults.colors(checkedColor = c.acento, uncheckedColor = c.textoSecundario)
            )
            Text("Mantener sesión iniciada", style = tipo.bodyMedium, color = c.texto)
        }

        if (error != null) {
            Spacer(Modifier.height(14.dp))
            Text(error ?: "", style = tipo.bodyMedium, color = c.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { enviar() },
            enabled = valido && !cargando,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (cargando) {
                CircularProgressIndicator(color = c.sobreAcento, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Text(if (registro) "Crear cuenta" else "Iniciar sesión")
            }
        }

        } // fin de la tarjeta

        // ---------- Servidor ----------
        Spacer(Modifier.height(20.dp))
        Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Dns, contentDescription = null, tint = blancoSuave, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "${nombreServidor(servidor)} · ${servidor.removePrefix("https://").removePrefix("http://").removeSuffix("/")}",
                style = tipo.labelMedium,
                color = blancoSuave,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { editarServidor = !editarServidor }) {
                Text(if (editarServidor) "Cerrar" else "Cambiar servidor", color = blanco)
            }
        }
        AnimatedVisibility(editarServidor) {
            Column(
                Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.superficie)
                    .padding(12.dp)
            ) {
            SelectorServidor(servidor, onElegir = {
                vm.cambiarServidor(it)
                editarServidor = false
            })
            Spacer(Modifier.height(10.dp))
            Text("O escribe otra dirección:", style = tipo.labelMedium, color = c.textoSecundario)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    singleLine = true,
                    placeholder = { Text("http://192.168.1.48:8080") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = c.acento,
                        unfocusedBorderColor = c.borde,
                        cursorColor = c.acento
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        foco.clearFocus()
                        vm.cambiarServidor(direccion)
                        editarServidor = false
                    },
                    enabled = direccion.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento)
                ) { Text("Guardar") }
            }
            }
        }
    }
    } // fin del fondo azul
}

@Composable
private fun CampoAcceso(
    valor: String,
    onValor: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    ayuda: String? = null,
    contrasena: Boolean = false,
    verContrasena: Boolean = false,
    onVerContrasena: () -> Unit = {},
    alTerminar: () -> Unit = {}
) {
    val c = Tema.colores
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp)) },
        trailingIcon = if (contrasena) {
            {
                IconButton(onClick = onVerContrasena) {
                    Icon(
                        if (verContrasena) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (verContrasena) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            }
        } else null,
        supportingText = if (ayuda != null) {
            { Text(ayuda) }
        } else null,
        singleLine = true,
        visualTransformation = if (contrasena && !verContrasena) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (contrasena) KeyboardType.Password else KeyboardType.Text,
            imeAction = if (contrasena) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onDone = { alTerminar() }),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = c.superficie,
            unfocusedContainerColor = c.superficie,
            focusedBorderColor = c.acento,
            unfocusedBorderColor = c.borde,
            focusedLabelColor = c.acento,
            focusedLeadingIconColor = c.acento,
            unfocusedLeadingIconColor = c.textoSecundario,
            cursorColor = c.acento
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
