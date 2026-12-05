package com.ucam.petworldapplication.ui.tienda

import java.text.NumberFormat
import java.util.Currency

/**
 * Escribe el precio en euros con el formato del idioma del móvil.
 * Por ejemplo, 12.5 se ve como "12,50 €" en español y "€12.50" en inglés.
 */
fun formatearPrecio(precio: Double): String {
    val formato = NumberFormat.getCurrencyInstance()
    formato.currency = Currency.getInstance("EUR")
    return formato.format(precio)
}