package com.ucam.petworldapplication

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.datos.preferencias.PreferenciaTema
import com.ucam.petworldapplication.datos.preferencias.esOscuro
import com.ucam.petworldapplication.ui.navegacion.EstadoSesion
import com.ucam.petworldapplication.ui.navegacion.NavegacionApp
import com.ucam.petworldapplication.ui.navegacion.SesionViewModel
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tema.TemaViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Se crea en la Activity (no dentro de NavegacionApp) porque también lo usa la Splash Screen
    private val sesionViewModel: SesionViewModel by viewModels()

    // El tema hace falta desde el principio y en toda la app, como la sesión
    private val temaViewModel: TemaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        // La Splash se mantiene mientras no se sepa si hay sesión ni qué tema hay guardado.
        // Asi nunca se ve el login un instante antes de ir a Inicio, ni la app
        // en claro un instante antes de pasar a oscuro
        splash.setKeepOnScreenCondition {
            sesionViewModel.estadoSesion.value == EstadoSesion.Comprobando ||
                    temaViewModel.tema.value == null
        }

        enableEdgeToEdge()
        setContent {
            // La eleccion del usuario manda; si no ha elegido (o aún no se sabe), el móvil
            val tema by temaViewModel.tema.collectAsStateWithLifecycle()
            val modoOscuro = (tema ?: PreferenciaTema.SISTEMA).esOscuro(isSystemInDarkTheme())

            // Los iconos de la barra de arriba (hora, batería) siguen al tema de la app
            // y no al del movil, para que no queden oscuros sobre fondo oscuro
            LaunchedEffect(modoOscuro) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { modoOscuro },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { modoOscuro }
                )
            }

            PetWorldApplicationTheme(darkTheme = modoOscuro) {
                val estadoSesion by sesionViewModel.estadoSesion.collectAsStateWithLifecycle()

                // Mientras se comprueba la sesion no se dibuja la navegacion:
                // asi no aparece el login un instante si ya había sesion
                if (estadoSesion != EstadoSesion.Comprobando) {
                    NavegacionApp(
                        haySesion = estadoSesion == EstadoSesion.Iniciada,
                        alCerrarSesion = sesionViewModel::cerrarSesion
                    )
                }
            }
        }
    }
}