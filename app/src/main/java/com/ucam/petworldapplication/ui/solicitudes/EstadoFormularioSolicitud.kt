package com.ucam.petworldapplication.ui.solicitudes

import androidx.annotation.StringRes
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.TipoVivienda

/**
 * Estado de la pantalla del cuestionario de solicitud.
 *
 * Se llama EstadoFormularioSolicitud para no confundirlo con el enum EstadoSolicitud del modelo
 * (pendiente, aceptada...).
 *
 * Las preguntas de opción (vivienda, jardín y alquiler) empiezan en null: así se distingue
 * "no ha contestado" de "ha contestado que no", y se puede exigir que las conteste.
 *
 * El mismo estado sirve para crear una solicitud y para editarla (F5-06): [esEdicion] es
 * true si se ha abierto con un idSolicitud.
 */
data class EstadoFormularioSolicitud(
    val animal: CargaAnimal = CargaAnimal.Cargando,

    // Edición (F5-06): primero se cargan las respuestas guardadas
    val esEdicion: Boolean = false,
    val cargandoRespuestas: Boolean = false,
    @StringRes val errorCargaRespuestas: Int? = null,

    // Respuestas
    val tipoVivienda: TipoVivienda? = null,
    val tieneJardinOTerraza: Boolean? = null,
    val esAlquiler: Boolean? = null,
    val experienciaPrevia: String = "",
    val otrosAnimales: String = "",
    val horario: String = "",
    val motivo: String = "",

    // Errores de cada campo (null si está bien)
    @StringRes val errorTipoVivienda: Int? = null,
    @StringRes val errorJardinOTerraza: Int? = null,
    @StringRes val errorAlquiler: Int? = null,
    @StringRes val errorExperienciaPrevia: Int? = null,
    @StringRes val errorOtrosAnimales: Int? = null,
    @StringRes val errorHorario: Int? = null,
    @StringRes val errorMotivo: Int? = null,

    // Envío a Firestore (F5-05)
    val enviando: Boolean = false,
    @StringRes val errorEnvio: Int? = null,
    val solicitudEnviada: Boolean = false
)

/**
 * Carga del animal que se muestra arriba del formulario.
 * Solo puede darse uno de los tres casos a la vez, como en EstadoAnimalesProtectora.
 */
sealed interface CargaAnimal {
    data object Cargando : CargaAnimal
    data object Error : CargaAnimal
    data class Listo(val animal: Animal) : CargaAnimal
}