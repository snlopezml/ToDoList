# ToDoList · App Android

Aplicación móvil del **Gestor de Tareas / To Do List**, proyecto de Programación 3 (UTEC).
Consume la API REST del backend: https://github.com/snlopezml/ToDoListBackend

## Funciones

- **Cuentas con usuario y contraseña**: cada quien ve solo sus tareas
- **Compartir**: pides acceso a las tareas de otra persona; si acepta, las ves en solo lectura. Puedes quitar el acceso cuando quieras
- Las tareas compartidas se distinguen: tarjeta con tinte azul, candado, "De …" y cabecera con el dueño
- **Notificaciones**: recordatorio diario de tareas pendientes (hora configurable) y avisos de solicitudes nuevas o aceptadas
- **Perfil** (tocando tu nombre en el menú): foto, nombre, resumen de tareas, cambiar contraseña y ocultar el indicador "En línea"
- Crear, **editar**, completar y eliminar tareas
- Categorías con icono: Personal, Estudio, Trabajo, Compras y Finanzas
- Categoría automática según el texto (por ejemplo, "parcial" → Estudio)
- Filtro por categoría y progreso de tareas completadas
- Tema claro, oscuro o según el sistema
- Dirección del servidor configurable desde **Ajustes**, sin recompilar
- Indicador de conexión con el servidor

## Tecnologías

| Componente | Detalle |
|---|---|
| Lenguaje | Kotlin |
| Interfaz | Jetpack Compose + Material 3 |
| Arquitectura | MVVM (`TareaViewModel`) |
| Red | Retrofit + Gson + OkHttp |
| Segundo plano | WorkManager (recordatorios y avisos) |
| Android mínimo | 7.0 (API 24) |

## Estructura

```
app/src/main/java/com/example/todolist/
├── MainActivity.kt          Tema, menú lateral y navegación
├── TareaViewModel.kt        Lógica y llamadas a la API
├── data/
│   ├── Tarea.kt             Modelo de la tarea
│   ├── Usuarios.kt          Usuario, sesión y solicitudes
│   ├── ApiService.kt        Endpoints /api/tareas
│   ├── ApiClient.kt         Cliente Retrofit con dirección configurable
│   └── Preferencias.kt      Servidor, tema y sesión guardados en el teléfono
├── notificaciones/
│   ├── Notificaciones.kt    Canales y envío de notificaciones
│   ├── Programador.kt       Programa los avisos con WorkManager
│   ├── RecordatorioWorker.kt  Recordatorio diario de pendientes
│   └── SolicitudesWorker.kt   Avisa solicitudes nuevas o aceptadas
└── ui/
    ├── PantallaAcceso.kt    Iniciar sesión y crear cuenta
    ├── PantallaTareas.kt    Lista, filtro, crear y editar tareas
    ├── PantallaCompartidas.kt  Solicitudes y tareas compartidas
    ├── PantallaPerfil.kt    Foto, nombre, contraseña y preferencias
    ├── PantallaAjustes.kt   Tema y servidor
    ├── Componentes.kt       Barra superior y filas de ajustes
    ├── Categorias.kt        Categorías, iconos y asignación automática
    └── theme/Theme.kt       Colores claro/oscuro y tipografía
```

## Cómo correrla

1. Inicia el backend (`ToDoListBackendApplication`).
2. Abre esta carpeta en IntelliJ IDEA o Android Studio y espera a que Gradle sincronice.
3. Conecta el teléfono (USB o depuración inalámbrica) y ejecuta la app.
4. En la pantalla de inicio toca **Cambiar servidor**, escribe la dirección del backend y pulsa **Guardar**. (Después también se cambia en **menú → Ajustes → Servidor**.)
5. Crea tu cuenta con **Crear cuenta**.
   - **☁ Nube** (por defecto): `https://todolist-api-rdom.onrender.com`, funciona desde cualquier lugar. La primera conexión después de un rato puede tardar ~50 s porque el plan gratis se "duerme".
   - **💻 Mi PC**: `http://IP-DE-TU-PC:8080` (la IP se ve con `ipconfig`). El teléfono y la PC deben estar en la misma red Wi-Fi.
   - Ambos tienen bases de datos separadas: las cuentas de una no existen en la otra.

Si aparece un error con `local.properties`, bórralo y vuelve a abrir el proyecto; el IDE lo crea con la ruta de tu SDK.

## Cómo aportar

1. Haz **Fork** del repositorio (o clónalo si eres colaborador).
2. Crea una rama: `git checkout -b tu-nombre/descripcion-del-cambio`
3. Haz commit de tus cambios con un mensaje claro.
4. Sube la rama y abre un **Pull Request** hacia `main`.
5. Otro integrante revisa el PR antes de integrarlo.
