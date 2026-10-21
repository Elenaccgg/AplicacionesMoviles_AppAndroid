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
| María Elena Campuzano García | [@Elenaccgg](https://github.com/Elenaccgg) | Revisión de código · Por definir |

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
- **Hilt** para inyección de dependencias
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

- Cada pantalla tiene su **ViewModel**, que expone un **UiState** mediante `StateFlow`.
- Hay **un repositorio por área** (autenticación, adopciones, solicitudes, visitas, tienda), que combina Firestore y Room.
- Las dependencias se proporcionan con **Hilt**.

### Estructura de paquetes

```
[paquete.base]
├── data
│   ├── local
│   │   ├── dao            # DAOs de Room
│   │   ├── entity         # Entidades de Room
│   │   └── database       # Base de datos de Room
│   ├── remote             # Acceso a Firestore y Firebase Auth
│   ├── preferences        # DataStore
│   └── repository         # Un repositorio por área
├── di                     # Módulos de Hilt
├── domain
│   └── model              # Modelos de la app (Animal, Shelter, Product...)
├── worker                 # Workers de WorkManager (notificaciones)
└── ui
    ├── navigation         # NavHost, rutas tipadas y barra de navegación
    ├── components         # Composables reutilizables
    ├── theme              # Colores, tipografía y tema Material 3
    └── screens
        ├── auth           # Login y Registro
        ├── home           # Inicio
        ├── adoption       # Catálogo y detalle de animal
        ├── shelters       # Mapa de protectoras
        ├── request        # Solicitud de adopción
        ├── visit          # Reserva de visitas
        ├── shop           # Tienda y detalle de producto
        ├── profile        # Perfil
        └── settings       # Ajustes
```

## 🧭 Navegación

La app tiene **12 destinos** en Navigation Compose, organizados en un grafo de autenticación y un grafo principal. Si hay sesión iniciada, la app arranca directamente en Inicio. Al cerrar sesión se limpia la pila de navegación.

| Pantalla | Propósito | Parámetros |
|---|---|---|
| Login | Acceder a la cuenta | — |
| Registro | Crear una cuenta nueva | — |
| Inicio | Animales destacados y accesos a adopciones, mapa y tienda | — |
| Adopciones | Catálogo de animales con filtros | — |
| Detalle de animal | Ficha del animal y su protectora | `animalId` |
| Mapa de protectoras | Protectoras en el mapa, distancia y contacto | `shelterId` (opcional) |
| Solicitud de adopción | Cuestionario y fotos del hogar; crear o editar | `animalId`, `requestId` (opcional) |
| Reservar visita | Elegir fecha y hora; crear o modificar | `animalId`, `visitId` (opcional) |
| Tienda | Catálogo de productos con filtros | — |
| Detalle de producto | Ficha del producto, favorito y aviso de stock | `productId` |
| Perfil | Datos del usuario, solicitudes, visitas y favoritos | — |
| Ajustes | Notificaciones, tema y cerrar sesión | — |

**Diseño adaptativo:** en móvil se usa una barra inferior (Inicio, Adopciones, Tienda, Perfil); en pantallas anchas, un `NavigationRail` lateral y vista lista-detalle.

## 🗄️ Datos

| Almacén | Qué guarda |
|---|---|
| Firebase Authentication | Cuentas de usuario |
| Cloud Firestore | Protectoras, animales, productos, solicitudes, visitas y usuarios |
| Room | Favoritos, suscripciones de stock, borrador de solicitud y caché del catálogo |
| DataStore Preferences | Notificaciones activadas y tema |
| Almacenamiento interno | Fotos del hogar y foto de perfil |

**Colecciones de Firestore:** `shelters`, `animals`, `products`, `adoptionRequests`, `visits`, `users`.

**Entidades de Room:** `FavoriteProductEntity`, `StockAlertEntity`, `RequestDraftEntity`, `AnimalCacheEntity`, `ProductCacheEntity`. Todas las entidades del usuario llevan `userId`, para que dos cuentas en el mismo móvil no compartan datos.

## ⚙️ Decisiones técnicas

- **Notificaciones con WorkManager** en lugar de alarmas exactas, que exigen un permiso especial. Un worker periódico comprueba el stock de los productos suscritos y el estado de las solicitudes.
- **Sin notificaciones push de servidor**, porque Firebase Cloud Messaging con Cloud Functions requiere el plan de pago de Firebase.
- **Fotos copiadas al almacenamiento interno** antes de guardar su ruta, porque las URIs del selector pueden dejar de ser accesibles.
- **Photo Picker** para elegir fotos de la galería, que no necesita permiso de almacenamiento.

## 📋 Estado del proyecto

- [ ] **Fase 1 · Base del proyecto:** Hilt, Navigation Compose con rutas vacías, tema Material 3 y estructura de paquetes.
- [ ] **Fase 2 · Autenticación:** Firebase Auth, Login, Registro, sesión persistente y cierre de sesión.
- [ ] **Fase 3 · Catálogo de adopción:** datos en Firestore, listado con filtros, detalle de animal y caché en Room.
- [ ] **Fase 4 · Mapa:** protectoras en el mapa, permiso de ubicación, distancia y "Cómo llegar".
- [ ] **Fase 5 · Solicitudes y visitas:** cuestionario con borrador, fotos del hogar, reserva de visitas y perfil.
- [ ] **Fase 6 · Tienda y notificaciones:** catálogo, detalle, favoritos, aviso de stock, workers y ajustes.
- [ ] **Fase 7 · Acabado:** diseño adaptativo en tablet, QR de la visita, pruebas y documentación.

## ▶️ Cómo ejecutar el proyecto

**Requisitos:** Android Studio [versión], JDK 17, dispositivo o emulador con Android [versión mínima] o superior y Google Play Services (necesario para el mapa).

1. Clona el repositorio:
   ```bash
   git clone https://github.com/[usuario]/[repositorio].git
   ```
2. Ábrelo con Android Studio y espera a que termine la sincronización de Gradle.
3. Configura las claves privadas (ver siguiente apartado).
4. Ejecuta la app en un emulador o en un móvil real.

### 🔑 Configuración de claves

Por seguridad, este repositorio **no incluye claves privadas**. Para compilar necesitas:

- **Firebase:** el archivo `google-services.json` dentro de la carpeta `app/`. Pídelo al equipo.
- **Google Maps:** añade esta línea al archivo `local.properties` de la raíz del proyecto:
  ```properties
  MAPS_API_KEY=tu_clave_aqui
  ```

## 🤝 Cómo contribuir

Antes de empezar a programar, lee las normas del equipo en [CONTRIBUTING.md](CONTRIBUTING.md).

## 📄 Documentación

La memoria de la práctica está disponible en [docs/](docs/).
