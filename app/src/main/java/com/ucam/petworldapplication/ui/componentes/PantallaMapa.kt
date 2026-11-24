package com.ucam.petworldapplication.ui.componentes


import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ucam.petworldapplication.ui.protectoras.ConfiguracionMapa
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.spatialk.geojson.Position

/**
 * Pantalla mapa
 */
@Composable
fun PantallaMapa(
    modifier: Modifier = Modifier,
    posicionInicial: Position = ConfiguracionMapa.POSICION_POR_DEFECTO,
    zoomInicial: Double = ConfiguracionMapa.ZOOM_POR_DEFECTO,
    titulo: String,
    detalles: String? = null,
    acciones: @Composable ColumnScope.() -> Unit = {}
) {
    val estadoCamara = rememberCameraState(
        firstPosition = CameraPosition(
            target = posicionInicial,
            zoom = zoomInicial
        )
    )

    MaplibreMap(
        modifier = modifier.fillMaxSize(),
        baseStyle = BaseStyle.Uri(ConfiguracionMapa.URL_ESTILO_LIBERTY),
        cameraState = estadoCamara
    )
}