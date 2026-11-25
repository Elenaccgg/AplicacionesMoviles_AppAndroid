package com.ucam.petworldapplication.ui.navegacion

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.ucam.petworldapplication.R
import kotlin.reflect.KClass

/**
 * Destinos que aparecen en la barra de navegación principal.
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

@Composable
fun BarraNavegacion(
    destinoActual: NavDestination?,
    alPulsarDestino: (DestinoPrincipal) -> Unit
) {
    NavigationBar {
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

/** La pestaña se marca si la pantalla actual es la suya o una de sus rutas relacionadas. */
private fun DestinoPrincipal.estaSeleccionado(destinoActual: NavDestination?): Boolean {
    val rutas = listOf(ruta::class) + rutasRelacionadas
    return destinoActual?.hierarchy?.any { destino ->
        rutas.any { destino.hasRoute(it) }
    } == true
}