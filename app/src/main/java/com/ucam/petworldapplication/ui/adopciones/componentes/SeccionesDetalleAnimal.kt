package com.ucam.petworldapplication.ui.adopciones.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.componentes.BotonPrincipal
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.componentes.textoEdad

/** Información principal: Nombre, raza, estado de disponibilidad y etiquetas con datos clave (especie, edad, tamaño, sexo). */
@Composable
fun InfoPrincipalAnimal(animal: Animal, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = animal.nombre,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f, fill = false)
            )

            if (!animal.disponible) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detalle_animal_no_disponible),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (animal.raza.isNotBlank()) {
            Text(
                text = animal.raza,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            EtiquetaInformativa(texto = stringResource(animal.especie.etiqueta()))
            EtiquetaInformativa(texto = textoEdad(animal.edadMeses))
            EtiquetaInformativa(texto = stringResource(animal.tamano.etiqueta()))
            EtiquetaInformativa(texto = stringResource(animal.sexo.etiqueta()))
        }
    }
}

/** Etiquetas estáticas informativas (sin onClick) para que TalkBack las lea como texto y no como botones. */
@Composable
private fun EtiquetaInformativa(texto: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/** Secciones detalladas de Descripción ("Sobre mí"), Carácter y Estado de Salud. */
@Composable
fun SeccionesDetalle(animal: Animal, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (animal.descripcion.isNotBlank()) {
            BloqueDetalle(
                titulo = stringResource(R.string.detalle_animal_seccion_descripcion),
                texto = animal.descripcion
            )
        }

        if (animal.caracter.isNotBlank()) {
            BloqueDetalle(
                titulo = stringResource(R.string.detalle_animal_seccion_caracter),
                texto = animal.caracter
            )
        }

        if (animal.estadoSalud.isNotBlank()) {
            BloqueDetalle(
                titulo = stringResource(R.string.detalle_animal_seccion_salud),
                texto = animal.estadoSalud
            )
        }
    }
}

@Composable
private fun BloqueDetalle(titulo: String, texto: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Tarjeta con la información de la protectora responsable y botón para centrar en el mapa. */
@Composable
fun TarjetaProtectoraDetalle(
    protectora: Protectora,
    alVerProtectora: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.detalle_animal_seccion_protectora),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = protectora.nombre,
                    style = MaterialTheme.typography.titleMedium
                )
                if (protectora.direccion.isNotBlank()) {
                    Text(
                        text = protectora.direccion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = { alVerProtectora(protectora.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mapa),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.detalle_animal_boton_mapa))
            }
        }
    }
}

/** Acciones principales: "Solicitar adopción" y "Reservar visita". */
@Composable
fun AccionesAdopcion(
    animal: Animal,
    alSolicitarAdopcion: (String) -> Unit,
    alReservarVisita: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (animal.disponible) {
            BotonPrincipal(
                texto = stringResource(R.string.detalle_animal_boton_solicitar),
                alPulsar = { alSolicitarAdopcion(animal.id) },
                icono = R.drawable.ic_solicitudes
            )

            BotonSecundarioTonal(
                texto = stringResource(R.string.detalle_animal_boton_visita),
                alPulsar = { alReservarVisita(animal.id) },
                icono = R.drawable.ic_visitas
            )
        }
    }
}

@Composable
private fun BotonSecundarioTonal(
    texto: String,
    alPulsar: () -> Unit,
    @DrawableRes icono: Int? = null,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = alPulsar,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    ) {
        if (icono != null) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        }
        Text(text = texto)
    }
}
