package com.ucam.petworldapplication.ui.visitas

import androidx.annotation.StringRes
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.solicitudes.CargaAnimal

/**
 * Estado de la pantalla de reserva de visitas a una protectora (F5-07).
 */
data class EstadoReservarVisita(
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
