package com.ucam.petworldapplication.ui.tienda.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.componentes.BotonPrincipal
import com.ucam.petworldapplication.ui.componentes.IconoFavorito
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.tienda.formatearPrecio

/**
 * Nombre, precio y disponibilidad del producto.
 * Si está agotado se ve una etiqueta "Agotado" y un aviso en los colores de error del tema.
 */
@Composable
fun InfoPrincipalProducto(producto: Producto, modifier: Modifier = Modifier) {
    // <= 0 y no == 0, igual que en TarjetaProducto: un stock negativo también es agotado
    val agotado = producto.stock <= 0

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f, fill = false)
            )
            EtiquetaDisponibilidad(agotado = agotado)
        }

        Text(
            text = formatearPrecio(producto.precio),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Aviso grande solo si está agotado: así se distingue claramente
        if (agotado) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.detalle_producto_aviso_agotado),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

/** Etiqueta pequeña con "Disponible" o "Agotado" (reutiliza los textos de la Tienda). */
@Composable
private fun EtiquetaDisponibilidad(agotado: Boolean) {
    Surface(
        color = if (agotado) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (agotado) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = stringResource(if (agotado) R.string.tienda_agotado else R.string.tienda_disponible),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

/**
 * Bloques de "Descripción" y "Características".
 * El modelo Producto no tiene un campo de características, así que se montan
 * con los datos que sí tiene: categoría, tipo de animal y unidades disponibles.
 */
@Composable
fun SeccionesDetalleProducto(producto: Producto, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (producto.descripcion.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TituloSeccion(stringResource(R.string.detalle_producto_seccion_descripcion))
                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TituloSeccion(stringResource(R.string.detalle_producto_seccion_caracteristicas))

            FilaCaracteristica(
                etiqueta = stringResource(R.string.detalle_producto_categoria),
                valor = stringResource(producto.categoria.etiqueta())
            )

            // tipoAnimal es null cuando el producto sirve para cualquier animal
            FilaCaracteristica(
                etiqueta = stringResource(R.string.detalle_producto_tipo_animal),
                valor = producto.tipoAnimal?.let { stringResource(it.etiqueta()) }
                    ?: stringResource(R.string.detalle_producto_para_todos)
            )

            FilaCaracteristica(
                etiqueta = stringResource(R.string.detalle_producto_stock),
                valor = if (producto.stock <= 0) {
                    stringResource(R.string.tienda_agotado)
                } else {
                    pluralStringResource(
                        R.plurals.detalle_producto_unidades,
                        producto.stock,
                        producto.stock
                    )
                }
            )
        }
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { heading() }
    )
}

/** Una fila "etiqueta ...... valor", por ejemplo "Categoría ...... Juguetes". */
@Composable
private fun FilaCaracteristica(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Botones de acción del producto:
 * - Botón de favorito (F6-06).
 * - Botón "Avísame cuando haya stock" / "Te avisaremos cuando haya stock", solo si está agotado (F6-08).
 */
@Composable
fun AccionesProducto(
    producto: Producto,
    suscritoAvisoStock: Boolean = false,
    alAlternarAvisoStock: () -> Unit = {},
    esFavorito: Boolean = false,
    alCambiarFavorito: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val agotado = producto.stock <= 0

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BotonFavorito(esFavorito = esFavorito, alCambiarFavorito = alCambiarFavorito)

        if (agotado) {
            if (suscritoAvisoStock) {
                OutlinedButton(
                    onClick = alAlternarAvisoStock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    // Decoración: el texto ya dice que está activado
                    Icon(
                        painter = painterResource(R.drawable.ic_hecho),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.producto_boton_suscrito_stock))
                }
            } else {
                BotonPrincipal(
                    texto = stringResource(R.string.producto_boton_avisar_stock),
                    alPulsar = alAlternarAvisoStock,
                    icono = R.drawable.ic_aviso
                )
            }
        }
    }
}

/**
 * Botón para marcar o desmarcar el producto como favorito.
 * El corazón va relleno si es favorito y solo con el borde si no lo es.
 * TalkBack lee el texto del botón y además su estado ("En tus favoritos" o no).
 */
@Composable
private fun BotonFavorito(esFavorito: Boolean, alCambiarFavorito: (Boolean) -> Unit) {
    val estadoTalkBack = stringResource(
        if (esFavorito) R.string.favoritos_estado_marcado else R.string.favoritos_estado_no_marcado
    )

    // Tonal (relleno suave) para que tenga más presencia que un botón con solo borde (F7-12)
    FilledTonalButton(
        // Se pasa el valor nuevo: lo contrario de lo que hay ahora
        onClick = { alCambiarFavorito(!esFavorito) },
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .semantics { stateDescription = estadoTalkBack }
    ) {
        // El corazón «late» al marcarlo.
        // contentDescription null porque el texto del botón ya dice lo que hace: si no, TalkBack lo leería dos veces
        IconoFavorito(esFavorito = esFavorito, contentDescription = null)
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(
            text = stringResource(
                if (esFavorito) R.string.favoritos_quitar else R.string.favoritos_anadir
            )
        )
    }
}
