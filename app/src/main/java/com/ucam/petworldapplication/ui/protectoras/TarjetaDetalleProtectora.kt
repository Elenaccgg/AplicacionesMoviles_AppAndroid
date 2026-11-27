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
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.datos.modelo.Protectora

/**
 * Tarjeta con la información detallada de contacto de una protectora seleccionada.
 */
@Composable
fun TarjetaDetalleProtectora(
    protectora: Protectora,
    alVerAnimales: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier,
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
                        Text("Cerrar")
                    }
                }
            }

            if (protectora.direccion.isNotBlank()) {
                Text(
                    text = protectora.direccion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (protectora.telefono.isNotBlank() || protectora.email.isNotBlank()) {
                Text(
                    text = "Contacto: ${protectora.telefono} · ${protectora.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (protectora.horario.isNotBlank()) {
                Text(
                    text = "Horario: ${protectora.horario}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { alVerAnimales(protectora.id) },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text("Ver animales en adopción")
            }
        }
    }
}
