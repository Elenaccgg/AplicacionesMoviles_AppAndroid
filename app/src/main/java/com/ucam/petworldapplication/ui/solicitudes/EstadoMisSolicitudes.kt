package com.ucam.petworldapplication.ui.solicitudes

import androidx.annotation.StringRes
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Solicitud

/** Estados posibles de la pantalla «Mis solicitudes». */
sealed interface EstadoMisSolicitudes {
    data object Cargando : EstadoMisSolicitudes
    data object Error : EstadoMisSolicitudes

    /**
     * La lista cargada.
     * - [idCancelando]: la solicitud que se está cancelando, para mostrar su botón cargando.
     * - [errorCancelar]: mensaje si no se ha podido cancelar (F5-06).
     */
    data class Exito(
        val solicitudes: List<SolicitudConAnimal>,
        val idCancelando: String? = null,
        @StringRes val errorCancelar: Int? = null
    ) : EstadoMisSolicitudes
}

/**
 * Una solicitud junto con su animal, para mostrar su nombre y su foto.
 * [animal] es null si no se ha podido cargar (por ejemplo, si ya no existe):
 * la solicitud se muestra igual, sin foto.
 */
data class SolicitudConAnimal(
    val solicitud: Solicitud,
    val animal: Animal?
)