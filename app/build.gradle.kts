plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services) // Lee google-services.json para conectar con Firebase
}

android {
    namespace = "com.ucam.petworldapplication"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.ucam.petworldapplication"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // Pruebas unitarias (F7-03): si una prueba llega a una clase de Android (Log, por ejemplo),
    // devuelve un valor vacío en lugar de fallar. Las pruebas no deben depender de esas clases
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    // Navegación adaptativa: barra inferior o rail lateral según el ancho de la ventana
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    // Lista y detalle a la vez en pantallas anchas (F7-01)
    implementation(libs.androidx.adaptive.layout)
    implementation(libs.androidx.adaptive.navigation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Estado: leer StateFlow de forma segura desde Compose
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Navegación con rutas tipadas
    implementation(libs.androidx.navigation.compose)

    // Inyección de dependencias con Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    testImplementation(libs.junit)
    // Pruebas unitarias de ViewModels con corrutinas y simulaciones (F7-03)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    // Para los ViewModels que leen la ruta con toRoute(): necesita un Bundle de Android real
    testImplementation(libs.robolectric)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Firebase: cuentas de usuario (Authentication) y base de datos en la nube (Firestore)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    // MapLibre Compose y SDK nativo de Android
    implementation(libs.maplibre.compose)
    implementation(libs.maplibre.compose.android)
    implementation(libs.google.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)

    // Pantalla de carga al abrir la app mientras se comprueba la sesión
    implementation(libs.androidx.core.splashscreen)

    // Preferencias del dispositivo (tema) guardadas en el móvil
    implementation(libs.androidx.datastore.preferences)

    // Carga de imágenes desde internet
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Base de datos local del móvil (Room): caché del catálogo, borradores y favoritos
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // WorkManager y notificaciones locales con Hilt (F6-07)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // Generación de códigos QR (F7-02)
    implementation(libs.zxing.core)
}