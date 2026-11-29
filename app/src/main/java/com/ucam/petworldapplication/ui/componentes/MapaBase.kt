package com.ucam.petworldapplication.ui.componentes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.RenderOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.MaplibreComposable
import org.maplibre.spatialk.geojson.Position

/**
 * Componente de mapa base con estilo Liberty de OpenFreeMap
 * y una capa superior flotante para botones y acciones de la pantalla.
 * Acepta un bloque [contenido] para dibujar capas, marcadores y elementos de MapLibre Compose.
 */
@Composable
fun MapaBase(
    modifier: Modifier = Modifier,
    posicionInicial: Position = ConfiguracionMapa.POSICION_POR_DEFECTO,
    zoomInicial: Double = ConfiguracionMapa.ZOOM_POR_DEFECTO,
    acciones: @Composable ColumnScope.() -> Unit = {},
    contenido: @Composable @MaplibreComposable () -> Unit = {}
) {
    val estadoCamara = rememberCameraState(
        firstPosition = CameraPosition(
            target = posicionInicial,
            zoom = zoomInicial
        )
    )

    LaunchedEffect(posicionInicial, zoomInicial) {
        estadoCamara.animateTo(
            finalPosition = CameraPosition(
                target = posicionInicial,
                zoom = zoomInicial
            )
        )
    }

    val opcionesMapa = remember {
        MapOptions(
            renderOptions = RenderOptions(
                renderMode = RenderOptions.RenderMode.TextureView
            )
        )
    }

    var anchoContenedor by remember { mutableIntStateOf(0) }
    var altoContenedor by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { tamano ->
                anchoContenedor = tamano.width
                altoContenedor = tamano.height
            }
    ) {
        // Al cambiar las dimensiones del contenedor (ej. rotación), key recalcula la vista nativa de MapLibre
        key(anchoContenedor, altoContenedor) {
            MaplibreMap(
                modifier = Modifier.fillMaxSize(),
                baseStyle = BaseStyle.Uri(ConfiguracionMapa.URL_ESTILO_LIBERTY),
                cameraState = estadoCamara,
                options = opcionesMapa,
                content = contenido
            )
        }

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
