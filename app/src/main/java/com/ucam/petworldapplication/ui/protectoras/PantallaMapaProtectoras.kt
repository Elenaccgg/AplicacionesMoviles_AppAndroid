package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.componentes.ConfiguracionMapa
import com.ucam.petworldapplication.ui.componentes.MapaBase
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

@Composable
fun PantallaMapaProtectoras(
    idProtectora: String?,
    alPulsarProtectora: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaProtectorasViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Si la pantalla se abre indicando una protectora concreta, seleccionarla
    LaunchedEffect(idProtectora, estado.protectoras) {
        if (idProtectora != null && estado.protectoras.isNotEmpty()) {
            val encontrada = estado.protectoras.firstOrNull { it.id == idProtectora }
            if (encontrada != null) {
                viewModel.alSeleccionarProtectora(encontrada)
            }
        }
    }

    val esPantallaAncha = LocalConfiguration.current.screenWidthDp >= 600

    if (esPantallaAncha) {
        // Vista adaptativa de dos paneles (Tablet / Móvil horizontal)
        Row(modifier = modifier.fillMaxSize()) {
            // Panel izquierdo: Lista de protectoras
            LazyColumn(
                modifier = Modifier
                    .width(360.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Protectoras",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(estado.protectoras, key = { it.id }) { protectora ->
                    val seleccionada = estado.protectoraSeleccionada?.id == protectora.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Al pulsar en la tarjeta seleccionada, se deselecciona/cierra
                                viewModel.alSeleccionarProtectora(if (seleccionada) null else protectora)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (seleccionada) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (seleccionada) 4.dp else 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = protectora.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (seleccionada) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (protectora.direccion.isNotBlank()) {
                                Text(
                                    text = protectora.direccion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (seleccionada) {
                                TarjetaDetalleProtectora(
                                    protectora = protectora,
                                    alVerAnimales = alPulsarProtectora,
                                    alCerrar = { viewModel.alSeleccionarProtectora(null) },
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Panel derecho: Mapa centrado
            val seleccionada = estado.protectoraSeleccionada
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

            MapaProtectorasContenido(
                modifier = Modifier.weight(1f),
                protectoras = estado.protectoras,
                idSeleccionado = seleccionada?.id,
                posicionInicial = posicionInicial,
                zoomInicial = zoomInicial,
                alSeleccionar = { viewModel.alSeleccionarProtectora(it) }
            )
        }
    } else {
        // Vista de panel único (Móvil vertical)
        val seleccionada = estado.protectoraSeleccionada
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
            MapaProtectorasContenido(
                modifier = Modifier.fillMaxSize(),
                protectoras = estado.protectoras,
                idSeleccionado = seleccionada?.id,
                posicionInicial = posicionInicial,
                zoomInicial = zoomInicial,
                alSeleccionar = { viewModel.alSeleccionarProtectora(it) }
            )

            // Tarjeta inferior desplegada al seleccionar una protectora en móvil
            if (seleccionada != null) {
                TarjetaDetalleProtectora(
                    protectora = seleccionada,
                    alVerAnimales = alPulsarProtectora,
                    alCerrar = { viewModel.alSeleccionarProtectora(null) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MapaProtectorasContenido(
    protectoras: List<Protectora>,
    idSeleccionado: String?,
    posicionInicial: Position,
    zoomInicial: Double,
    alSeleccionar: (Protectora?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorMarcador = MaterialTheme.colorScheme.primary
    val colorMarcadorSeleccionado = MaterialTheme.colorScheme.tertiary
    val colorBordeMarcador = MaterialTheme.colorScheme.surface

    MapaBase(
        modifier = modifier,
        posicionInicial = posicionInicial,
        zoomInicial = zoomInicial,
        content = {
            // 1. Capa de marcadores normales (no seleccionados)
            val datosNormales = remember(protectoras, idSeleccionado) {
                val normales = protectoras.filter { it.id != idSeleccionado }
                GeoJsonData.Features(
                    FeatureCollection(
                        features = normales.map { protectora ->
                            Feature<Point, JsonObject?>(
                                geometry = Point(
                                    Position(
                                        longitude = protectora.longitud,
                                        latitude = protectora.latitud
                                    )
                                ),
                                properties = buildJsonObject {
                                    put("idProtectora", protectora.id)
                                    put("nombre", protectora.nombre)
                                }
                            )
                        }
                    )
                )
            }
            val fuenteNormales = rememberGeoJsonSource(data = datosNormales)

            CircleLayer(
                id = "capa-protectoras-normales",
                source = fuenteNormales,
                color = const(colorMarcador),
                radius = const(10.dp),
                strokeColor = const(colorBordeMarcador),
                strokeWidth = const(2.dp),
                onClick = { features ->
                    val id = features.firstOrNull()?.properties?.get("idProtectora")?.jsonPrimitive?.content
                    if (id != null) {
                        val encontrada = protectoras.firstOrNull { it.id == id }
                        if (encontrada != null) {
                            alSeleccionar(encontrada)
                            ClickResult.Consume
                        } else ClickResult.Pass
                    } else ClickResult.Pass
                }
            )

            // 2. Capa de marcador seleccionado (resaltado con mayor tamaño y color terciario)
            val datosSeleccionada = remember(protectoras, idSeleccionado) {
                val seleccionada = protectoras.firstOrNull { it.id == idSeleccionado }
                val lista = if (seleccionada != null) listOf(seleccionada) else emptyList()
                GeoJsonData.Features(
                    FeatureCollection(
                        features = lista.map { protectora ->
                            Feature<Point, JsonObject?>(
                                geometry = Point(
                                    Position(
                                        longitude = protectora.longitud,
                                        latitude = protectora.latitud
                                    )
                                ),
                                properties = buildJsonObject {
                                    put("idProtectora", protectora.id)
                                    put("nombre", protectora.nombre)
                                }
                            )
                        }
                    )
                )
            }
            val fuenteSeleccionada = rememberGeoJsonSource(data = datosSeleccionada)

            CircleLayer(
                id = "capa-protectora-seleccionada",
                source = fuenteSeleccionada,
                color = const(colorMarcadorSeleccionado),
                radius = const(15.dp),
                strokeColor = const(colorBordeMarcador),
                strokeWidth = const(3.dp),
                onClick = { features ->
                    val id = features.firstOrNull()?.properties?.get("idProtectora")?.jsonPrimitive?.content
                    if (id != null && id == idSeleccionado) {
                        alSeleccionar(null) // Re-click deselecciona / cierra
                        ClickResult.Consume
                    } else ClickResult.Pass
                }
            )
        }
    )
}
