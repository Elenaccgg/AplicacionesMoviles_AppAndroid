package com.ucam.petworldapplication.ui.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Composable que solicita el permiso POST_NOTIFICATIONS en Android 13+ (API 33+)
 * únicamente en el momento de uso cuando [solicitar] es true.
 */
@Composable
fun SolicitadorPermisoNotificaciones(
    solicitar: Boolean,
    alResponderPermiso: (concedido: Boolean) -> Unit
) {
    val contexto = LocalContext.current

    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        alResponderPermiso(concedido)
    }

    LaunchedEffect(solicitar) {
        if (!solicitar) return@LaunchedEffect

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val tienePermiso = ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (tienePermiso) {
                alResponderPermiso(true)
            } else {
                lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            alResponderPermiso(true)
        }
    }
}
