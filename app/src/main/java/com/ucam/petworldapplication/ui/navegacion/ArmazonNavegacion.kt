package com.ucam.petworldapplication.ui.navegacion

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
        rutasRelacionadas = listOf(RutaAjustes::class)
    )
}

/**
 * Armazón de la app: coloca la navegación principal y deja el resto del espacio al contenido.
 * Si [mostrarNavegacion] es false (login y registro), el contenido ocupa toda la pantalla.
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

    NavigationSuiteScaffold(
        modifier = modifier,
        layoutType = tipoNavegacion,
        navigationSuiteItems = {
            // Los mismos destinos, iconos y textos sirven para la barra y para el rail
            DestinoPrincipal.entries.forEach { destino ->
                item(
                    selected = destino.estaSeleccionado(destinoActual),
                    onClick = { alPulsarDestino(destino) },
                    icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                    label = { Text(stringResource(destino.etiqueta)) }
                )
            }
        }
    ) {
        contenido()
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