# PetWorld

> App Android para **adoptar animales de protectoras** y **descubrir productos para mascotas**.

Práctica final de la asignatura **Aplicaciones para dispositivos móviles** · Grado en Ingeniería Informática · UCAM

---

## 👥 Equipo

| Integrante | GitHub | Responsabilidades principales |
|---|---|---|
| Jose María Alcolea Soriano | [@jmalcoleas](https://github.com/jmalcoleas) | Por definir |
| Manuel Tijeras Piñero | [@mtijeras](https://github.com/mtijeras) | Por definir |
| Andrés Felipe Cardozo Martínez | [@Andrew7480](https://github.com/Andrew7480) | Revisión de código · Por definir |
| María Elena Campuzano García | [@Elenaccgg](https://github.com/Elenaccgg) | Revisión de código · Base del proyecto (fase 1) · Por definir |

## 🐾 Sobre la app

La aplicación se centra en dos áreas:

1. **Adopción responsable:** catálogo de animales de protectoras, ubicación de las protectoras en un mapa, solicitud de adopción con cuestionario de idoneidad y reserva de visitas para conocer al animal.
2. **Tienda:** catálogo informativo de productos para mascotas, con favoritos y aviso cuando un producto agotado vuelve a tener stock.

Las adopciones las gestionan siempre las protectoras. Los usuarios no publican animales: solo consultan, solicitan adopciones y reservan visitas, como ocurre en la realidad.

## 📱 Capturas

> Se añadirán cuando las pantallas estén terminadas.

| Login | Inicio | Detalle de animal | Mapa | Perfil |
|---|---|---|---|---|
| ![Login](docs/screenshots/login.png) | ![Inicio](docs/screenshots/inicio.png) | ![Detalle](docs/screenshots/detalle-animal.png) | ![Mapa](docs/screenshots/mapa.png) | ![Perfil](docs/screenshots/perfil.png) |

## ✨ Funcionalidades

### Cuenta y perfil
- Registro e inicio de sesión con correo y contraseña.
- Perfil con nombre, foto opcional y acceso a mis solicitudes, mis visitas y mis favoritos.
- Ajustes: activar o desactivar notificaciones, tema claro u oscuro y cerrar sesión.

### Adopciones y protectoras
- Listado de animales disponibles con foto, nombre, especie, edad aproximada y protectora.
- Filtros por especie, tamaño y edad.
- Detalle del animal: fotos, descripción, carácter, estado de salud y datos de la protectora.
- Mapa con las protectoras, sus datos de contacto y los animales de cada una.
- Distancia a cada protectora (solo si el usuario concede el permiso de ubicación).
- Botones para abrir la ruta en Google Maps y para llamar a la protectora.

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
- Filtros por tipo de animal y categoría (alimentación, juguetes, accesorios, higiene).
- Detalle del producto con descripción y características.
- Productos favoritos.
- Botón "Avísame cuando haya stock" en los productos agotados.

### Fuera de alcance
Login con redes sociales, publicación de animales por usuarios, gestión de solicitudes por la protectora dentro de la app, calendario real de disponibilidad de la protectora, carrito, pagos, pedidos e inventario, y gestión veterinaria de mascotas propias.

## 🚀 Funcionalidades avanzadas

| Funcionalidad | Uso en la app | Tecnología | Permiso |
|---|---|---|---|
| Mapa y ubicación | Protectoras en el mapa, distancia y "Cómo llegar" | Google Maps Compose, Fused Location Provider | Ubicación aproximada |
| Notificaciones locales | Recordatorio de visita, cambio de estado de la solicitud, reposición de stock | WorkManager, NotificationManager | Notificaciones (Android 13+) |
| Cámara | Fotos del hogar en la solicitud y foto de perfil | CameraX o contrato `TakePicture`, Photo Picker | Cámara |
| Código QR | QR de la reserva de visita | ZXing | Ninguno |

Los permisos se piden en el momento de uso, y la app sigue funcionando si el usuario los deniega.

## 🛠️ Tecnologías

- **Kotlin**
- **Jetpack Compose** + **Material 3** (tema propio claro y oscuro)
- **Navigation Compose** con rutas tipadas (`@Serializable`)
- **ViewModel** + **StateFlow** (arquitectura MVVM)
- **Hilt** para inyección de dependencias, con **KSP** para generar su código
- **Firebase Authentication** y **Cloud Firestore**
- **Room** para datos locales y caché
- **DataStore Preferences** para las preferencias del usuario
- **WorkManager** para las notificaciones
- **Google Maps Compose** y **Fused Location Provider**
- **CameraX** / **Photo Picker**
- **Coil** para cargar imágenes
- **ZXing** para el código QR
- **WindowSizeClass** para el diseño adaptativo

## 🏗️ Arquitectura

La app sigue la arquitectura **MVVM** con patrón **Repository**:

```
UI (Composables) → ViewModel → Repository → Fuente de datos (Firestore / Room / DataStore)
```

- Cada pantalla tiene su **ViewModel**, que expone su estado (`EstadoX`, el *UiState* de la pantalla) mediante `StateFlow`.
- Hay **un repositorio por área** (acceso, adopciones, solicitudes, visitas, tienda), que combina Firestore y Room. Cada repositorio se define como interfaz, lo que permite trabajar con una implementación falsa mientras la real no está lista.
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
│   ├── remoto             # Acceso a Firestore y Firebase Auth
│   ├── preferencias       # DataStore
│   └── repositorio        # Un repositorio por área
├── di                     # Módulos de Hilt
├── tareas                 # Workers de WorkManager (notificaciones)
└── ui
    ├── navegacion         # Rutas tipadas, NavHost y barra de navegación
    ├── componentes        # Composables reutilizables
    ├── tema               # Colores, tipografía y tema Material 3
    ├── acceso             # Login y Registro
    ├── inicio             # Inicio
    ├── adopciones         # Catálogo y detalle de animal
    ├── protectoras        # Mapa de protectoras
    ├── solicitudes        # Solicitud de adopción
    ├── visitas            # Reserva de visitas
    ├── tienda             # Tienda y detalle de producto
    └── perfil             # Perfil y Ajustes
```

Cada área de `ui/` contiene sus pantallas, sus ViewModels y sus estados. Las convenciones de nombres están en [CONTRIBUTING.md](CONTRIBUTING.md).

## 🧭 Navegación

La app tiene **12 destinos** en Navigation Compose con rutas tipadas, organizados en dos grafos: `GrafoAcceso` (login y registro) y `GrafoPrincipal` (el resto). Si hay sesión iniciada, la app arranca directamente en Inicio. Al cerrar sesión se limpia la pila de navegación.

| Pantalla | Ruta | Propósito | Parámetros |
|---|---|