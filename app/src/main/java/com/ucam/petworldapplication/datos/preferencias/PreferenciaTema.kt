package com.ucam.petworldapplication.datos.preferencias

enum class PreferenciaTema {
    SISTEMA,
    CLARO,
    OSCURO
}

// Decide si se usa el modo oscuro: la elección del usuario manda,
// y si no ha elegido nada (SISTEMA) se sigue al dispositivo
fun PreferenciaTema.esOscuro(sistemaEnModoOscuro: Boolean): Boolean = when (this) {
    PreferenciaTema.OSCURO -> true
    PreferenciaTema.CLARO -> false
    PreferenciaTema.SISTEMA -> sistemaEnModoOscuro
}