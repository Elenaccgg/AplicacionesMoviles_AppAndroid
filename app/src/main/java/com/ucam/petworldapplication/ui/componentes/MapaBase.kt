package com.ucam.petworldapplication.ui.componentes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.datos.modelo.Protectora
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.RenderOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

/**
 * Componente de mapa base con estilo Liberty de OpenFreeMap
 * y una capa superior flotante para botones y acciones de la pantalla.
 */
@Composable
fun MapaBase(
    modifier: Modifier = Modifier,
    protectoras: List<Protectora> = emptyList(),
    posicionInicial: Position = ConfiguracionMapa.POSICION_POR_DEFECTO,
    zoomInicial: Double = ConfiguracionMapa.ZOOM_POR_DEFECTO,
    acciones: @Composable ColumnScope.() -> Unit = {}
) {
    val estadoCamara = rememberCameraState(
        firstPosition = CameraPosition(
            target = posicionInicial,
            zoom = zoomInicial
        )
    )

    // Usar TextureView en lugar de SurfaceView para integrarse correctamente en la jerarquía de Compose al cambiar de pestaña
    val opcionesMapa = remember {
        MapOptions(
            renderOptions = RenderOptions(
                renderMode = RenderOptions.RenderMode.TextureView
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            baseStyle = BaseStyle.Uri(ConfiguracionMapa.URL_ESTILO_LIBERTY),
            cameraState = estadoCamara,
            options = opcionesMapa
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            acciones()
        }
    }
}
