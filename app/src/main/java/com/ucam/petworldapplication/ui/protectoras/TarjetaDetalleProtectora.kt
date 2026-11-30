package com.ucam.petworldapplication.ui.protectoras

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    limitarAltura: Boolean = false,
    alCerrar: (() -> Unit)? = null
) {
    val contexto = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (limitarAltura) Modifier.heightIn(max = 320.dp) else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .then(if (limitarAltura) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

            // Acciones rápidas externas: Cómo llegar y Llamar
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { abrirComoLlegar(contexto, protectora) },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.mapa_boton_como_llegar))
                }

                if (protectora.telefono.isNotBlank()) {
                    OutlinedButton(
                        onClick = { abrirLlamada(contexto, protectora.telefono) },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(stringResource(R.string.mapa_boton_llamar))
                    }
                }
            }

            Button(
                onClick = { alVerAnimales(protectora.id) },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.mapa_boton_ver_animales))
            }
        }
    }
}

/** Lanza un Intent implícito de navegación (HTTPS) para abrir Google Maps en modo ruta directamente. */
private fun abrirComoLlegar(contexto: Context, protectora: Protectora) {
    val uriTexto = "https://www.google.com/maps/dir/?api=1&destination=${protectora.latitud},${protectora.longitud}"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriTexto))
    lanzarIntentSeguro(contexto, intent)
}

/** Lanza un Intent implícito de llamada (ACTION_DIAL) seguro con Uri.fromParts. */
private fun abrirLlamada(contexto: Context, telefono: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", telefono, null))
    lanzarIntentSeguro(contexto, intent)
}

/** Ejecuta un Intent de forma segura, mostrando un aviso si no existe ninguna aplicación de destino. */
private fun lanzarIntentSeguro(contexto: Context, intent: Intent) {
    try {
        contexto.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            contexto,
            contexto.getString(R.string.mapa_error_sin_app),
            Toast.LENGTH_SHORT
        ).show()
    }
}
