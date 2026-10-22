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

/** Destinos que aparecen en la barra de navegación principal. */
enum class DestinoPrincipal(
    val ruta: Any,
    @StringRes val etiqueta: Int,
    @DrawableRes val icono: Int
) {
    INICIO(RutaInicio, R.string.destino_inicio, R.drawable.ic_inicio),
    ADOPCIONES(RutaAdopciones, R.string.destino_adopciones, R.drawable.ic_adopciones),
    TIENDA(RutaTienda, R.string.destino_tienda, R.drawable.ic_tienda),
    PERFIL(RutaPerfil, R.string.destino_perfil, R.drawable.ic_perfil)
}

@Composable
fun BarraNavegacion(
    destinoActual: NavDestination?,
    alPulsarDestino: (DestinoPrincipal) -> Unit
) {
    NavigationBar {
        DestinoPrincipal.entries.forEach { destino ->
            val seleccionado =
                destinoActual?.hierarchy?.any { it.hasRoute(destino.ruta::class) } == true
            NavigationBarItem(
                selected = seleccionado,
                onClick = { alPulsarDestino(destino) },
                icon = { Icon(painterResource(destino.icono), contentDescription = null) },
                label = { Text(stringResource(destino.etiqueta)) }
            )
        }
    }
}

