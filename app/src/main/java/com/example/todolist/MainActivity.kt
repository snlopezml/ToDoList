package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.data.ModoTema
import com.example.todolist.data.Preferencias
import com.example.todolist.data.Usuario
import com.example.todolist.notificaciones.Notificaciones
import com.example.todolist.ui.Avatar
import com.example.todolist.ui.PantallaAcceso
import com.example.todolist.ui.PantallaAjustes
import com.example.todolist.ui.PantallaCompartidas
import com.example.todolist.ui.PantallaPerfil
import com.example.todolist.ui.PantallaTareas
import com.example.todolist.ui.theme.Tema
import com.example.todolist.ui.theme.ToDoListTheme
import kotlinx.coroutines.launch

/** Secciones del menú lateral. */
enum class Seccion(val titulo: String, val icono: ImageVector, val enMenu: Boolean = true) {
    TAREAS("Tareas", Icons.Outlined.Checklist),
    COMPARTIDAS("Compartidas", Icons.Outlined.Group),
    AJUSTES("Ajustes", Icons.Outlined.Settings),
    // El perfil se abre tocando tu nombre al final del menú.
    PERFIL("Perfil", Icons.Outlined.Person, enMenu = false)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Notificaciones.crearCanales(this)
        setContent {
            val vm: TareaViewModel = viewModel()
            val usuario by vm.usuario.collectAsState()
            val modoTema by vm.tema.collectAsState()
            val sinSesion = usuario == null

            // Cada cuenta tiene su tema. El inicio de sesión usa siempre sus colores propios
            // (fondo azul marino y tarjeta clara), sin importar quién usó la app antes.
            val oscuro = when {
                sinSesion -> false
                modoTema == ModoTema.SISTEMA -> isSystemInDarkTheme()
                else -> modoTema == ModoTema.OSCURO
            }

            // Iconos de la barra de estado: blancos sobre el azul del inicio o según el tema.
            LaunchedEffect(oscuro, sinSesion) {
                val transparente = android.graphics.Color.TRANSPARENT
                val iconosClaros = sinSesion || oscuro
                val estado = if (iconosClaros) SystemBarStyle.dark(transparente)
                else SystemBarStyle.light(transparente, transparente)
                val navegacion = if (oscuro || sinSesion) SystemBarStyle.dark(transparente)
                else SystemBarStyle.light(transparente, transparente)
                enableEdgeToEdge(statusBarStyle = estado, navigationBarStyle = navegacion)
            }

            ToDoListTheme(oscuro = oscuro) {
                val actual = usuario
                if (actual == null) {
                    // Sin sesión: pantalla para iniciar sesión o crear cuenta.
                    PantallaAcceso(vm)
                } else {
                    AppPrincipal(
                        usuario = actual,
                        modoTema = modoTema,
                        onModoTema = { vm.cambiarTema(it) },
                        vm = vm
                    )
                }
            }
        }
    }
}

@Composable
fun AppPrincipal(
    usuario: Usuario,
    modoTema: ModoTema,
    onModoTema: (ModoTema) -> Unit,
    vm: TareaViewModel
) {
    val solicitudes by vm.solicitudes.collectAsState()
    val pendientes = solicitudes.recibidas.count { it.pendiente }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var seccion by rememberSaveable { mutableStateOf(Seccion.TAREAS) }
    val abrirMenu: () -> Unit = { scope.launch { drawer.open() } }

    // "Atrás" desde Compartidas o Ajustes regresa a Tareas.
    BackHandler(enabled = seccion != Seccion.TAREAS && drawer.isClosed) {
        seccion = Seccion.TAREAS
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            MenuLateral(
                actual = seccion,
                usuario = usuario,
                pendientes = pendientes,
                onCerrarSesion = { vm.cerrarSesion() }
            ) { nueva ->
                seccion = nueva
                scope.launch { drawer.close() }
            }
        }
    ) {
        when (seccion) {
            Seccion.TAREAS -> PantallaTareas(
                vm = vm,
                onMenu = abrirMenu,
                onAjustes = { seccion = Seccion.AJUSTES }
            )
            Seccion.COMPARTIDAS -> PantallaCompartidas(vm = vm, onMenu = abrirMenu)
            Seccion.PERFIL -> PantallaPerfil(vm = vm, onMenu = abrirMenu)
            Seccion.AJUSTES -> PantallaAjustes(
                vm = vm,
                onPerfil = { seccion = Seccion.PERFIL },
                modoTema = modoTema,
                onModoTema = onModoTema,
                onMenu = abrirMenu
            )
        }
    }
}

@Composable
fun MenuLateral(
    actual: Seccion,
    usuario: Usuario,
    pendientes: Int,
    onCerrarSesion: () -> Unit,
    onSeccion: (Seccion) -> Unit
) {
    val c = Tema.colores
    ModalDrawerSheet(
        drawerContainerColor = c.superficie,
        drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ToDoList", style = MaterialTheme.typography.titleMedium, color = c.texto)
                Text("Gestor de tareas", style = MaterialTheme.typography.bodyMedium, color = c.textoSecundario)
            }
        }
        HorizontalDivider(color = c.borde)
        Spacer(Modifier.height(12.dp))
        Seccion.entries.filter { it.enMenu }.forEach { s ->
            NavigationDrawerItem(
                label = { Text(s.titulo, style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(s.icono, contentDescription = null) },
                badge = {
                    if (s == Seccion.COMPARTIDAS && pendientes > 0) {
                        Text("$pendientes", style = MaterialTheme.typography.labelMedium, color = c.acento)
                    }
                },
                selected = s == actual,
                onClick = { onSeccion(s) },
                shape = RoundedCornerShape(10.dp),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = c.acentoSuave,
                    selectedIconColor = c.acento,
                    selectedTextColor = c.acento,
                    unselectedContainerColor = c.superficie,
                    unselectedIconColor = c.textoSecundario,
                    unselectedTextColor = c.texto
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = c.borde)
        // ---------- Cuenta ----------
        // Tocar tu nombre abre el perfil.
        Row(
            Modifier
                .fillMaxWidth()
                .background(if (actual == Seccion.PERFIL) c.acentoSuave else c.superficie)
                .clickable { onSeccion(Seccion.PERFIL) }
                .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(usuario.nombre, foto = usuario.foto)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    usuario.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Ver perfil · @${usuario.usuario}", style = MaterialTheme.typography.bodyMedium, color = c.textoSecundario)
            }
            IconButton(onClick = onCerrarSesion) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Cerrar sesión", tint = c.textoSecundario)
            }
        }
        Text(
            "Versión 3.3",
            style = MaterialTheme.typography.labelMedium,
            color = c.textoSecundario,
            modifier = Modifier.padding(start = 24.dp, bottom = 20.dp)
        )
    }
}
