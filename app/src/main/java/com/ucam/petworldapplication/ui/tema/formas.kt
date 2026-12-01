package com.ucam.petworldapplication.ui.tema

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Formas de PetWorld: esquinas redondeadas, algo más suaves que las de Material por defecto,
// para un aspecto amable. Los componentes de Material 3 las usan automáticamente:
// small → chips y campos, medium → tarjetas, large → hojas inferiores y diálogos.
val FormasPetWorld = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)