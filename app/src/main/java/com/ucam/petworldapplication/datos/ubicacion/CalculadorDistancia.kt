package com.ucam.petworldapplication.datos.ubicacion

import android.location.Location

/**
 * Calcula la distancia en kilómetros entre dos coordenadas (latitud/longitud).
 */
fun calcularDistanciaEnKm(
    latitudOrigen: Double,
    longitudOrigen: Double,
    latitudDestino: Double,
    longitudDestino: Double
): Float {
    val resultados = FloatArray(1)
    Location.distanceBetween(
        latitudOrigen,
        longitudOrigen,
        latitudDestino,
        longitudDestino,
        resultados
    )
    return resultados[0] / 1000f
}
