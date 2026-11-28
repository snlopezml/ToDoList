package com.example.todolist.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.todolist.Conexion
import com.example.todolist.TareaViewModel
import com.example.todolist.data.ModoTema
import com.example.todolist.data.Preferencias
import com.example.todolist.ui.theme.Tema

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAjustes(
    vm: TareaViewModel,
    modoTema: ModoTema,
    onModoTema: (ModoTema) -> Unit,
    onMenu: () -> Unit
) {
    val c = Tema.colores
    val tipo = MaterialTheme.typography
    val servidor by vm.servidor.collectAsState()
    val conexion by vm.conexion.collectAsState()
    val usuario by vm.usuario.collectAsState()
    var direccion by remember(servidor) { mutableStateOf(servidor) }
    val foco = LocalFocusManager.current

    Scaffold(
        containerColor = c.fondo,
        topBar = { BarraSuperior(titulo = "Ajustes", onMenu = onMenu) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ---------- Cuenta ----------
            usuario?.let { u ->
                GrupoAjustes("Cuenta") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(u.nombre)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.nombre, style = tipo.titleMedium, color = c.texto)
                            Text("@${u.usuario}", style = tipo.bodyMedium, color = c.textoSecundario)
                        }
                        TextButton(onClick = { vm.cerrarSesion() }) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = c.error, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Salir", color = c.error)
                        }
                    }
                }
            }

            // ---------- Apariencia ----------
            GrupoAjustes("Apariencia") {
                FilaAjuste(Icons.Outlined.SettingsBrightness, "Tema", "Claro, oscuro o según el sistema")
                SingleChoiceSegmentedButtonRow(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    val opciones = listOf(
                        Triple(ModoTema.SISTEMA, "Sistema", Icons.Outlined.SettingsBrightness),
                        Triple(ModoTema.CLARO, "Claro", Icons.Outlined.LightMode),
                        Triple(ModoTema.OSCURO, "Oscuro", Icons.Outlined.DarkMode)
                    )
                    opciones.forEachIndexed { i, (modo, nombre, icono) ->
                        SegmentedButton(
                            selected = modoTema == modo,
                            onClick = { onModoTema(modo) },
                            shape = SegmentedButtonDefaults.itemShape(index = i, count = opciones.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = c.acentoSuave,
                                activeContentColor = c.acento,
                                inactiveContainerColor = c.superficie,
                                inactiveContentColor = c.texto,
                                activeBorderColor = c.borde,
                                inactiveBorderColor = c.borde
                            ),
                            icon = { Icon(icono, contentDescription = null) },
                            label = { Text(nombre) }
                        )
                    }
                }
            }

            // ---------- Servidor ----------
            GrupoAjustes("Servidor") {
                FilaAjuste(Icons.Outlined.Dns, "Dirección de la API", "Red local o servidor en la nube") {
                    IndicadorConexion(conexion, onClick = { vm.cargar() })
                }
                Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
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
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        when (conexion) {
                            Conexion.EN_LINEA -> "Conectado a $servidor"
                            Conexion.CONECTANDO -> "Conectando…"
                            Conexion.SIN_CONEXION -> "No se pudo conectar. Revisa la dirección y que el servidor esté encendido."
                        },
                        style = tipo.bodyMedium,
                        color = if (conexion == Conexion.SIN_CONEXION) c.error else c.textoSecundario
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { direccion = Preferencias.SERVIDOR_POR_DEFECTO },
                            shape = RoundedCornerShape(10.dp)
                        ) { Text("Restablecer", color = c.texto) }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                foco.clearFocus()
                                vm.cambiarServidor(direccion)
                            },
                            enabled = direccion.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = c.acento, contentColor = c.sobreAcento),
                            modifier = Modifier.weight(1f)
                        ) { Text("Guardar y conectar") }
                    }
                }
            }

            // ---------- Acerca de ----------
            GrupoAjustes("Acerca de") {
                FilaAjuste(Icons.Outlined.Info, "ToDoList", "Versión 3.0")
                HorizontalDivider(color = c.borde)
                FilaAjuste(Icons.Outlined.Code, "Proyecto", "Programación 3 · UTEC")
            }
        }
    }
}
