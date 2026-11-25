# Normas del equipo

Este documento recoge cómo trabajamos en el repositorio. Seguirlo evita conflictos, mantiene `main` siempre funcionando y deja un historial claro para la evaluación.

**Equipo:** [@jmalcoleas](https://github.com/jmalcoleas) · [@mtijeras](https://github.com/mtijeras) · [@Andrew7480](https://github.com/Andrew7480) · [@Elenaccgg](https://github.com/Elenaccgg)

**Revisión de código:** María Elena Campuzano García ([@Elenaccgg](https://github.com/Elenaccgg)) y Andrés Felipe Cardozo Martínez ([@Andrew7480](https://github.com/Andrew7480))

---

## 1. Reglas de oro

1. **Nadie hace push directo a `main`.** Todo cambio entra mediante Pull Request.
2. **Revisan y unen los PRs Elena** ([@Elenaccgg](https://github.com/Elenaccgg)) **y Andrés** ([@Andrew7480](https://github.com/Andrew7480)). Los PRs de Elena los revisa Andrés, los de Andrés los revisa Elena y los del resto del equipo, cualquiera de los dos.
3. **Quien aprueba, une.** Nadie une su propio PR. Para no revisar dos veces el mismo PR, quien empieza la revisión se asigna en **Assignees**.
4. **`main` siempre compila y funciona.** Si algo se rompe, arreglarlo es la prioridad.
5. **Nunca se suben claves, contraseñas ni archivos de firma** (`local.properties`, `MAPS_API_KEY`, `*.jks`...).
6. **Una rama = una tarea.** Nada de ramas personales que duran semanas.

## 2. Nombres de ramas

Formato: `tipo/descripcion-corta` (en minúsculas y con guiones).

| Tipo | Cuándo usarlo | Ejemplo |
|---|---|---|
| `feature/` | Nueva funcionalidad o pantalla | `feature/catalogo-adopciones` |
| `fix/` | Corregir un error | `fix/crash-denegar-ubicacion` |
| `refactor/` | Mejorar código sin cambiar su comportamiento | `refactor/repositorio-tienda` |
| `docs/` | Documentación, README, memoria | `docs/capturas-readme` |
| `chore/` | Configuración, dependencias, Gradle | `chore/configurar-hilt` |

> No hace falta poner el nombre en la rama: GitHub ya registra quién hace cada commit y cada PR, y eso nos servirá para el apartado de división del trabajo de la memoria.

## 3. Mensajes de commit

Seguimos [Conventional Commits](https://www.conventionalcommits.org/es/), escritos en español, cortos y diciendo qué cambia:

```
tipo: descripción breve de lo que hace el commit
```

Ejemplos:

```
feat: filtros en el catálogo de adopción
feat: guarda el borrador de la solicitud en Room
fix: crash al denegar ubicación
refactor: extrae TarjetaAnimal a un composable reutilizable
docs: añade capturas al README
chore: añade dependencia de Google Maps Compose
```

Buenas prácticas:

- **Mejor muchos commits pequeños que pocos enormes**: cada commit debería hacer una sola cosa.
- Nada de mensajes como `cambios`, `arreglos`, `asdf` o `ahora sí funciona`.
- El historial de commits se evalúa: tiene que reflejar cómo evoluciona el proyecto.

## 4. Flujo de trabajo paso a paso

1. **Coge una tarea** (Issue) y asígnatela para que nadie más la haga a la vez.
2. **Actualiza `main` y crea tu rama:**
```bash
   git checkout main
   git pull
   git checkout -b feature/nombre-tarea
```
3. **Programa y haz commits** a medida que avanzas.
4. **Antes de abrir el PR**, trae los últimos cambios de `main` para resolver conflictos en tu rama:
```bash
   git fetch origin
   git merge origin/main
```
5. **Sube tu rama y abre el Pull Request** hacia `main`, rellenando la plantilla.
6. **Revisión:** la revisora comenta o aprueba. Si pide cambios, se hacen en la misma rama y se suben otra vez.
7. **Merge:** una vez aprobado, quien lo ha revisado lo une con **Squash and merge** y la rama se borra automáticamente.

## 5. Normas para los Pull Requests

- **Pequeños y centrados en una sola tarea.** Un PR de 2.000 líneas no se puede revisar bien.
- **Enlaza el Issue** con `Closes #número` para que se cierre automáticamente.
- **Rellena la plantilla completa**, incluidas las capturas si cambias algo visual.
- **Responde a todos los comentarios** antes de pedir una nueva revisión.
- **Si tu cambio afecta al README** (nueva funcionalidad, librería, configuración...), actualízalo en el mismo PR.
- **Quien aprueba, une.** Nunca pulses el botón de merge en tu propio PR.

## 6. Convenciones de código

### Idioma

- **Código en español:** clases, funciones, variables, paquetes y nombres de Firestore y Room.
- **Sin tildes ni ñ en los nombres de código** (`adopcion`, no `adopción`), porque pueden dar problemas entre Windows y Mac. Los textos que ve el usuario sí las llevan.
- **No se traducen los nombres de Android ni de las librerías** que extendemos o usamos: `ViewModel`, `Activity`, `Application`, `Scaffold`...
- **Textos de la interfaz en español**, siempre en `strings.xml`.
- **Commits, PRs, Issues y documentación en español.**

### Formato de los nombres

| Elemento | Formato | Ejemplo |
|---|---|---|
| Pantalla | `Pantalla` + nombre | `PantallaDetalleAnimal` |
| Componente reutilizable | descripción del componente | `TarjetaAnimal`, `FiltroEspecie` |
| Ruta | `Ruta` + nombre | `RutaDetalleAnimal(idAnimal)` |
| ViewModel | nombre + `ViewModel` | `DetalleAnimalViewModel` |
| Estado de una pantalla (UiState) | `Estado` + nombre | `EstadoDetalleAnimal` |
| Repositorio (interfaz) | `Repositorio` + área | `RepositorioAnimales` |
| Repositorio (implementación) | `Repositorio` + área + origen | `RepositorioAnimalesFirestore`, `RepositorioAnimalesFalso` |
| Módulo de Hilt | `Modulo` + contenido | `ModuloRepositorios` |
| Entidad de Room | `Entidad` + nombre | `EntidadProductoFavorito` |
| DAO de Room | `Dao` + nombre | `DaoFavoritos` |
| Colecciones y campos de Firestore | minúsculas / `camelCase` | colección `animales`, campo `idProtectora` |
| Funciones de evento | `al` + acción | `alPulsarAnimal`, `alCerrarSesion` |
| Identificadores | `id` + entidad | `idAnimal`, `idProtectora`, `idUsuario` |
| Recursos (iconos, textos) | minúsculas con guiones bajos | `ic_adopciones`, `destino_inicio` |

### Formato del código

- Seguir las [convenciones oficiales de Kotlin](https://kotlinlang.org/docs/coding-conventions.html). Formatear antes de hacer commit con `Ctrl + Alt + L` (Windows/Linux) o `Cmd + Option + L` (Mac).
- Clases y composables en `PascalCase` (`PantallaLogin`, `TarjetaProducto`); variables y funciones en `camelCase`.
- **Ningún texto escrito directamente en el código**: todos los textos van en `strings.xml`. La única excepción son las pantallas provisionales (`PantallaProvisional`), que se borrarán cuando estén hechas todas las pantallas reales.
- Colores y tipografía siempre desde el tema de Material 3 (`MaterialTheme.colorScheme...`), nunca valores escritos a mano. Así funcionan los temas claro y oscuro.

### Estructura de paquetes

```
com.ucam.petworldapplication
├── PetWorldApp.kt       → Application con @HiltAndroidApp
├── MainActivity.kt
├── datos
│   ├── modelo           → clases de datos (Animal, Protectora, Producto...)
│   ├── local            → Room: entidades, DAOs y base de datos
│   ├── remoto           → acceso a Firestore
│   └── repositorio      → interfaces e implementaciones de los repositorios
├── di                   → módulos de Hilt
└── ui
    ├── tema             → colores, tipografía y tema
    ├── componentes      → componentes reutilizables entre áreas
    ├── navegacion       → rutas, NavHost y barra de navegación
    ├── acceso           → login y registro
    ├── inicio
    ├── adopciones       → catálogo y detalle de animal
    ├── protectoras      → mapa de protectoras
    ├── solicitudes      → solicitud de adopción
    ├── visitas          → reserva de visitas
    ├── tienda           → catálogo y detalle de producto
    └── perfil           → perfil y ajustes
```

- Cada área de `ui/` contiene sus pantallas, sus ViewModels y sus estados (por ejemplo, `ui/adopciones/` contiene `PantallaDetalleAnimal`, `DetalleAnimalViewModel` y `EstadoDetalleAnimal`).
- Los paquetes de `datos` y `di` se crean con su primer archivo, porque Git no guarda carpetas vacías.

### Arquitectura (MVVM)

- Respetar el flujo `UI → ViewModel → Repository → Fuente de datos`. Un composable **nunca** accede directamente a Firestore, Room ni DataStore.
- **Un ViewModel por pantalla**, anotado con `@HiltViewModel`.
- Cada ViewModel expone su estado (`EstadoX`) mediante `StateFlow`, y la pantalla lo observa con `collectAsStateWithLifecycle()`.
- **Un repositorio por área** (acceso, adopciones, solicitudes, visitas, tienda), que combina Firestore y Room.
- Cada repositorio se define como **interfaz** y se implementa aparte. Mientras Firestore no esté listo, se puede trabajar con una implementación falsa (`RepositorioAnimalesFalso`) que devuelve datos escritos en el código. Cuando esté la real, solo se cambia en el módulo de Hilt, sin tocar las pantallas ni los ViewModels.
- Las dependencias se inyectan con **Hilt** (`@Inject`, módulos en el paquete `di`); nunca se crean a mano dentro de las clases.

### Navegación

- Las rutas son **tipadas** con `@Serializable` y se definen en `ui/navegacion/Rutas.kt`. Las pantallas se conectan en `ui/navegacion/NavegacionApp.kt`, y los destinos de la barra inferior se configuran en `ui/navegacion/BarraNavegacion.kt`.
- Los parámetros entre pantallas son solo identificadores (`idAnimal`, `idProducto`, `idProtectora`, `idSolicitud`, `idVisita`); los datos completos los carga el ViewModel desde el repositorio.
- El ViewModel lee los parámetros de su ruta con `SavedStateHandle`:
```kotlin
  @HiltViewModel
  class DetalleAnimalViewModel @Inject constructor(
      savedStateHandle: SavedStateHandle,
      private val repositorio: RepositorioAnimales
  ) : ViewModel() {
      private val idAnimal = savedStateHandle.toRoute<RutaDetalleAnimal>().idAnimal
  }
```
- Las pantallas **no reciben el `navController`**: reciben funciones `al...` (`alPulsarAnimal`, `alCerrarSesion`) y es `NavegacionApp` quien decide adónde se navega.
- Para implementar tu pantalla, **sustituye la `PantallaProvisional` de su ruta**. No crees rutas nuevas sin avisar al grupo.
- Al cerrar sesión se limpia la pila de navegación.

#### Cómo añadir una pantalla nueva

1. Añadir la ruta en `Rutas.kt`: `data object` si no recibe datos y `data class` si recibe parámetros.
2. Crear la pantalla en el paquete de su área.
3. Registrarla en `NavegacionApp.kt` con `composable<RutaNueva> { ... }`.
4. Navegar a ella desde donde haga falta con `navController.navigate(RutaNueva)`.

#### Archivos compartidos

`Rutas.kt`, `NavegacionApp.kt`, `ArmazonNavegacion.kt`, `libs.versions.toml`, los `build.gradle.kts` y `strings.xml` los tocamos todos. **Avisa en el grupo antes de modificarlos** y súbelos en un PR pequeño cuanto antes, para evitar conflictos.

### Datos

- **Todas las entidades de Room del usuario llevan `idUsuario`**, para que dos cuentas en el mismo móvil no compartan datos.
- Preferencias simples (tema, notificaciones) en **DataStore**, no en Room.
- Las fotos de cámara o galería se **copian al almacenamiento interno** antes de guardar su ruta.
- Las imágenes remotas se cargan con **Coil**.

### Permisos

- Los permisos (ubicación, cámara, notificaciones) se piden **en el momento de uso**, no al abrir la app.
- La app **debe seguir funcionando si el usuario deniega un permiso** (por ejemplo, el mapa se muestra sin la distancia).

### Compose

- Aplicar *state hoisting*: los composables reutilizables reciben el estado y los eventos como parámetros.
- Nada de lógica de negocio dentro de los composables.
- Cada pantalla real usa su propio `Scaffold` con `TopAppBar`, que se encarga del margen superior (la barra de estado). El margen inferior ya lo gestiona la barra de navegación.
- Añadir `@Preview` en las pantallas y componentes principales, en tema claro y oscuro.
- Probar las pantallas en móvil, en horizontal y en tablet (barra inferior en móvil, `NavigationRail` en pantallas anchas).

## 7. Organización de tareas

- Cada tarea se crea como **Issue** en GitHub con la plantilla **Tarea**, y lleva una etiqueta de tipo (`feature`, `chore`, `test`, `docs`, `accessibility`, `bug`, `refactor`), una de prioridad (`prioridad: alta`, `media` o `baja`, que marca el orden de trabajo dentro del Milestone) y, si se puede eliminar por falta de tiempo, `recortable`.
- Cada una de las **7 fases del plan de desarrollo** es un **Milestone**, y sus Issues se asignan a él. Al terminar cada fase, la app debe seguir funcionando.
- El tablero de **GitHub Projects** muestra qué está pendiente, en curso, en revisión y terminado.
- Si encuentras un error que no es de tu tarea, abre un Issue en lugar de arreglarlo en tu rama.
- **Si falta tiempo**, se recorta primero el QR de la visita y después los filtros avanzados de la tienda. Las adopciones y el mapa no se recortan.

## 8. Comentarios en las revisiones

Al revisar un PR usamos el formato [Conventional Comments](https://conventionalcomments.org/):

**Etiquetas:**

| Etiqueta | Para qué sirve | Ejemplo |
|---|---|---|
| `praise` | Destacar algo bien hecho | `praise: muy clara la separación del estado.` |
| `issue` | Un problema que hay que corregir | `issue (blocking): la app se cierra si se deniega la ubicación.` |
| `suggestion` | Proponer una mejora | `suggestion (non-blocking): podríamos extraer esta tarjeta a un componente.` |
| `question` | Preguntar algo que no se entiende | `question: ¿por qué se guarda aquí y no en el repositorio?` |
| `nitpick` | Detalle menor de estilo o formato | `nitpick (non-blocking): sobra una línea en blanco.` |
| `todo` | Algo pequeño pero necesario | `todo: falta mover este texto a strings.xml.` |

**Decoraciones:**

- `(blocking)`: hay que resolverlo antes de unir el PR.
- `(non-blocking)`: es opcional; el autor decide si lo aplica ahora o lo deja para otra Issue.

**Resolver conversaciones:** el repositorio exige que todas las conversaciones estén resueltas antes de unir, también las *non-blocking*. Si decides no aplicar una sugerencia, respóndela explicando por qué (por ejemplo, "Lo dejo para la Issue #15") y pulsa **Resolve conversation**.