package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolist.data.ModoTema
import com.example.todolist.data.Preferencias
import com.example.todolist.ui.PantallaAjustes
import com.example.todolist.ui.PantallaTareas
import com.example.todolist.ui.theme.Tema
import com.example.todolist.ui.theme.ToDoListTheme
import kotlinx.coroutines.launch

/** Secciones del menú lateral. */
enum class Seccion(val titulo: String, val icono: ImageVector) {
    TAREAS("Tareas", Icons.Outlined.Checklist),
    AJUSTES("Ajustes", Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val contexto = LocalContext.current
            val preferencias = remember { Preferencias(contexto) }
            var modoTema by remember { mutableStateOf(preferencias.tema) }
            val oscuro = when (modoTema) {
                ModoTema.SISTEMA -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }

            // Iconos de la barra de estado claros u oscuros según el tema.
            LaunchedEffect(oscuro) {
                val transparente = android.graphics.Color.TRANSPARENT
                val estilo = if (oscuro) SystemBarStyle.dark(transparente)
                else SystemBarStyle.light(transparente, transparente)
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }

            ToDoListTheme(oscuro = oscuro) {
                AppPrincipal(
                    modoTema = modoTema,
                    onModoTema = {
                        modoTema = it
                        preferencias.tema = it
                    }
                )
            }
        }
    }
}

@Composable
fun AppPrincipal(
    modoTema: ModoTema,
    onModoTema: (ModoTema) -> Unit,
    vm: TareaViewModel = viewModel()
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var seccion by rememberSaveable { mutableStateOf(Seccion.TAREAS) }
    val abrirMenu: () -> Unit = { scope.launch { drawer.open() } }

    // "Atrás" desde Ajustes regresa a Tareas.
    BackHandler(enabled = seccion != Seccion.TAREAS && drawer.isClosed) {
        seccion = Seccion.TAREAS
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            MenuLateral(seccion) { nueva ->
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
            Seccion.AJUSTES -> PantallaAjustes(
                vm = vm,
                modoTema = modoTema,
                onModoTema = onModoTema,
                onMenu = abrirMenu
            )
        }
    }
}

@Composable
fun MenuLateral(actual: Seccion, onSeccion: (Seccion) -> Unit) {
    val c = Tema.colores
    ModalDrawerSheet(
        drawerContainerColor = c.superficie,
        drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.acento),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.TaskAlt, contentDescription = null, tint = c.sobreAcento)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ToDoList", style = MaterialTheme.typography.titleMedium, color = c.texto)
                Text("Gestor de tareas", style = MaterialTheme.typography.bodyMedium, color = c.textoSecundario)
            }
        }
        HorizontalDivider(color = c.borde)
        Spacer(Modifier.height(12.dp))
        Seccion.entries.forEach { s ->
            NavigationDrawerItem(
                label = { Text(s.titulo, style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(s.icono, contentDescription = null) },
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
        Text(
            "Versión 2.0",
            style = MaterialTheme.typography.labelMedium,
            color = c.textoSecundario,
            modifier = Modifier.padding(24.dp)
        )
    }
}
