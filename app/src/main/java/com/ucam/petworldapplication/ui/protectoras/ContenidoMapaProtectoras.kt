package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.datos.modelo.Protectora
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
import org.maplibre.compose.util.MaplibreComposable
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position

@Composable
fun ContenidoMapaProtectoras(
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
        contenido = {
            CapaMarcadoresMapLibre(
                protectoras = protectoras,
                idSeleccionado = idSeleccionado,
                colorMarcador = colorMarcador,
                colorMarcadorSeleccionado = colorMarcadorSeleccionado,
                colorBordeMarcador = colorBordeMarcador,
                alSeleccionar = alSeleccionar
            )
        }
    )
}

@Composable
@MaplibreComposable
private fun CapaMarcadoresMapLibre(
    protectoras: List<Protectora>,
    idSeleccionado: String?,
    colorMarcador: Color,
    colorMarcadorSeleccionado: Color,
    colorBordeMarcador: Color,
    alSeleccionar: (Protectora?) -> Unit
) {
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
        id = "capa-protectoras-seleccionadas",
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
