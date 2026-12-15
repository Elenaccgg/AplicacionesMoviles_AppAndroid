package com.ucam.petworldapplication.ui.tema

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.ucam.petworldapplication.R

/*
 * Tipografía de PetWorld (F7-11):
 * - Fredoka, redondeada y con personalidad, para los títulos.
 * - Nunito, muy legible, para el texto, las etiquetas y los botones.
 *
 * Las dos son de Google Fonts (licencia SIL Open Font License) y van dentro de la app,
 * en res/font, así que se ven igual sin conexión. Son fuentes "variables": un solo
 * archivo con todos los grosores, y aquí se elige el grosor de cada estilo.
 */

// Un Font por grosor, leyendo del mismo archivo variable.
// El OptIn es por si la versión de Compose todavía marca las fuentes variables como experimentales
@OptIn(ExperimentalTextApi::class)
private fun nunito(grosor: FontWeight) = Font(
    resId = R.font.nunito,
    weight = grosor,
    variationSettings = FontVariation.Settings(FontVariation.weight(grosor.weight))
)

@OptIn(ExperimentalTextApi::class)
private fun fredoka(grosor: FontWeight) = Font(
    resId = R.font.fredoka,
    weight = grosor,
    variationSettings = FontVariation.Settings(FontVariation.weight(grosor.weight))
)

val FuenteNunito = FontFamily(
    nunito(FontWeight.Normal),
    nunito(FontWeight.Medium),
    nunito(FontWeight.SemiBold),
    nunito(FontWeight.Bold)
)

val FuenteFredoka = FontFamily(
    fredoka(FontWeight.Medium),
    fredoka(FontWeight.SemiBold)
)

// Se parte de la escala de Material 3 (tamaños e interlineados) y solo se cambia la fuente
// y el grosor. Así cambia toda la app sin tocar ninguna pantalla
private val base = Typography()

private fun TextStyle.titulo(grosor: FontWeight = FontWeight.SemiBold) =
    copy(fontFamily = FuenteFredoka, fontWeight = grosor)

private fun TextStyle.texto(grosor: FontWeight = FontWeight.Normal) =
    copy(fontFamily = FuenteNunito, fontWeight = grosor)

val TipografiaPetWorld = Typography(
    // Títulos grandes y de pantalla: Fredoka
    displayLarge = base.displayLarge.titulo(),
    displayMedium = base.displayMedium.titulo(),
    displaySmall = base.displaySmall.titulo(),
    headlineLarge = base.headlineLarge.titulo(),
    headlineMedium = base.headlineMedium.titulo(),
    headlineSmall = base.headlineSmall.titulo(),
    titleLarge = base.titleLarge.titulo(),
    // Nombres de animales y productos en las tarjetas: Fredoka más fina
    titleMedium = base.titleMedium.titulo(FontWeight.Medium),
    // Títulos pequeños (secciones de formularios): Nunito en negrita
    titleSmall = base.titleSmall.texto(FontWeight.Bold),
    // Texto normal: Nunito
    bodyLarge = base.bodyLarge.texto(),
    bodyMedium = base.bodyMedium.texto(),
    bodySmall = base.bodySmall.texto(),
    // Botones, chips y etiquetas: Nunito seminegrita, para que se lean con fuerza
    labelLarge = base.labelLarge.texto(FontWeight.SemiBold),
    labelMedium = base.labelMedium.texto(FontWeight.SemiBold),
    labelSmall = base.labelSmall.texto(FontWeight.SemiBold)
)