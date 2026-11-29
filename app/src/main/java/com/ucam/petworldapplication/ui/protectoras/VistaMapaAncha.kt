package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.componentes.ConfiguracionMapa
import org.maplibre.spatialk.geojson.Position

/**
 * Vista de dos paneles adaptativa para pantallas anchas (tablet o móvil en horizontal).
 */
@Composable
fun VistaMapaAncha(
    protectoras: List<Protectora>,
    seleccionada: Protectora?,
    distancias: Map<String, Float>,
    permisoUbicacionConcedido: Boolean,
    alSeleccionar: (Protectora?) -> Unit,
    alVerAnimales: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        // Panel izquierdo: Lista de protectoras
        LazyColumn(
            modifier = Modifier
                .weight(ConfiguracionMapa.PESO_PANEL_LISTA)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.mapa_titulo_protectoras),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(protectoras, key = { it.id }) { protectora ->
                val esSeleccionada = seleccionada?.id == protectora.id
                val distancia = distancias[protectora.id]
                Card(
                    onClick = {
                        alSeleccionar(if (esSeleccionada) null else protectora)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (esSeleccionada) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (esSeleccionada) 4.dp else 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = protectora.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (esSeleccionada) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (distancia != null) {
                            Text(
                                text = stringResource(R.string.mapa_distancia_formato, distancia),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (protectora.direccion.isNotBlank()) {
                            Text(
                                text = protectora.direccion,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (esSeleccionada) {
                            TarjetaDetalleProtectora(
                                protectora = protectora,
                                alVerAnimales = alVerAnimales,
                                distanciaKm = distancia,
                                permisoUbicacionConcedido = permisoUbicacionConcedido,
                                alCerrar = { alSeleccionar(null) },
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Panel derecho: Mapa centrado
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

        ContenidoMapaProtectoras(
            modifier = Modifier
                .weight(ConfiguracionMapa.PESO_PANEL_MAPA)
                .fillMaxHeight(),
            protectoras = protectoras,
            idSeleccionado = seleccionada?.id,
            posicionInicial = posicionInicial,
            zoomInicial = zoomInicial,
            alSeleccionar = alSeleccionar
        )
    }
}
