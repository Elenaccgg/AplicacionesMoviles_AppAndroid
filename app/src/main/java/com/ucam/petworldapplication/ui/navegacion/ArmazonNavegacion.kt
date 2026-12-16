package com.ucam.petworldapplication.ui.navegacion

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.window.core.layout.WindowSizeClass
import com.ucam.petworldapplication.R
import kotlin.reflect.KClass

/**
 * Destinos que aparecen en la navegación principal.
 * [rutasRelacionadas] son las pantallas a las que se llega desde esa pestaña:
 * mientras se está en ellas, la pestaña sigue marcada.
 */
enum class DestinoPrincipal(
    val ruta: Any,
    @param:StringRes val etiqueta: Int,
    @param:DrawableRes val icono: Int,
    val rutasRelacionadas: List<KClass<*>> = emptyList()
) {
    INICIO(RutaInicio, R.string.destino_inicio, R.drawable.ic_inicio),
    ADOPCIONES(
        RutaMapaProtectoras(), R.string.destino_adopciones, R.drawable.ic_adopciones,
        rutasRelacionadas = listOf(
            RutaAnimalesProtectora::class,
            RutaDetalleAnimal::class,
            RutaSolicitudAdopcion::class,
            RutaReservarVisita::class
        )
    ),
    TIENDA(
        RutaTienda, R.string.destino_tienda, R.drawable.ic_tienda,
        rutasRelacionadas = listOf(RutaDetalleProducto::class)
    ),
    PERFIL(
        RutaPerfil, R.string.destino_perfil, R.drawable.ic_perfil,
        rutasRelacionadas = listOf(
            RutaAjustes::class,
            RutaMisSolicitudes::class,
            RutaMisVisitas::class,
            RutaMisFavoritos::class
        )
    )
}

/**
 * Armazón de la app: coloca la navegación principal y deja el resto del espacio al contenido.
 * Si [mostrarNavegacion] es false (login y registro), el contenido ocupa toda la pantalla.
 *
 * El contenido está siempre en el mismo sitio del árbol (Row → Column → Box): al girar la
 * pantalla o cambiar el tamaño de la ventana solo aparece o desaparece la barra o el rail,
 * y la pantalla actual no se vuelve a crear.
 */
@Composable
fun ArmazonNavegacion(
    destinoActual: NavDestination?,
    mostrarNavegacion: Boolean,
    alPulsarDestino: (DestinoPrincipal) -> Unit,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    val tipoNavegacion =
        if (mostrarNavegacion) calcularTipoNavegacion() else NavigationSuiteType.None

    // Surface y no solo un fondo: además del color, da a los textos el color del tema
    // (onBackground). Así ninguna pantalla sin Scaffold, como Ajustes, saca el texto en negro
    // en tema oscuro
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (tipoNavegacion == NavigationSuiteType.NavigationRail) {
                RailNavegacion(destinoActual, alPulsarDestino)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    contenido()
                }
                if (tipoNavegacion == NavigationSuiteType.NavigationBar) {
                    BarraInferiorNavegacion(destinoActual, alPulsarDestino)
                }
            }
        }
    }
}

/**
 * Rail lateral para pantallas anchas. Los destinos van centrados en vertical, con aire entre
 * ellos, para que en una tablet no queden apiñados arriba. Usa el mismo color de superficie
 * que la barra inferior, un tono por encima del fondo.
 */
@Composable
private fun RailNavegacion(
    destinoActual: NavDestination?,
    alPulsarDestino: (DestinoPrincipal) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DestinoPrincipal.entries.forEach { destino ->
                NavigationRailItem(
                    selected = destino.estaSeleccionado(destinoActual),
                    onClick = { alPulsarDestino(destino) },
                    icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                    label = { Text(stringResource(destino.etiqueta)) }
                )
            }
        }
    }
}

/** Barra inferior para ventanas estrechas (móvil en vertical). */
@Composable
private fun BarraInferiorNavegacion(
    destinoActual: NavDestination?,
    alPulsarDestino: (DestinoPrincipal) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        DestinoPrincipal.entries.forEach { destino ->
            NavigationBarItem(
                selected = destino.estaSeleccionado(destinoActual),
                onClick = { alPulsarDestino(destino) },
                icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                label = { Text(stringResource(destino.etiqueta)) }
            )
        }
    }
}

/**
 * Barra inferior en ventanas estrechas y rail lateral desde 600 dp de ancho
 * (tablet o móvil en horizontal). Se decide solo por el ancho porque, por defecto,
 * el móvil en horizontal mostraría la barra al tener poca altura.
 */
@Composable
private fun calcularTipoNavegacion(): NavigationSuiteType {
    val claseVentana = currentWindowAdaptiveInfo().windowSizeClass
    return if (claseVentana.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteType.NavigationBar
    }
}

/** La pestaña se marca si la pantalla actual es la suya o una de sus rutas relacionadas. */
private fun DestinoPrincipal.estaSeleccionado(destinoActual: NavDestination?): Boolean {
    val rutas = listOf(ruta::class) + rutasRelacionadas
    return destinoActual?.hierarchy?.any { destino ->
        rutas.any { destino.hasRoute(it) }
    } == true
}