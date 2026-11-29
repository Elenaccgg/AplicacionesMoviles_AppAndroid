package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Protectora

/**
 * Tarjeta con la información detallada de contacto de una protectora seleccionada.
 */
@Composable
fun TarjetaDetalleProtectora(
    protectora: Protectora,
    alVerAnimales: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier,
    distanciaKm: Float? = null,
    permisoUbicacionConcedido: Boolean = false,
    alCerrar: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = protectora.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (alCerrar != null) {
                    TextButton(onClick = alCerrar) {
                        Text(stringResource(R.string.mapa_boton_cerrar))
                    }
                }
            }

            if (distanciaKm != null) {
                Text(
                    text = stringResource(R.string.mapa_distancia_formato, distanciaKm),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else if (!permisoUbicacionConcedido) {
                Text(
                    text = stringResource(R.string.mapa_aviso_permiso_ubicacion),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (protectora.direccion.isNotBlank()) {
                Text(
                    text = protectora.direccion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val textoContacto = when {
                protectora.telefono.isNotBlank() && protectora.email.isNotBlank() ->
                    stringResource(R.string.mapa_contacto_formato, protectora.telefono, protectora.email)
                protectora.telefono.isNotBlank() ->
                    stringResource(R.string.mapa_contacto_un_dato_formato, protectora.telefono)
                protectora.email.isNotBlank() ->
                    stringResource(R.string.mapa_contacto_un_dato_formato, protectora.email)
                else -> ""
            }

            if (textoContacto.isNotBlank()) {
                Text(
                    text = textoContacto,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (protectora.horario.isNotBlank()) {
                Text(
                    text = stringResource(R.string.mapa_horario_formato, protectora.horario),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { alVerAnimales(protectora.id) },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text(stringResource(R.string.mapa_boton_ver_animales))
            }
        }
    }
}
