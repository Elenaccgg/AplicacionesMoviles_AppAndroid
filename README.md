# PetWorld

> App Android para **adoptar animales de protectoras** y **descubrir productos para mascotas**.

Práctica final de la asignatura **Aplicaciones para dispositivos móviles** · Grado en Ingeniería Informática · UCAM

---

## 👥 Equipo

| Integrante | GitHub | Responsabilidades principales                                                                                                                          |
|---|---|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| Jose María Alcolea Soriano | [@jmalcoleas](https://github.com/jmalcoleas) | Cuenta (registro, inicio de sesión, perfil y ajustes) · Firebase y datos · Room · Foto de perfil · Tienda · Revisión de seguridad · Filtros de adopción|
| Andrés Felipe Cardozo Martínez | [@Andrew7480](https://github.com/Andrew7480) | Revisión de código · Mapa · Ficha del animal · Inicio · QR de visitas · Notificaciones · CI |                                                           
| María Elena Campuzano García | [@Elenaccgg](https://github.com/Elenaccgg) | Revisión de código · Base del proyecto (fase 1) · Diseño · Reserva de visitas · Solicitudes de adopción · Mis visitas · Tablet                         |

Manuel Tijeras ([@mtijeras](https://github.com/mtijeras)) formaba parte del equipo e hizo los modelos de datos, datos de ejemplo y la primera versión del catálogo de una protectora. Después dejó el grupo y sus tareas se repartieron entre los tres.

## 🐾 Sobre la app

La aplicación se centra en dos áreas:

1. **Adopción responsable:** catálogo de animales de protectoras, ubicación de las protectoras en un mapa, solicitud de adopción con cuestionario de idoneidad y reserva de visitas para conocer al animal.
2. **Tienda:** catálogo informativo de productos para mascotas, con favoritos y aviso cuando un producto agotado vuelve a tener stock.

Las adopciones las gestionan siempre las protectoras. Los usuarios no publican animales: solo consultan, solicitan adopciones y reservan visitas, como ocurre en la realidad.

## 📱 Capturas

**En móvil (tema oscuro):**

| Login | Inicio (parte de arriba)| Inicio (parte de abajo)| Mapa | Ficha del animal (parte de arriba)| Ficha del animal (parte de abajo)|
|---|---|---|---|---|---|
|![LoginMovil.jpeg](docs/capturas/LoginMovil.jpeg)|![InicioMovil.jpeg](docs/capturas/InicioMovil.jpeg)| ![InicioMovilpt2.jpeg](docs/capturas/InicioMovilpt2.jpeg) |![MapaProtectoras.jpeg](docs/capturas/MapaProtectoras.jpeg)|![FichaAnimalMovil.jpeg](docs/capturas/FichaAnimalMovil.jpeg)|![FichaAnimalpt2Movil.jpeg](docs/capturas/FichaAnimalpt2Movil.jpeg)|

|Solicitud de adopción | Tienda | Tienda con filtros| Reservar Visita | Perfil |
|---|---|---|---|---|
|![SolicitudAdopcionMovil.jpeg](docs/capturas/SolicitudAdopcionMovil.jpeg)|![TiendaMovil.jpeg](docs/capturas/TiendaMovil.jpeg)|![TiendaConFiltrosMovil.jpeg](docs/capturas/TiendaConFiltrosMovil.jpeg)|![ReservarVisitaMovil.jpeg](docs/capturas/ReservarVisitaMovil.jpeg)|

**Tablet en horizontal (tema claro):**

| Login | Inicio | Mapa | Ficha del animal|
|---|---|---|---|
|![LoginTablet.jpg](docs/capturas/LoginTablet.jpg)|![InicioTablet.jpg](docs/capturas/InicioTablet.jpg)|![MapaProtectorasTablet.jpg](docs/capturas/MapaProtectorasTablet.jpg)|![AnimalesProtectoraTablet.jpg](docs/capturas/AnimalesProtectoraTablet.jpg)|

| Solicitud de adopción (parte de arriba)|Solicitud de adopción (parte de abajo)| Tienda | Reservar Visita|  Perfil |
|---|---|---|---|---|
|![SolicitudAdopcionTablet.jpg](docs/capturas/SolicitudAdopcionTablet.jpg)|![SolicitudAdopcionpt2Tablet.jpg](docs/capturas/SolicitudAdopcionpt2Tablet.jpg)|![TiendaTablet.jpg](docs/capturas/TiendaTablet.jpg)|![ReservarVisitaTablet.jpg](docs/capturas/ReservarVisitaTablet.jpg)|![PerfilTablet.jpg](docs/capturas/PerfilTablet.jpg)|

## ✨ Funcionalidades
### Cuenta y perfil
- Registro e inicio de sesión con correo y contraseña.
- «¿No recuerdas tu contraseña?»: envía un correo de Firebase para restablecerla, sin revelar si la cuenta existe.
- Perfil con foto opcional (cámara o galería), contadores de solicitudes, próximas visitas y favoritos, y acceso a cada lista.
- Ajustes: activar o desactivar cada tipo de aviso (stock, solicitudes y recordatorios de visita), modo oscuro (por defecto sigue al del dispositivo) y cerrar sesión.

### Inicio
- Saludo con el nombre del usuario y accesos rápidos a Adopciones, Tienda, Mis solicitudes y Mis favoritos.
- Tarjeta «Tu próxima visita», si hay alguna programada.
- «Animales que te necesitan» y productos destacados (con stock), en filas que se deslizan en horizontal.

### Adopciones y protectoras
- Listado de animales disponibles con foto, nombre, especie, edad aproximada y protectora.
- Filtros por especie, tamaño y edad.
- Detalle del animal: fotos, descripción, carácter, estado de salud y datos de la protectora.
- Mapa con las protectoras, sus datos de contacto y los animales de cada una.
- Distancia a cada protectora (solo si el usuario concede el permiso de ubicación).
- Botones para abrir la ruta en Maps y para llamar a la protectora.

### Solicitud de adopción
- Cuestionario de idoneidad: tipo de vivienda, jardín o terraza, alquiler, experiencia previa, otros animales en casa, horario disponible y motivo de la adopción.
- Fotos del hogar desde la cámara o la galería.
- Crear, editar (mientras esté pendiente) y cancelar la solicitud.
- Seguimiento del estado: pendiente, aceptada o rechazada.
- Guardado automático del borrador si se sale del formulario a mitad.

### Visitas a la protectora
- Reservar una visita eligiendo fecha y hora.
- Modificar o anular la visita.
- Recordatorio el día antes de la visita.
- Código QR de la reserva para mostrar al llegar a la protectora.

### Tienda
- Catálogo informativo con imagen, nombre, precio, categoría y disponibilidad.
- Filtros combinables por tipo de animal y categoría (alimentación, juguetes, higiene, accesorios y salud), con «Limpiar filtros».
- Detalle del producto con descripción y características.
- Productos favoritos.
- Botón "Avísame cuando haya stock" en los productos agotados.

### Diseño y accesibilidad
- Identidad visual propia: logotipo, icono adaptativo de la app (también monocromo) y tipografías Nunito y Fredoka.
- Tema claro y oscuro con los colores de PetWorld (aguamarina y canela).
- Diseño adaptativo: barra inferior en móvil, `NavigationRail` y vista lista-detalle en tablet.
- Estados vacíos ilustrados, botones con icono y corazón de favorito animado.
- Revisión con TalkBack y Accessibility Scanner: descripciones en iconos, zonas táctiles de 48 dp, errores anunciados (`liveRegion`) y títulos de sección como encabezados.

### Funcionalidades recortadas
Ninguna: se han hecho todas las del alcance, también las marcadas como recortables (filtros de la Tienda y mejora de la vista lista-detalle).

### Fuera de alcance
Login con redes sociales, publicación de animales por usuarios, gestión de solicitudes por la protectora dentro de la app, calendario real de disponibilidad de la protectora, carrito, pagos, pedidos e inventario, y gestión veterinaria de mascotas propias.

## 🚀 Funcionalidades avanzadas

| Funcionalidad | Uso en la app | Tecnología | Permiso |
|---|---|---|---|
| Mapa y ubicación | Protectoras en el mapa, distancia y "Cómo llegar" | MapLibre Compose (OpenFreeMap), Fused Location Provider | Ubicación aproximada |
| Notificaciones locales | Recordatorio de visita, cambio de estado de la solicitud, reposición de stock | WorkManager, NotificationManager | Notificaciones (Android 13+) |
| Cámara | Fotos del hogar en la solicitud y foto de perfil | Contrato `TakePicture` (app de cámara del sistema), Photo Picker | Cámara (solo para hacer fotos; la galería no lo necesita) |
| Código QR | QR de la reserva de visita | ZXing | Ninguno |

Los permisos se piden en el momento de uso, y la app sigue funcionando si el usuario los deniega.

## 🛠️ Tecnologías

- **Kotlin**
- **Jetpack Compose** + **Material 3** (tema propio claro y oscuro, tipografías Nunito y Fredoka con licencia OFL en [`licencias/`](licencias/))
- **Material 3 adaptive** (`NavigableListDetailPaneScaffold`) para la vista lista-detalle
- **Navigation Compose** con rutas tipadas (`@Serializable`)
- **ViewModel** + **StateFlow** (arquitectura MVVM)
- **Hilt** para inyección de dependencias, con **KSP** para generar su código
- **Firebase Authentication** y **Cloud Firestore**
- **Splash Screen API** para la pantalla de carga mientras se comprueba la sesión
- **Room** para datos locales y caché
- **DataStore Preferences** para las preferencias del usuario
- **WorkManager** para las notificaciones
- **MapLibre Compose (OpenFreeMap)** y **Fused Location Provider**
- Contrato **`TakePicture`** (cámara) y **Photo Picker** (galería)
- **Coil** para cargar imágenes
- **ZXing** para el código QR
- **WindowSizeClass** para el diseño adaptativo
- **Pruebas:** JUnit 4, `kotlinx-coroutines-test`, MockK, Robolectric y Compose UI Test

## 🏗️ Arquitectura

La app sigue la arquitectura **MVVM** con patrón **Repository**:

```
UI (Composables) → ViewModel → Repository → Fuente de datos (Firestore / Room / DataStore)
```

- Cada pantalla tiene su **ViewModel**, que expone su estado (`EstadoX`, el *UiState* de la pantalla) mediante `StateFlow`.
- Hay **un repositorio por área** (acceso, adopciones, solicitudes, visitas, tienda y preferencias), que combina Firestore, Room o DataStore según el caso.
- Las dependencias se proporcionan con **Hilt**.
- Las pantallas no conocen la navegación: reciben funciones (`alPulsarAnimal`, `alCerrarSesion`...) y la navegación se decide en un único sitio, `NavegacionApp`.

### Estructura de paquetes

```
com.ucam.petworldapplication
├── PetWorldApp.kt         # Application con @HiltAndroidApp
├── MainActivity.kt
├── datos
│   ├── modelo             # Modelos de la app (Animal, Protectora, Producto...)
│   ├── local
│   │   ├── dao            # DAOs de Room
│   │   ├── entidades      # Entidades de Room
│   │   └── basedatos      # Base de datos de Room
│   ├── remoto             # Acceso a Firestore y Firebase Auth, y lectura con caché
│   ├── preferencias       # DataStore (tema y avisos activados)
│   ├── repositorio        # Un repositorio por área
│   ├── notificaciones     # NotificadorPetWorld: canales y envío de notificaciones
│   ├── recomendaciones    # RecomendadorAnimales para el Inicio
│   └── ubicacion          # Ubicación del usuario y cálculo de distancias
├── di                     # Módulos de Hilt
├── tareas                 # Workers de WorkManager y sus programadores
└── ui
    ├── navegacion         # Rutas tipadas, NavHost y armazón de navegación adaptativo
    ├── componentes        # Composables reutilizables (tarjetas, filtros, estados, lista-detalle...)
    ├── tema               # Colores, tipografía y tema Material 3
    ├── acceso             # Login, Registro y recuperación de contraseña
    ├── inicio             # Inicio
    ├── adopciones         # Animales de una protectora y ficha del animal
    ├── protectoras        # Mapa de protectoras
    ├── solicitudes        # Cuestionario y Mis solicitudes
    ├── visitas            # Reserva de visitas, Mis visitas y QR
    ├── tienda             # Tienda, ficha del producto y Mis favoritos
    └── perfil             # Perfil y Ajustes
```

Cada área de `ui/` contiene sus pantallas, sus ViewModels y sus estados, y, si los necesita, una carpeta `componentes` con los composables que solo usa ella. Las convenciones de nombres están en [CONTRIBUTING.md](CONTRIBUTING.md).

## 🧭 Navegación

La app tiene **15 destinos** en Navigation Compose con rutas tipadas, organizados en dos grafos: `GrafoAcceso` (login y registro) y `GrafoPrincipal` (el resto). Si hay sesión iniciada, la app arranca directamente en Inicio. Al cerrar sesión se limpia la pila de navegación.

| Pantalla | Ruta | Propósito | Parámetros |
|---|---|---|---|
| Login | `RutaLogin` | Acceder a la cuenta | — |
| Registro | `RutaRegistro` | Crear una cuenta nueva | — |
| Inicio | `RutaInicio` | Saludo, accesos rápidos, próxima visita, animales que te necesitan y productos destacados | — |
| Animales de la protectora | `RutaAnimalesProtectora` | Animales en adopción de una protectora, con filtros | `idProtectora` |
| Detalle de animal | `RutaDetalleAnimal` | Ficha del animal y su protectora | `idAnimal` |
| Mapa de protectoras | `RutaMapaProtectoras` | Pestaña Adopciones: protectoras en el mapa, distancia y contacto | `idProtectora` (opcional) |
| Solicitud de adopción | `RutaSolicitudAdopcion` | Cuestionario y fotos del hogar; crear o editar | `idAnimal`, `idSolicitud` (opcional) |
| Reservar visita | `RutaReservarVisita` | Elegir fecha y hora; crear o modificar | `idAnimal`, `idVisita` (opcional) |
| Tienda | `RutaTienda` | Catálogo de productos con filtros | — |
| Detalle de producto | `RutaDetalleProducto` | Ficha del producto, favorito y aviso de stock | `idProducto` |
| Perfil | `RutaPerfil` | Datos del usuario, solicitudes, visitas y favoritos | — |
| Ajustes | `RutaAjustes` | Notificaciones, tema y cerrar sesión | — |
| Mis solicitudes | `RutaMisSolicitudes` | Solicitudes enviadas y su estado; desde aquí se editan o cancelan | — |
| Mis visitas | `RutaMisVisitas` | Visitas próximas y anteriores; desde aquí se modifican, anulan o se ve su QR | — |
| Mis favoritos | `RutaMisFavoritos` | Productos marcados como favoritos; desde aquí se abren o se quitan | — |

**Recorrido de adopción:** la pestaña Adopciones abre el mapa de protectoras; al pulsar una protectora se abren sus animales, y desde ahí la ficha de cada animal. La pestaña sigue marcada en todas esas pantallas.

**Diseño adaptativo:** en móvil se usa una barra inferior (Inicio, Adopciones, Tienda, Perfil); en pantallas anchas, un `NavigationRail` lateral y vista lista-detalle.

**Vista lista-detalle (F7-01):** «Animales de una protectora» y la Tienda usan `ui/componentes/ListaConDetalle`, que envuelve `NavigableListDetailPaneScaffold` de Material 3 adaptive.
- En ventanas expandidas (tablet en horizontal) se ven la lista y el detalle a la vez; si no hay nada elegido, el detalle lo indica.
- En ventanas compactas y medianas se ve un panel cada vez: lista → detalle, y Atrás vuelve a la lista.
- El elemento elegido se conserva al girar la pantalla.
- La ficha del animal y el detalle del producto siguen teniendo su ruta propia (`RutaDetalleAnimal`, `RutaDetalleProducto`) para abrirlos desde Inicio, Mis solicitudes, Mis visitas y Mis favoritos. Sus ViewModels reciben el id por inyección asistida (`@AssistedInject`), así sirven en los dos casos.

## 🗄️ Datos

| Almacén | Qué guarda |
|---|---|
| Firebase Authentication | Cuentas de usuario |
| Cloud Firestore | Protectoras, animales, productos, solicitudes, visitas y usuarios |
| Room | Favoritos, avisos de stock, borrador de solicitud, fotos del hogar de cada solicitud y caché del catálogo |
| DataStore Preferences | Avisos activados, tema, ruta de la foto de perfil y último estado conocido de las solicitudes de cada cuenta |
| Almacenamiento interno | Fotos del hogar y foto de perfil |

**Colecciones de Firestore:** `protectoras`, `animales`, `productos`, `solicitudes`, `visitas`, `usuarios`.

**Colección `usuarios`:** un documento por cuenta, con el id de Firebase Authentication. Se crea al registrarse.

| Campo | Tipo | Descripción |
|---|---|---|
| `nombre` | String | Nombre que se escribió en el registro |
| `correo` | String | Correo de la cuenta |

**Colección `protectoras`:** una por protectora. Se cargan con el script de datos de ejemplo.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | String | Identificador (`protectora-01`...). Coincide con el id del documento |
| `nombre`, `direccion` | String | Nombre y dirección |
| `latitud`, `longitud` | Number | Posición en el mapa |
| `telefono`, `email` | String | Contacto (botón «Llamar») |
| `horario` | String | Horario de atención, que se muestra también al reservar una visita |

**Colección `animales`:** uno por animal. Se cargan con el script de datos de ejemplo.

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | String | Identificador (`animal-01`...). Coincide con el id del documento |
| `nombre`, `raza` | String | Nombre y raza |
| `especie` | String | `PERRO`, `GATO`, `CONEJO` u `OTRO` |
| `edadMeses` | Number | Edad aproximada en meses (los filtros la agrupan en cachorro, adulto y sénior) |
| `tamano` | String | `PEQUENO`, `MEDIANO` o `GRANDE` |
| `sexo` | String | `MACHO` o `HEMBRA` |
| `descripcion`, `caracter`, `estadoSalud` | String | Textos de la ficha |
| `fotos` | Array de String | URLs de las fotos |
| `idProtectora` | String | Protectora a la que pertenece |
| `disponible` | Boolean | `false` si ya no está en adopción: no sale en el catálogo |
| `destacado` | Boolean | Candidato a «Animales que te necesitan» en el Inicio |

**Colección `solicitudes`:** una por solicitud de adopción.

| Campo | Tipo | Descripción |
|---|---|---|
| `idUsuario` | String | Usuario que la envía |
| `idAnimal` | String | Animal solicitado |
| `idProtectora` | String | Protectora del animal |
| `respuestas` | Mapa | Tipo de vivienda, jardín o terraza, alquiler, experiencia previa, otros animales, horario y motivo |
| `estado` | String | `PENDIENTE`, `ACEPTADA`, `RECHAZADA` o `CANCELADA`. La protectora lo cambia desde la consola; cancelar no borra el documento |
| `fechaCreacion` | Timestamp | La pone el servidor al crearla |

**Colección `visitas`:** una por visita reservada.

| Campo | Tipo | Descripción |
|---|---|---|
| `idUsuario` | String | Usuario que reserva la visita |
| `idAnimal` | String | Animal que se quiere conocer |
| `idProtectora` | String | Protectora donde es la visita |
| `fechaHora` | Timestamp | Fecha y hora de la visita |
| `estado` | String | `PROGRAMADA` o `CANCELADA`. Anular no borra el documento |
| `fechaCreacion` | Timestamp | La pone el servidor al crearla |

En los dos modelos, el id del documento se lee con `@DocumentId` y no se guarda como campo.

**Colección `productos`:** uno por producto de la tienda. Se cargan con el script de datos de ejemplo (F3-03).

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | String | Identificador del producto (`producto-01`...). Coincide con el id del documento y se guarda también como campo para que `toObject` lo rellene |
| `nombre` | String | Nombre del producto |
| `descripcion` | String | Descripción y características |
| `precio` | Number | Precio en euros (informativo: la app no tiene pagos) |
| `categoria` | String | `ALIMENTACION`, `JUGUETES`, `HIGIENE`, `ACCESORIOS` o `SALUD` |
| `tipoAnimal` | String o `null` | Animal al que va dirigido (`PERRO`, `GATO`...). `null` si vale para cualquier mascota |
| `imagen` | String | URL de la foto del producto |
| `stock` | Number | Unidades disponibles. `0` significa agotado; la app lo guarda tal cual y lo interpreta la pantalla o el aviso de stock |

**Entidades de Room:** `EntidadProductoFavorito`, `EntidadAvisoStock`, `EntidadBorradorSolicitud`, `EntidadFotosSolicitud`, `EntidadCacheAnimal`, `EntidadCacheProducto`. Todas las entidades del usuario llevan `idUsuario`, para que dos cuentas en el mismo móvil no compartan datos.

### Base de datos local (Room)

Hay **una sola base de datos para toda la app**, `petworld.db` (`BaseDatosPetWorld`), y cada área añade en ella sus tablas.

| Tabla | Entidad | Qué guarda | Issue |
|---|---|---|---|
| `cache_animales` | `EntidadCacheAnimal` | Copia de los animales descargados de Firestore, para ver el catálogo sin conexión. No lleva `idUsuario` porque el catálogo es igual para todos | F3-09 |
| `cache_productos` | `EntidadCacheProducto` | Copia de los productos descargados de Firestore, para ver la tienda sin conexión. No lleva `idUsuario` porque la tienda es igual para todos | F6-02 |
| `borradores_solicitud` | `EntidadBorradorSolicitud` | Respuestas del cuestionario de solicitud a medio rellenar. La clave es `idUsuario` + `idAnimal`: como mucho un borrador por animal y por cuenta | F5-03 |
| `fotos_solicitud` | `EntidadFotosSolicitud` | Rutas de las fotos del hogar de cada solicitud enviada. Las fotos no se suben a Firestore: solo están en el móvil. La clave es `idUsuario` + `idSolicitud` | F5-04 |
| `productos_favoritos` | `EntidadProductoFavorito` | Productos que cada usuario ha marcado como favoritos. La clave es `idUsuario` + `idProducto`: cada cuenta tiene los suyos y no se repiten. Solo guarda el id; los datos salen de `cache_productos` | F6-06 |
| `avisos_stock` | `EntidadAvisoStock` | Suscripciones a reposición de stock de productos agotados. La clave es `idUsuario` + `idProducto` | F6-08 |

- `datos/local/basedatos`: `BaseDatosPetWorld` (tablas y versión) y `Conversores` (guardan la lista de fotos y los enums como texto).
- `datos/local/entidades`: una entidad por tabla, con sus funciones para pasarla al modelo de la app y al revés.
- `datos/local/dao`: las consultas de cada tabla.
- `datos/local/UsarRoom`: `usarRoom` ejecuta una operación de Room y, si falla, lo apunta en el Logcat y sigue como si no hubiera datos guardados, para que un problema del móvil no rompa la pantalla. La usan `LecturaConCache` y `RepositorioBorradoresRoom`.
- `di/ModuloBaseDatos`: crea la base de datos con Hilt y entrega sus DAO.
- `datos/remoto/LecturaConCache`: decide si los datos se leen de Firestore o de la copia de Room. La comparten los repositorios con caché (`RepositorioAnimalesFirestore` y `RepositorioProductosFirestore`).

**Caché del catálogo (F3-09).** `RepositorioAnimalesFirestore` pide los animales a Firestore. Si responde, guarda una copia en Room y devuelve lo descargado; si falla (por ejemplo, sin conexión), devuelve la copia de Room, y si tampoco hay copia, el error de siempre. Las pantallas y los ViewModels no notan la diferencia. Al guardar, se reemplazan los animales de esa protectora (así desaparecen los adoptados) y los destacados.

**Caché de la tienda (F6-02).** `RepositorioProductosFirestore` funciona igual: pide los productos a Firestore, guarda una copia en Room y, si Firestore falla, devuelve esa copia. Al descargar la lista completa se reemplazan todos los productos guardados (así desaparecen los que se quiten de la tienda). Los agotados (`stock = 0`) también se guardan: decidir qué hacer con ellos es cosa de la pantalla o del aviso de stock.

**Borrador de la solicitud (F5-03).** Si el usuario sale del cuestionario a mitad, sus respuestas se guardan en `borradores_solicitud` y aparecen al volver a ese mismo animal. Cada animal tiene su borrador y cada cuenta los suyos.
- `datos/modelo/BorradorSolicitud`: las respuestas del cuestionario. Las preguntas de opción son `null` mientras no se contestan.
- `datos/repositorio/RepositorioBorradores` (implementación `RepositorioBorradoresRoom`): guarda, obtiene y borra el borrador de un animal. Añade el `idUsuario` de la sesión y, si Room falla, sigue como si no hubiera borrador, para no bloquear el cuestionario.
- `SolicitudViewModel` recupera el borrador al abrir el cuestionario, lo guarda medio segundo después de cada cambio y al salir de la pantalla, y lo borra cuando la solicitud se envía con éxito. Si se vacían todas las respuestas, el borrador se borra.
- Solo se usa al **crear** una solicitud: al editarla (F5-06), las respuestas salen de Firestore.
- Las fotos del hogar (F5-04) del borrador se guardan en `rutasFotosHogar`. Al enviar la solicitud pasan a `fotos_solicitud`.

**Productos favoritos (F6-06).** Los favoritos se guardan solo en Room, con el `idUsuario` de la sesión, así que dos cuentas en el mismo móvil no los comparten. Se exponen como `Flow`: el botón del detalle y la lista de «Mis favoritos» se actualizan solos al marcar o desmarcar, sin recargar.
- `datos/local/dao/DaoProductoFavorito`: marca, desmarca y consulta favoritos. La lista junta `productos_favoritos` con `cache_productos` (`JOIN`), así que los datos del producto nunca se quedan desactualizados y, si un producto se quita de la tienda, desaparece también de favoritos.
- `datos/repositorio/RepositorioProductos`: `observarEsFavorito`, `marcarFavorito` y `observarFavoritos`. Añade el `idUsuario` de la sesión y, al cambiar de cuenta, pasa a mirar los favoritos de la nueva (`flatMapLatest`).
- `DetalleProductoViewModel` expone `esFavorito` para el botón del detalle, y `MisFavoritosViewModel` escucha la lista: al quitar un favorito, desaparece solo.

**Cómo añadir una tabla:**
1. Crea la entidad en `entidades` y su DAO en `dao`. Si guarda datos de un usuario, añade `idUsuario` y filtra por él en las consultas.
2. Añade la entidad a `entities` en `BaseDatosPetWorld` y su DAO como `abstract fun`, y **sube `version` en 1**.
3. Si usa un tipo nuevo (por ejemplo `CategoriaProducto`), añade su conversor en `Conversores`.
4. Añade un `@Provides` para el DAO en `ModuloBaseDatos`.

### Preferencias (DataStore)

Hay un único DataStore para toda la app (`di/ModuloPreferencias`):

| Clave | Tipo | Qué guarda | Por cuenta |
|---|---|---|---|
| `tema` | String | Modo claro u oscuro elegido en Ajustes. Si no existe, se sigue al dispositivo | No |
| `aviso_stock`, `aviso_solicitudes`, `aviso_visitas` | Boolean | Si cada tipo de aviso está activado. Si no existe, se considera activado | No |
| `foto_perfil_<idUsuario>` | String | Ruta de la foto de perfil | Sí |
| `estados_solicitudes_<idUsuario>` | Conjunto de String | Último estado conocido de cada solicitud, para avisar solo cuando cambia (F6-09) | Sí |

**Cómo ver los datos:** con la app en marcha, **View > Tool Windows > App Inspection > Database Inspector**. Las bases de datos salen en el panel **Databases**, a la derecha: `petworld.db` es la de Room, y la que empieza por `firestore.` es la caché interna de Firestore.

### Fotos de cámara y galería

La foto de perfil (F5-10) y las fotos del hogar (F5-04) comparten la misma lógica:

- `ui/componentes/SelectorFoto`: diálogo «Hacer foto» o «Elegir de la galería». Pide el permiso de cámara solo al pulsar «Hacer foto» y devuelve el `Uri` de la foto en `alElegirFoto`. No guarda nada. Si se le pasa `alQuitarFoto` (opcional), muestra también «Quitar foto».
- `datos/local/AlmacenFotos`: crea el `Uri` donde la cámara deja la foto (en `cache/fotos_temporales/`, compartida con un `FileProvider` declarado en el manifiesto y en `res/xml/file_paths.xml`), copia la foto a `files/fotos/` y borra las que ya no se usan.
- `datos/repositorio/RepositorioFotoPerfil`: guarda la ruta de la foto de perfil en DataStore con la clave `foto_perfil_<idUsuario>`, así que cada cuenta tiene la suya. Al cambiarla o quitarla se borra el archivo anterior.

Las fotos solo quedan en el móvil: no se suben a Firebase Storage.

**Cómo reutilizarlo en otra pantalla:**
1. Pon `SelectorFoto` en la pantalla (siempre presente, aunque el diálogo no se vea) con `visible`, `alCerrar`, `crearUriCamara` y `alElegirFoto`.
2. En el repositorio del área, inyecta `AlmacenFotos` y usa `crearUriParaCamara()` y `copiarAlAlmacenamientoInterno(uri)`, que devuelve la ruta de la copia.
3. El ViewModel hace de puente entre los dos, igual que `PerfilViewModel`.

### Panel de filtros

Adopciones (F3-06) y Tienda (F6-04) comparten el panel de `ui/componentes/PanelFiltros.kt`:

- `PanelFiltros`: panel plegable con el chip «Filtros (n)» y «Limpiar filtros». Recibe `numeroActivos`, `alLimpiar` y los grupos de chips como contenido. El plegado se guarda con `rememberSaveable`.
- `GrupoFiltro`: un título y una fila de `FilterChip`, genérico para cualquier enum (`Especie`, `Tamano`, `CategoriaProducto`...).
- `SinResultadosFiltros`: mensaje cuando hay datos pero ninguno cumple los filtros, con acceso a limpiarlos.

**Cómo añadir filtros a otra pantalla:**
1. Crea una data class con un `Set` por grupo y una función `cumple()`, como `FiltrosTienda`.
2. En el ViewModel, une la carga y los filtros con `combine` y usa `alternar()` para marcar y desmarcar chips.
3. En el estado, añade un booleano que distinga «no hay datos» de «ninguno cumple los filtros», como `tiendaSinProductos`.

### Notificaciones locales y WorkManager (F6-07)

PetWorld registra tres canales de notificación en `NotificadorPetWorld` al arrancar en `PetWorldApp`: `canal_stock`, `canal_solicitudes` y `canal_visitas`.

| Worker | Cuándo se ejecuta | Qué hace | Al pulsar la notificación |
|---|---|---|---|
| `WorkerComprobadorStock` (F6-08) | Cada 15 minutos mientras haya suscripciones | Avisa si un producto agotado vuelve a tener stock y borra esa suscripción | Abre la app |
| `WorkerAvisosSolicitudes` (F6-09) | Cada 15 minutos con sesión iniciada | Avisa si una solicitud pasa a aceptada o rechazada | Abre «Mis solicitudes» |
| `WorkerRecordatorioVisita` (F6-10) | Una vez, 24 horas antes de cada visita (al momento si falta menos) | Recuerda la visita con el animal, el día y la hora. Se sustituye al modificarla y se cancela al anularla o al cerrar sesión | Abre «Mis visitas» |
| `WorkerPruebaNotificacion` (F6-07) | Al pulsar el botón de prueba de Ajustes (solo en depuración) | Comprueba que las notificaciones funcionan | — |

Los programadores (`Programador…` en `tareas/`) se encargan de encolar cada worker con un nombre único, para no duplicarlos.

**Cómo añadir una nueva notificación local:**
1. Crear una clase anotada con `@HiltWorker` que extienda de `CoroutineWorker(contexto, workerParams)` en `tareas/`.
2. Antes de notificar, comprobar si el usuario tiene activado ese tipo de aviso en Ajustes con `RepositorioPreferencias.estaAvisoActivado(TipoAviso.X)` (F6-11). Si es un tipo nuevo, añadirlo a `TipoAviso` y poner su interruptor en `PantallaAjustes`.
3. Invocar `NotificadorPetWorld.mostrarNotificacion(...)` especificando el canal correspondiente (`CANAL_STOCK`, `CANAL_SOLICITUDES` o `CANAL_VISITAS`).
4. Solicitar el permiso `POST_NOTIFICATIONS` en tiempo de uso con `SolicitadorPermisoNotificaciones` (API 33+).
5. Programar la tarea con `WorkManager.getInstance(contexto).enqueue(...)`.

### Datos de ejemplo en Firestore

Las colecciones `protectoras`, `animales` y `productos` se rellenan con los datos de ejemplo de [`docs/datos/`](docs/datos/) (4 protectoras, 20 animales y 15 productos). Los scripts de [`scripts/cargar-datos`](scripts/cargar-datos/) permiten cargarlos y borrarlos. Al cargarlos, cada documento usa como id el `id` del JSON (`protectora-01`, `animal-01`, `producto-01`...), que también se guarda como campo para que `toObject` lo rellene.

**Antes de usar los scripts (solo la primera vez):**

1. Instala [Node.js](https://nodejs.org) (versión LTS).
2. Descarga la clave de la cuenta de servicio en la consola de Firebase: **Configuración > General > Cuentas de servicio > Generar nueva clave privada**.
3. Renómbrala a `clave-servicio.json` y cópiala en `scripts/cargar-datos/`. El `.gitignore` la excluye: **nunca la subas**, porque da acceso total al proyecto.
4. Desde la raíz del repositorio, instala las dependencias:
   ```bash
   cd scripts/cargar-datos
   npm install
   ```

**Cómo cargarlos (o volver a cargarlos):**

```bash
npm run cargar
```

Deberías ver `✔ protectoras: 4 documentos`, `✔ animales: 20 documentos` y `✔ productos: 15 documentos`.

**Cómo borrarlos (por ejemplo, para probar los estados de lista vacía):**

```bash
npm run limpiar              # modo de prueba: dice qué borraría, no borra nada
npm run limpiar:confirmado   # borra de verdad
```

Solo se borran los documentos de `protectoras`, `animales` y `productos` cuyos ids aparecen en `docs/datos/`; no se tocan otros documentos ni otras colecciones (`usuarios`, `solicitudes`...). Firestore es compartido por todo el equipo: **avisa antes de limpiar** y vuelve a cargar los datos con `npm run cargar` al terminar.

**A tener en cuenta:**
- Los dos scripts se pueden repetir sin problema: la carga sobrescribe cada documento sin duplicarlo, y borrar un documento que ya no existe no da error.
- Si se elimina un elemento de un JSON, su documento **no** se borra de Firestore, ni con `npm run cargar` ni con `npm run limpiar:confirmado` (los dos leen los ids de los JSON): hay que borrarlo a mano desde la consola.
- La clave de administrador se salta las reglas de seguridad; por eso los scripts pueden escribir y borrar aunque las reglas solo permitan leer el catálogo.
- El aviso ``The `credentials` option is deprecated`` que aparece al ejecutarlos viene de una librería interna de Firebase y no afecta al resultado.

### Reglas de seguridad de Firestore (F7-05)

Las reglas están en [`firestore.rules`](firestore.rules) y son una copia exacta de las publicadas en la consola de Firebase (**Firestore Database > Reglas**). Si se cambia una, hay que actualizar la otra.

| Colección | Leer | Crear | Modificar | Borrar |
|---|---|---|---|---|
| `usuarios` | Solo el suyo | Solo el suyo | Solo el suyo | Nadie |
| `protectoras`, `animales`, `productos` | Con sesión iniciada | Nadie | Nadie | Nadie |
| `solicitudes` | Solo las suyas | A su nombre y `PENDIENTE` | Respuestas o cancelar, mientras esté `PENDIENTE` | Nadie |
| `visitas` | Solo las suyas | A su nombre y `PROGRAMADA` | Fecha o anular, mientras esté `PROGRAMADA` y no haya pasado | Nadie |

En `usuarios` no se usa `write`, porque incluye `delete`: se permiten solo `create` y `update`. Las reglas no filtran resultados, así que las consultas de «Mis solicitudes» y «Mis visitas» filtran por `idUsuario`; si no, Firestore rechazaría la consulta entera.

**Pruebas con el Área de pruebas de reglas de la consola:**

| # | Operación | Ruta | Usuario | Resultado |
|---|---|---|---|---|
| 1 | get | `usuarios/{uid}` | El dueño | ✅ Permitido |
| 2 | get | `usuarios/{uid}` | Otro usuario | ❌ Denegado |
| 3 | delete | `usuarios/{uid}` | El dueño | ❌ Denegado |
| 4 | get | `animales/animal-01` | Sin sesión | ❌ Denegado |
| 5 | get | `animales/animal-01` | Con sesión | ✅ Permitido |
| 6 | create | `productos/prueba` | Con sesión | ❌ Denegado |
| 7 | get | `solicitudes/{id}` | Otro usuario | ❌ Denegado |
| 8 | delete | `solicitudes/{id}` | El dueño | ❌ Denegado |
| 9 | get | `visitas/{id}` | Otro usuario | ❌ Denegado |
| 10 | delete | `visitas/{id}` | El dueño | ❌ Denegado |

**Secretos:** se ha comprobado que `google-services.json`, `clave-servicio.json` y `local.properties` no están en el repositorio ni en su historial (`git ls-files` y `git log --all -- <archivo>`).

## 🧪 Pruebas

### Pruebas unitarias (F7-03)

Están en `app/src/test/` y se ejecutan sin móvil, también en el CI:

```bash
./gradlew testDebugUnitTest
```

| Área | Clases probadas |
|---|---|
| Adopciones | `AnimalesProtectoraViewModel`, `MapaProtectorasViewModel` |
| Solicitudes | `SolicitudViewModel` (validación, envío, borrador y edición), `MisSolicitudesViewModel` |
| Visitas | `ReservarVisitaViewModel`, `MisVisitasViewModel` |
| Tienda | `TiendaViewModel` (carga y filtros), `DetalleProductoViewModel`, `LecturaConCache` (caché de Room) |

- `util/ReglaCorrutinas` cambia `Dispatchers.Main` por un dispatcher de prueba, para que `viewModelScope` funcione sin móvil.
- Los repositorios se sustituyen por versiones falsas en memoria (`falsos/`). Los programadores de avisos, que necesitan un `Context`, se simulan con MockK.
- Los ViewModels que leen la ruta con `toRoute()` se prueban con **Robolectric** (`@RunWith(RobolectricTestRunner::class)`), porque `toRoute()` necesita un `Bundle` de Android. Su configuración está en `app/src/test/resources/robolectric.properties`.

### Pruebas de interfaz (F7-04)

Están en `app/src/androidTest/` y necesitan un móvil o un emulador conectado:

```bash
./gradlew connectedDebugAndroidTest
```

El informe queda en `app/build/reports/androidTests/connected/debug/index.html`. Prueban las funciones `Contenido…` de Login, Registro, Animales de una protectora (con los filtros) y el cuestionario de solicitud, con estados de ejemplo y sin Firebase. Esas funciones son `internal` (y no `private`) para poder llamarlas desde las pruebas.

El CI no ejecuta estas pruebas, porque necesitan un dispositivo.

## ⚙️ Decisiones técnicas

- **Notificaciones con WorkManager** en lugar de alarmas exactas, que exigen un permiso especial. Un worker periódico comprueba el stock de los productos suscritos y el estado de las solicitudes. Las notificaciones se envían de forma segura a través de `NotificadorPetWorld` comprobando el permiso `POST_NOTIFICATIONS` en tiempo de uso (Android 13+). `PetWorldApp` implementa `Configuration.Provider` para inyectar dependencias Hilt en los `Worker`s mediante `HiltWorkerFactory`.
- **Sin notificaciones push de servidor**, porque Firebase Cloud Messaging con Cloud Functions requiere el plan de pago de Firebase.
- **Fotos copiadas al almacenamiento interno** antes de guardar su ruta, porque las URIs del selector pueden dejar de ser accesibles.
- **Photo Picker** para elegir fotos de la galería, que no necesita permiso de almacenamiento.
- **Contrato `TakePicture` en lugar de CameraX** para hacer fotos: abre la app de cámara del sistema, no añade dependencias y no obliga a programar una pantalla de cámara propia. Como la app declara el permiso `CAMERA`, Android exige concederlo también para abrir la cámara del sistema; se pide al pulsar «Hacer foto» y, si se deniega, queda la galería.
- **Foto de perfil por cuenta en DataStore.** A diferencia del tema, la foto es de cada cuenta: su ruta se guarda con una clave que incluye el `idUsuario`. Para un solo valor por usuario, DataStore es más sencillo que una tabla de Room.
- **KSP en lugar de kapt** para generar el código de Hilt, porque el Kotlin integrado de AGP 9 no es compatible con kapt.
- **Iconos como Vector Assets**, porque Material 3 ya no incluye la librería de iconos.
- **MapLibre Compose + OpenFreeMap** en lugar de Google Maps Compose, para renderizar mapas vectoriales sin depender de una cuenta de facturación en Google Cloud ni claves de API.
- **Sesión persistente con Firebase Authentication**, que guarda la sesión por sí sola, así que no hace falta guardarla en DataStore. Mientras se comprueba al abrir la app, la **Splash Screen** se mantiene en pantalla para que no se vea el login un instante.
- **Tema que sigue al dispositivo por defecto.** Mientras el usuario no toque el interruptor de «Modo oscuro» en Ajustes, la app usa el modo del dispositivo. Al usarlo, la elección se guarda en **DataStore** y prevalece sobre el sistema. Es una preferencia del dispositivo, no de cada cuenta, así que no lleva `idUsuario`. La Splash Screen espera también a leer el tema, para que la app no aparezca un instante con el tema equivocado.
- **Ajustes de notificaciones en DataStore (F6-11).** Cada tipo de aviso (stock, solicitudes y recordatorios de visita) tiene su interruptor en Ajustes, y todos están activados por defecto: mientras no se guarde nada, se leen como activados. Igual que el tema, son preferencias del dispositivo y no de cada cuenta. Los workers consultan la preferencia con `estaAvisoActivado` justo antes de avisar. El de solicitudes sigue guardando los estados aunque el aviso esté desactivado, para no avisar de cambios antiguos al reactivarlo, y el de stock no borra las suscripciones. Si las notificaciones están bloqueadas en el sistema, Ajustes lo indica con un botón que abre los ajustes de notificaciones de la app.
- **Caché del catálogo en Room y no en la de Firestore.** Firestore tiene su propia caché sin conexión, pero el proyecto pide Room. Por eso los animales y los productos se piden con `Source.SERVER` (solo al servidor): sin conexión, Firestore da error y el repositorio usa la copia de Room. Las protectoras no se guardan en Room y siguen usando la caché de Firestore. Sin conexión, las fotos solo se ven si Coil las tiene en su caché. Limitación conocida: si sin conexión se abre una protectora que nunca se cargó, pero alguno de sus animales se guardó como destacado, solo se ven esos.
- **`fallbackToDestructiveMigration` en Room mientras estemos en desarrollo.** Al subir la versión de la base de datos, la del móvil se borra y se crea de nuevo, así que no hacen falta migraciones. Solo se pierden los datos locales del móvil de pruebas.
- **Borrador guardado con retardo y al salir de la pantalla.** Guardar con cada letra escribiría en Room continuamente, así que se espera medio segundo sin cambios (`debounce`). Como al salir puede no haber pasado ese medio segundo, también se guarda en `onCleared`. Si Android cierra la app de golpe, `onCleared` no se ejecuta, pero lo escrito hasta medio segundo antes ya estaba guardado.
- **Características del producto a partir de sus datos.** El modelo `Producto` no tiene un campo de características, así que la ficha las muestra con los datos que ya existen: categoría, tipo de animal («Todos los animales» si no tiene) y unidades disponibles. Así no hace falta cambiar Firestore, Room ni los datos de ejemplo.
- **Sin copia de seguridad automática** (`allowBackup="false"`): los datos importantes están en Firestore, y los locales (borradores, fotos del hogar, favoritos) no deben copiarse fuera del móvil (F7-05).
- **Filtros en el ViewModel, sin nuevas consultas (F3-06 y F6-04).** Adopciones y Tienda cargan su lista una vez y la filtran en memoria: el ViewModel guarda por separado la carga y los filtros y los une con `combine`, así que cambiar un filtro no vuelve a consultar Firestore ni Room, y reintentar la carga no borra los filtros. Como viven en el ViewModel, se conservan al girar la pantalla. Los productos sin tipo de animal sirven para cualquiera, así que aparecen con cualquier filtro de tipo de animal.

## 📋 Estado del proyecto

- [x] **Fase 1 · Base del proyecto:** Hilt, Navigation Compose con rutas vacías, tema Material 3 y estructura de paquetes.
- [x] **Fase 2 · Autenticación:** Firebase Auth, Login, Registro, sesión persistente, cierre de sesión, perfil básico y ajustes con modo oscuro.
- [x] **Fase 3 · Catálogo de adopción:** datos en Firestore, listado con filtros, detalle de animal y caché en Room.
- [x] **Fase 4 · Mapa:** protectoras en el mapa, permiso de ubicación, distancia y "Cómo llegar".
- [x] **Fase 5 · Solicitudes y visitas:** cuestionario con borrador, fotos del hogar, editar y cancelar solicitudes, reserva, modificación y anulación de visitas, y perfil.
- [x] **Fase 6 · Tienda y notificaciones:** catálogo con filtros, detalle, favoritos, aviso de stock, aviso de cambio de estado de solicitud, recordatorio de visita y ajustes de notificaciones.
- [x] **Fase 7 · Acabado:** vista lista-detalle en tablet, QR de la visita, identidad visual y rediseño, accesibilidad, seguridad, pruebas y documentación.

## ▶️ Cómo ejecutar el proyecto

**Requisitos:** Android Studio Rabbit (2026.2.1) o superior, JDK 17 o superior (incluido en Android Studio), y un dispositivo o emulador con Android 8.0 (API 26) o superior (con Google Play Services recomendado para la ubicación).

1. Clona el repositorio:
   ```bash
   git clone https://github.com/Elenaccgg/AplicacionesMoviles_AppAndroid.git
   ```
2. Ábrelo con Android Studio y espera a que termine la sincronización de Gradle.
3. Configura las claves privadas (ver siguiente apartado).
4. Si el proyecto de Firebase está vacío, carga los datos de ejemplo (ver [Datos de ejemplo en Firestore](#datos-de-ejemplo-en-firestore)) y publica las reglas de [`firestore.rules`](firestore.rules).
5. Ejecuta la app en un emulador o en un móvil real.

La app es para Android 8.0 o superior (`minSdk 26`) y apunta a la versión 37 (`targetSdk 37`).

### 🔑 Configuración de claves

Por seguridad, este repositorio **no incluye claves privadas ni archivos de configuración** con credenciales. Antes de compilar, cada miembro del equipo tiene que añadirlos en local:

- **Firebase:** el archivo `google-services.json` **no está en el repositorio**. Sin él, la app no compila.
    1. Pide el archivo en el canal privado del equipo.
    2. Cópialo en la carpeta `app/`, de forma que quede en `app/google-services.json` (al lado de `app/build.gradle.kts`).
    3. En Android Studio, pulsa **Sync Project with Gradle Files**.

  Conecta la app con el proyecto PetWorld de Firebase (Authentication y Firestore). El `.gitignore` ya lo excluye; si alguna vez aparece en un commit, desmárcalo antes de confirmar.


## 🤖 Integración Continua (CI)

El proyecto cuenta con un flujo de integración continua en GitHub Actions (`.github/workflows/ci.yml`) que se ejecuta automáticamente en cada **Pull Request hacia `main`**.

### ¿Qué comprueba el CI?
- **Compilación en modo debug (`./gradlew assembleDebug`):** Verifica que todo el código compila correctamente (Hilt, KSP, rutas tipadas de Navigation Compose, etc.).
- **Pruebas unitarias (`./gradlew testDebugUnitTest`):** Ejecuta la suite de tests unitarios del proyecto.

Las pruebas de interfaz (`connectedDebugAndroidTest`) no se ejecutan en el CI porque necesitan un dispositivo: hay que pasarlas en local antes de abrir la PR.

> [!IMPORTANT]
> Ningún PR puede unirse a `main` si la compilación falla o si alguna prueba unitaria no pasa.

### ¿Qué hacer si falla el CI?
1. **Revisa los logs en GitHub:** Entra en la pestaña **Actions** de tu PR en GitHub para ver en qué paso exacto se ha producido el error (compilación o tests).
2. **Reproduce el error en local:** Antes de subir nuevos cambios, ejecuta en tu terminal:
   ```bash
   ./gradlew clean assembleDebug testDebugUnitTest
   ```
3. **Corrige el error:** Arregla el fallo en tu rama local, haz commit y sube los cambios de nuevo (`git push`). El CI se volverá a ejecutar automáticamente.

## 🤝 Cómo contribuir

Antes de empezar a programar, lee las normas del equipo en [CONTRIBUTING.md](CONTRIBUTING.md).

## 📄 Documentación

La memoria de la práctica estará disponible en [docs/](docs/).