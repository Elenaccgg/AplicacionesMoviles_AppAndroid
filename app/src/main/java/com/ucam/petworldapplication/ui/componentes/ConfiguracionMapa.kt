package com.ucam.petworldapplication.ui.componentes

import org.maplibre.spatialk.geojson.Position

object ConfiguracionMapa {
    const val URL_ESTILO_LIBERTY = "https://tiles.openfreemap.org/styles/liberty"

    // Centro de Murcia (coincide con las protectoras de prueba en Murcia, Cartagena, Lorca y Molina)
    const val LATITUD_MURCIA_CENTRO = 37.9922
    const val LONGITUD_MURCIA_CENTRO = -1.1307
    val POSICION_POR_DEFECTO = Position(
        longitude = LONGITUD_MURCIA_CENTRO,
        latitude = LATITUD_MURCIA_CENTRO
    )

    // Niveles de zoom recomendados para la Región de Murcia (9.0 permite ver Murcia, Cartagena, Lorca y Molina a la vez)
    const val ZOOM_POR_DEFECTO = 9.0
    const val ZOOM_DETALLE_PROTECTORA = 15.0

    // Distribución de paneles en modo ancho (Tablet / Horizontal): 45% Lista, 55% Mapa
    const val PESO_PANEL_LISTA = 0.45f
    const val PESO_PANEL_MAPA = 0.55f
}
