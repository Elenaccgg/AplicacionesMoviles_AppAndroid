package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Lo que se ve en el panel de detalle mientras no se ha elegido nada de la lista (F7-01).
 * Un icono en un círculo con el color del tema, rodeado de huellas, y un texto que
 * explica qué hacer. Solo aparece en pantallas anchas, con la lista al lado.
 */
@Composable
fun PanelSinSeleccion(
    @DrawableRes icono: Int,
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .widthIn(max = 360.dp)
                // TalkBack lee el título y el texto juntos, de una vez
                .semantics(mergeDescendants = true) {}
        ) {
            IlustracionHuellas(icono = icono)
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

// El icono en un círculo aguamarina, con huellas alrededor como si hubiera pasado una mascota.
// Es solo decoración: ningún icono lleva descripción para TalkBack.
// También la usan los estados vacíos (MensajeVacio, F7-12), algo más pequeña: [tamano]
// escala todo el dibujo a partir de los 180 dp originales
@Composable
internal fun IlustracionHuellas(
    @DrawableRes icono: Int,
    modifier: Modifier = Modifier,
    tamano: Dp = 180.dp
) {
    val escala = tamano / 180.dp
    Box(modifier = modifier.size(tamano)) {
        Huella(
            tamano = 26.dp * escala,
            grados = -25f,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp * escala, top = 12.dp * escala)
        )
        Huella(
            tamano = 20.dp * escala,
            grados = 20f,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp * escala, top = 30.dp * escala)
        )
        Huella(
            tamano = 18.dp * escala,
            grados = -40f,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 22.dp * escala, bottom = 6.dp * escala)
        )
        Huella(
            tamano = 22.dp * escala,
            grados = 30f,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp * escala, bottom = 18.dp * escala)
        )

        // Círculo central con el icono de la sección (huella o bolsa de la tienda)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(120.dp * escala)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(56.dp * escala)
            )
        }
    }
}

@Composable
private fun Huella(tamano: Dp, grados: Float, color: Color, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_adopciones),
        contentDescription = null,
        tint = color,
        modifier = modifier
            .size(tamano)
            .rotate(grados)
    )
}

// ---------- Previews ----------

@Preview(name = "Animales claro", showBackground = true, widthDp = 500, heightDp = 600)
@Preview(
    name = "Animales oscuro", showBackground = true, widthDp = 500, heightDp = 600,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun VistaPreviaSinSeleccionAnimales() {
    PetWorldApplicationTheme {
        Surface {
            PanelSinSeleccion(
                icono = R.drawable.ic_adopciones,
                titulo = "Encuentra a tu compañero",
                texto = "Elige un animal de la lista para ver su ficha, conocer su historia y solicitar su adopción"
            )
        }
    }
}

@Preview(name = "Tienda", showBackground = true, widthDp = 500, heightDp = 600)
@Composable
private fun VistaPreviaSinSeleccionTienda() {
    PetWorldApplicationTheme {
        Surface {
            PanelSinSeleccion(
                icono = R.drawable.ic_tienda,
                titulo = "Todo para tu mascota",
                texto = "Elige un producto de la lista para ver sus detalles, guardarlo en favoritos o pedir que te avisemos cuando haya stock"
            )
        }
    }
}