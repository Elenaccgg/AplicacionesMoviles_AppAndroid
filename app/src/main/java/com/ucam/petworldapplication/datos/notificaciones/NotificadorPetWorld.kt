package com.ucam.petworldapplication.datos.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ucam.petworldapplication.MainActivity
import com.ucam.petworldapplication.R

/**
 * Gestor centralizado de canales y envío seguro de notificaciones locales de PetWorld.
 */
object NotificadorPetWorld {

    const val CANAL_STOCK = "canal_stock"
    const val CANAL_SOLICITUDES = "canal_solicitudes"
    const val CANAL_VISITAS = "canal_visitas"

    /**
     * Registra los tres canales de notificación en el sistema Android (API 26+).
     */
    fun crearCanalesNotificacion(contexto: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val gestor = contexto.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val canalStock = NotificationChannel(
                CANAL_STOCK,
                contexto.getString(R.string.notificacion_canal_stock_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = contexto.getString(R.string.notificacion_canal_stock_descripcion)
            }

            val canalSolicitudes = NotificationChannel(
                CANAL_SOLICITUDES,
                contexto.getString(R.string.notificacion_canal_solicitudes_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = contexto.getString(R.string.notificacion_canal_solicitudes_descripcion)
            }

            val canalVisitas = NotificationChannel(
                CANAL_VISITAS,
                contexto.getString(R.string.notificacion_canal_visitas_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = contexto.getString(R.string.notificacion_canal_visitas_descripcion)
            }

            gestor.createNotificationChannels(listOf(canalStock, canalSolicitudes, canalVisitas))
        }
    }

    /**
     * Muestra una notificación local comprobando previamente los permisos en Android 13+.
     * Si no se tienen permisos o las notificaciones están desactivadas, no hace nada ni se cierra.
     */
    fun mostrarNotificacion(
        contexto: Context,
        idNotificacion: Int,
        canalId: String,
        titulo: String,
        mensaje: String,
        intentDestino: Intent? = null
    ) {
        val gestor = NotificationManagerCompat.from(contexto)

        if (!gestor.areNotificationsEnabled()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val tienePermiso = ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!tienePermiso) return
        }

        val intentFinal = intentDestino ?: Intent(contexto, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            contexto,
            idNotificacion,
            intentFinal,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(contexto, canalId)
            .setSmallIcon(R.drawable.ic_adopciones)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            gestor.notify(idNotificacion, notificacion)
        } catch (_: SecurityException) {
            // Ignorar si el permiso se revocó justo en el instante de enviar
        }
    }
}
