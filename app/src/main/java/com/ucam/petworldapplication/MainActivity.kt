package com.ucam.petworldapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.ui.navegacion.EstadoSesion
import com.ucam.petworldapplication.ui.navegacion.NavegacionApp
import com.ucam.petworldapplication.ui.navegacion.SesionViewModel
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Se crea en la Activity (y no dentro de NavegacionApp) porque la
    // pantalla de carga del paso 5 también necesitará consultarlo
    private val sesionViewModel: SesionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        // La Splash se mantiene mientras no se sepa si hay sesión,
        // así nunca se ve el login un instante antes de ir a Inicio
        splash.setKeepOnScreenCondition {
            sesionViewModel.estadoSesion.value == EstadoSesion.Comprobando
        }

        enableEdgeToEdge()
        setContent {
            PetWorldApplicationTheme {
                val estadoSesion by sesionViewModel.estadoSesion.collectAsStateWithLifecycle()

                // Mientras se comprueba la sesión no se dibuja la navegación:
                // así no aparece el login un instante si ya había sesión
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