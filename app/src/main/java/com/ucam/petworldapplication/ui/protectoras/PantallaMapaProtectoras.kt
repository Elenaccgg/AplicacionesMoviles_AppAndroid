package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.ui.componentes.MapaBase
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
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

    // Colores adaptados al tema actual de Material 3 (Claro / Oscuro)
    val colorMarcador = MaterialTheme.colorScheme.primary
    val colorBordeMarcador = MaterialTheme.colorScheme.surface

    MapaBase(
        modifier = modifier,
        acciones = {
            Button(onClick = { alPulsarProtectora("protectora-01") }) {
                Text("Ver animales de una protectora")
            }
        },
        content = {
            val datosGeoJson = remember(estado.protectoras) {
                GeoJsonData.Features(
                    FeatureCollection(
                        features = estado.protectoras.map { protectora ->
                            Feature(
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
            val fuenteGeoJson = rememberGeoJsonSource(data = datosGeoJson)

            // Capa de marcadores desacoplada y adaptada al tema de Material 3
            CircleLayer(
                id = "capa-protectoras",
                source = fuenteGeoJson,
                color = const(colorMarcador),
                radius = const(10.dp),
                strokeColor = const(colorBordeMarcador),
                strokeWidth = const(2.dp)
            )
        }
    )
}
