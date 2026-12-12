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
 *
 * Las fotos del hogar (F5-04) son opcionales y solo se guardan en el móvil.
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

    // Fotos del hogar (F5-04): rutas de los archivos en el móvil
    val rutasFotosHogar: List<String> = emptyList(),
    val anadiendoFoto: Boolean = false, // Mientras se copia la foto a la carpeta de la app
    @StringRes val errorFotos: Int? = null,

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
) {
    // El botón «Añadir foto» solo se activa si cabe otra foto y no hay nada en curso
    val puedeAnadirFoto: Boolean
        get() = rutasFotosHogar.size < MAX_FOTOS_HOGAR && !anadiendoFoto && !enviando
}

/** Número máximo de fotos del hogar por solicitud. */
const val MAX_FOTOS_HOGAR = 5

/**
 * Carga del animal que se muestra arriba del formulario.
 * Solo puede darse uno de los tres casos a la vez, como en EstadoAnimalesProtectora.
 */
sealed interface CargaAnimal {
    data object Cargando : CargaAnimal
    data object Error : CargaAnimal
    data class Listo(val animal: Animal) : CargaAnimal
}