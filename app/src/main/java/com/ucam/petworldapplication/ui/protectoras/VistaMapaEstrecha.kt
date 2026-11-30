package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.componentes.ConfiguracionMapa
import org.maplibre.spatialk.geojson.Position

/**
 * Vista de panel único para pantallas estrechas (móvil en vertical).
 */
@Composable
fun VistaMapaEstrecha(
    protectoras: List<Protectora>,
    seleccionada: Protectora?,
    distanciaSeleccionada: Float?,
    permisoUbicacionConcedido: Boolean,
    alSeleccionar: (Protectora?) -> Unit,
    alVerAnimales: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val posicionInicial = if (seleccionada != null) {
        Position(longitude = seleccionada.longitud, latitude = seleccionada.latitud)
    } else {
        ConfiguracionMapa.POSICION_POR_DEFECTO
    }
    val zoomInicial = if (seleccionada != null) {
        ConfiguracionMapa.ZOOM_DETALLE_PROTECTORA
    } else {
        ConfiguracionMapa.ZOOM_POR_DEFECTO
    }

    Box(modifier = modifier.fillMaxSize()) {
        ContenidoMapaProtectoras(
            modifier = Modifier.fillMaxSize(),
            protectoras = protectoras,
            idSeleccionado = seleccionada?.id,
            posicionInicial = posicionInicial,
            zoomInicial = zoomInicial,
            alSeleccionar = alSeleccionar
        )

        // Tarjeta inferior desplegada al seleccionar una protectora en móvil
        if (seleccionada != null) {
            TarjetaDetalleProtectora(
                protectora = seleccionada,
                alVerAnimales = alVerAnimales,
                distanciaKm = distanciaSeleccionada,
                permisoUbicacionConcedido = permisoUbicacionConcedido,
                limitarAltura = true,
                alCerrar = { alSeleccionar(null) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp)
            )
        }
    }
}
