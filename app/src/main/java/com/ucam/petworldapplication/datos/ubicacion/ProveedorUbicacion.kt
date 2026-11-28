package com.ucam.petworldapplication.datos.ubicacion

import org.maplibre.spatialk.geojson.Position

/**
 * Contrato para obtener la posición geográfica del dispositivo.
 */
interface ProveedorUbicacion {
    /**
     * Obtiene la ubicación del usuario si el permiso ACCESS_COARSE_LOCATION está concedido.
     * Intenta primero la última ubicación conocida y, si es null, solicita una posición actual.
     * Devuelve null si no hay permisos, si el GPS está apagado o no hay ubicación.
     */
    suspend fun obtenerUbicacionActual(): Position?
}
