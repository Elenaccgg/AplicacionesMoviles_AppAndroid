package com.ucam.petworldapplication.ui.visitas.componentes

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

/**
 * Genera un código QR como [ImageBitmap] para dibujarlo en Compose (F7-02).
 *
 * Utiliza ZXing QRCodeWriter para codificar el texto sin incluir datos personales.
 * [tamanoPx] especifica las dimensiones en píxeles del mapa de bits generado.
 */
fun generarCodigoQr(
    texto: String,
    tamanoPx: Int = 512,
    colorQr: Color = Color.Black,
    colorFondo: Color = Color.White
): ImageBitmap? {
    if (texto.isBlank()) return null
    return try {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(texto, BarcodeFormat.QR_CODE, tamanoPx, tamanoPx)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height)

        val argbQr = colorQr.toArgb()
        val argbFondo = colorFondo.toArgb()

        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (bitMatrix.get(x, y)) argbQr else argbFondo
            }
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        bitmap.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}
