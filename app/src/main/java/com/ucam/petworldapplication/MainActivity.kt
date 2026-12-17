package com.ucam.petworldapplication

import android.content.Context
import android.content.Intent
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    // true si la app se ha abierto desde un aviso de solicitud (F6-09) o visita (F6-10)
    private var abrirMisSolicitudes by mutableStateOf(false)
    private var abrirMisVisitas by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Solo la primera vez: si se gira la pantalla, no se vuelven a abrir las pantallas iniciales
        if (savedInstanceState == null) {
            abrirMisSolicitudes = intent.abreMisSolicitudes()
            abrirMisVisitas = intent.abreMisVisitas()
        }

        // La Splash se mantiene mientras no se sepa si hay sesión ni qué tema hay guardado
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
                        alCerrarSesion = sesionViewModel::cerrarSesion,
                        abrirMisSolicitudes = abrirMisSolicitudes,
                        alAbrirMisSolicitudes = { abrirMisSolicitudes = false },
                        abrirMisVisitas = abrirMisVisitas,
                        alAbrirMisVisitas = { abrirMisVisitas = false }
                    )
                }
            }
        }
    }

    // Si la app ya estaba abierta y se pulsa un aviso, llega aquí en vez de a onCreate
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.abreMisSolicitudes()) abrirMisSolicitudes = true
        if (intent.abreMisVisitas()) abrirMisVisitas = true
    }

    private fun Intent.abreMisSolicitudes(): Boolean =
        getStringExtra(EXTRA_DESTINO) == DESTINO_MIS_SOLICITUDES

    private fun Intent.abreMisVisitas(): Boolean =
        getStringExtra(EXTRA_DESTINO) == DESTINO_MIS_VISITAS

    companion object {
        private const val EXTRA_DESTINO = "destino"
        private const val DESTINO_MIS_SOLICITUDES = "mis_solicitudes"
        private const val DESTINO_MIS_VISITAS = "mis_visitas"

        /** Intent que abre la app en «Mis solicitudes». Lo usa el aviso de estado (F6-09). */
        fun intentMisSolicitudes(contexto: Context): Intent =
            Intent(contexto, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra(EXTRA_DESTINO, DESTINO_MIS_SOLICITUDES)
            }

        /** Intent que abre la app en «Mis visitas». Lo usa el recordatorio de visita (F6-10). */
        fun intentMisVisitas(contexto: Context): Intent =
            Intent(contexto, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra(EXTRA_DESTINO, DESTINO_MIS_VISITAS)
            }
    }
}
