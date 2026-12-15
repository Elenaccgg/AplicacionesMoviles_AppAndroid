package com.ucam.petworldapplication.ui.visitas

import androidx.annotation.StringRes
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.solicitudes.CargaAnimal

/**
 * Estado de la pantalla de reserva de visitas a una protectora (F5-07).
 *
 * La misma pantalla sirve para modificar una visita (F5-08): [esEdicion] es true si se ha
 * abierto con un idVisita, y entonces se carga la visita con su fecha y hora ya elegidas.
 */
data class EstadoReservarVisita(
    val esEdicion: Boolean = false,
    val cargandoVisita: Boolean = false,
    @param:StringRes val errorVisita: Int? = null,
    // true si la visita ya no se puede modificar (ya pasó o está anulada): no tiene sentido reintentar
    val visitaNoModificable: Boolean = false,
    val animal: CargaAnimal = CargaAnimal.Cargando,
    val protectora: Protectora? = null,
    val fechaMillis: Long? = null,
    val hora: Int? = null,
    val minuto: Int? = null,
    @param:StringRes val errorFechaHora: Int? = null,
    val enviando: Boolean = false,
    @param:StringRes val errorEnvio: Int? = null,
    val visitaGuardada: Boolean = false
)