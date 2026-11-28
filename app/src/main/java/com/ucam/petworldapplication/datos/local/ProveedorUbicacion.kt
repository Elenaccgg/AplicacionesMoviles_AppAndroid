package com.ucam.petworldapplication.datos.local

import org.maplibre.spatialk.geojson.Position

/**
 * Contrato para obtener la posición geográfica del dispositivo.
 */
interface ProveedorUbicacion {
    /**
     * Obtiene la última ubicación conocida del usuario si el permiso ACCESS_COARSE_LOCATION está concedido.
     * Devuelve null si no se tienen permisos, si la ubicación está desactivada o si lastLocation es null.
     */
    suspend fun obtenerUbicacionActual(): Position?
}
