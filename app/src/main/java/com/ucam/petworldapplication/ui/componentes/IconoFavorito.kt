package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Corazón de favorito (F7-12): relleno si [esFavorito] y solo el borde si no.
 * Al marcarlo «late»: crece un poco y vuelve a su tamaño con un pequeño rebote.
 * Al desmarcarlo, o si la pantalla se abre con el favorito ya puesto, no se anima.
 *
 * Si en el móvil están desactivadas las animaciones (Opciones de desarrollador o
 * Accesibilidad), Compose las respeta y el corazón cambia sin moverse.
 */
@Composable
fun IconoFavorito(
    esFavorito: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    val escala = remember { Animatable(1f) }
    // El valor de la vez anterior, para animar solo cuando pasa de no favorito a favorito
    var eraFavorito by remember { mutableStateOf(esFavorito) }

    LaunchedEffect(esFavorito) {
        if (esFavorito && !eraFavorito) {
            escala.animateTo(1.35f, animationSpec = tween(durationMillis = 120))
            escala.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
        eraFavorito = esFavorito
    }

    Icon(
        painter = painterResource(
            if (esFavorito) R.drawable.ic_favorito else R.drawable.ic_favorito_borde
        ),
        contentDescription = contentDescription,
        tint = tint,
        // graphicsLayer escala solo el dibujo: el botón no cambia de tamaño ni mueve lo de alrededor
        modifier = modifier.graphicsLayer {
            scaleX = escala.value
            scaleY = escala.value
        }
    )
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaIconoFavorito() {
    PetWorldApplicationTheme {
        var esFavorito by remember { mutableStateOf(false) }
        Row(modifier = Modifier.padding(8.dp)) {
            // En el modo interactivo de la vista previa se puede pulsar para ver la animación
            IconButton(onClick = { esFavorito = !esFavorito }) {
                IconoFavorito(
                    esFavorito = esFavorito,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconoFavorito(esFavorito = true, contentDescription = null, modifier = Modifier.padding(12.dp))
        }
    }
}