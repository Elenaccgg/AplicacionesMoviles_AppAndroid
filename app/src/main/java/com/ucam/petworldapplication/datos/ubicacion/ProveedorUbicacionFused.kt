package com.ucam.petworldapplication.datos.ubicacion

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.maplibre.spatialk.geojson.Position
import javax.inject.Inject

/**
 * Implementación con FusedLocationProviderClient de Google Play Services.
 */
class ProveedorUbicacionFused @Inject constructor(
    @param:ApplicationContext private val contexto: Context
) : ProveedorUbicacion {

    private val clienteUbicacion = LocationServices.getFusedLocationProviderClient(contexto)

    override suspend fun obtenerUbicacionActual(): Position? {
        val tienePermiso = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!tienePermiso) return null

        return try {
            val ultimaUbicacion = clienteUbicacion.lastLocation.await()
            val ubicacion = ultimaUbicacion ?: run {
                val tokenCancelacion = CancellationTokenSource()
                clienteUbicacion.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    tokenCancelacion.token
                ).await()
            }

            if (ubicacion != null) {
                Position(longitude = ubicacion.longitude, latitude = ubicacion.latitude)
            } else null
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null
        }
    }
}
