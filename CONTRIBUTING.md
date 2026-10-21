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
refactor: extrae AnimalCard a un composable reutilizable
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
- **Textos de la interfaz en español**, siempre en `strings.xml`.
- **Commits, PRs, Issues y documentación en español.**

### Formato

- Seguir las [convenciones oficiales de Kotlin](https://kotlinlang.org/docs/coding-conventions.html). Formatear antes de hacer commit con `Ctrl + Alt + L` (Windows/Linux) o `Cmd + Option + L` (Mac).
- Clases y composables en `PascalCase` (`LoginScreen`, `ProductCard`); variables y funciones en `camelCase`.
- **Ningún texto escrito directamente en el código**: todos los textos van en `strings.xml`.
- Colores y tipografía siempre desde el tema de Material 3 (`MaterialTheme.colorScheme...`), nunca valores escritos a mano. Así funcionan los temas claro y oscuro.

### Arquitectura (MVVM)

- Respetar el flujo `UI → ViewModel → Repository → Fuente de datos`. Un composable **nunca** accede directamente a Firestore, Room ni DataStore.
- **Un ViewModel por pantalla**, anotado con `@HiltViewModel`.
- Cada ViewModel expone un **`UiState`** mediante `StateFlow`, y la pantalla lo observa con `collectAsStateWithLifecycle()`.
- **Un repositorio por área** (autenticación, adopciones, solicitudes, visitas, tienda), que combina Firestore y Room.
- Las dependencias se inyectan con **Hilt** (`@Inject`, módulos en el paquete `di`); nunca se crean a mano dentro de las clases.
- Cada pantalla tiene su carpeta en `ui/screens/` con su `Screen`, su `ViewModel` y su `UiState`.

### Navegación

- Las rutas son **tipadas** con `@Serializable` y se definen en `ui/navigation`.
- Los parámetros entre pantallas son solo identificadores (`animalId`, `productId`, `shelterId`, `requestId`, `visitId`); los datos completos los carga el ViewModel desde el repositorio.
- Al cerrar sesión se limpia la pila de navegación.

### Datos

- **Todas las entidades de Room del usuario llevan `userId`**, para que dos cuentas en el mismo móvil no compartan datos.
- Preferencias simples (tema, notificaciones) en **DataStore**, no en Room.
- Las fotos de cámara o galería se **copian al almacenamiento interno** antes de guardar su ruta.
- Las imágenes remotas se cargan con **Coil**.

### Permisos

- Los permisos (ubicación, cámara, notificaciones) se piden **en el momento de uso**, no al abrir la app.
- La app **debe seguir funcionando si el usuario deniega un permiso** (por ejemplo, el mapa se muestra sin la distancia).

### Compose

- Aplicar *state hoisting*: los composables reutilizables reciben el estado y los eventos como parámetros.
- Nada de lógica de negocio dentro de los composables.
- Añadir `@Preview` en las pantallas y componentes principales, en tema claro y oscuro.
- Probar las pantallas en móvil, en horizontal y en tablet (barra inferior en móvil, `NavigationRail` en pantallas anchas).

## 7. Organización de tareas

- Cada tarea se crea como **Issue** en GitHub, con etiquetas (`feature`, `bug`, `docs`...).
- Cada una de las **7 fases del plan de desarrollo** es un **Milestone**, y sus Issues se asignan a él. Al terminar cada fase, la app debe seguir funcionando.
- El tablero de **GitHub Projects** muestra qué está pendiente, en curso, en revisión y terminado.
- Si encuentras un error que no es de tu tarea, abre un Issue en lugar de arreglarlo en tu rama.
- **Si falta tiempo**, se recorta primero el QR de la visita y después los filtros avanzados de la tienda. Las adopciones y el mapa no se recortan.

## 8. Comentarios en las revisiones

Al revisar un PR usamos el formato [Conventional Comments](https://conventionalcomments.org/):

**Etiquetas:**

| Etiqueta | Para qué sirve | Ejemplo |
|---|---|---|
| `praise` | Destacar algo bien hecho | `praise: muy clara la separación del UiState.` |
| `issue` | Un problema que hay que corregir | `issue (blocking): la app se cierra si se deniega la ubicación.` |
| `suggestion` | Proponer una mejora | `suggestion (non-blocking): podríamos extraer esta tarjeta a un componente.` |
| `question` | Preguntar algo que no se entiende | `question: ¿por qué se guarda aquí y no en el repositorio?` |
| `nitpick` | Detalle menor de estilo o formato | `nitpick (non-blocking): sobra una línea en blanco.` |
| `todo` | Algo pequeño pero necesario | `todo: falta mover este texto a strings.xml.` |

**Decoraciones:**

- `(blocking)`: hay que resolverlo antes de unir el PR.
- `(non-blocking)`: es opcional; el autor decide si lo aplica ahora o lo deja para otra Issue.

**Resolver conversaciones:** el repositorio exige que todas las conversaciones estén resueltas antes de unir, también las *non-blocking*. Si decides no aplicar una sugerencia, respóndela explicando por qué (por ejemplo, "Lo dejo para la Issue #15") y pulsa **Resolve conversation**.
