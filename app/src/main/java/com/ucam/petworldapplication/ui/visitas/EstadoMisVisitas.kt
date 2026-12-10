package com.ucam.petworldapplication.ui.visitas

import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.modelo.Visita

/** Estados posibles de la pantalla «Mis visitas» (F5-12). */
sealed interface EstadoMisVisitas {
    data object Cargando : EstadoMisVisitas
    data object Error : EstadoMisVisitas

    /**
     * Las visitas cargadas, separadas en dos grupos:
     * - [proximas]: programadas y todavía por llegar, de la más cercana a la más lejana.
     * - [anteriores]: ya pasadas o anuladas, de la más reciente a la más antigua.
     */
    data class Exito(
        val proximas: List<VisitaConDetalles>,
        val anteriores: List<VisitaConDetalles>
    ) : EstadoMisVisitas {
        val estaVacia: Boolean get() = proximas.isEmpty() && anteriores.isEmpty()
    }
}

/**
 * Una visita junto con su animal y su protectora, para mostrar nombres y foto.
 * [animal] y [protectora] son null si no se han podido cargar: la visita se muestra igual.
 */
data class VisitaConDetalles(
    val visita: Visita,
    val animal: Animal?,
    val protectora: Protectora?
)