package com.ucam.petworldapplication.ui.solicitudes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.TipoVivienda
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.ui.navegacion.RutaSolicitudAdopcion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SolicitudViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    // Lee el idAnimal de la ruta, sin que la pantalla se lo pase
    private val idAnimal = savedStateHandle.toRoute<RutaSolicitudAdopcion>().idAnimal

    private val _estado = MutableStateFlow(EstadoFormularioSolicitud())
    val estado: StateFlow<EstadoFormularioSolicitud> = _estado.asStateFlow()

    init {
        cargarAnimal()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla.
    // Solo cambia la parte del animal: lo que el usuario haya escrito se conserva.
    fun cargarAnimal() {
        _estado.update { it.copy(animal = CargaAnimal.Cargando) }
        viewModelScope.launch {
            repositorioAnimales.obtenerAnimal(idAnimal)
                .onSuccess { animal -> _estado.update { it.copy(animal = CargaAnimal.Listo(animal)) } }
                .onFailure { _estado.update { it.copy(animal = CargaAnimal.Error) } }
        }
    }

    // Al contestar una pregunta se borra su error, para no dejar un mensaje desfasado
    fun alCambiarTipoVivienda(tipo: TipoVivienda) {
        _estado.update { it.copy(tipoVivienda = tipo, errorTipoVivienda = null) }
    }

    fun alCambiarJardinOTerraza(tiene: Boolean) {
        _estado.update { it.copy(tieneJardinOTerraza = tiene, errorJardinOTerraza = null) }
    }

    fun alCambiarAlquiler(esAlquiler: Boolean) {
        _estado.update { it.copy(esAlquiler = esAlquiler, errorAlquiler = null) }
    }

    fun alCambiarExperienciaPrevia(texto: String) {
        _estado.update { it.copy(experienciaPrevia = texto, errorExperienciaPrevia = null) }
    }

    fun alCambiarOtrosAnimales(texto: String) {
        _estado.update { it.copy(otrosAnimales = texto, errorOtrosAnimales = null) }
    }

    fun alCambiarHorario(texto: String) {
        _estado.update { it.copy(horario = texto, errorHorario = null) }
    }

    fun alCambiarMotivo(texto: String) {
        _estado.update { it.copy(motivo = texto, errorMotivo = null) }
    }

    fun enviar() {
        val actual = _estado.value

        val errorTipoVivienda = errorSiSinElegir(actual.tipoVivienda)
        val errorJardinOTerraza = errorSiSinElegir(actual.tieneJardinOTerraza)
        val errorAlquiler = errorSiSinElegir(actual.esAlquiler)
        val errorExperienciaPrevia = errorSiVacio(actual.experienciaPrevia)
        val errorOtrosAnimales = errorSiVacio(actual.otrosAnimales)
        val errorHorario = errorSiVacio(actual.horario)
        val errorMotivo = errorSiVacio(actual.motivo)

        val hayErrores = listOf(
            errorTipoVivienda, errorJardinOTerraza, errorAlquiler,
            errorExperienciaPrevia, errorOtrosAnimales, errorHorario, errorMotivo
        ).any { it != null }

        // Si hay algún error, se muestra cada uno bajo su campo y no se envía
        if (hayErrores) {
            _estado.update {
                it.copy(
                    errorTipoVivienda = errorTipoVivienda,
                    errorJardinOTerraza = errorJardinOTerraza,
                    errorAlquiler = errorAlquiler,
                    errorExperienciaPrevia = errorExperienciaPrevia,
                    errorOtrosAnimales = errorOtrosAnimales,
                    errorHorario = errorHorario,
                    errorMotivo = errorMotivo
                )
            }
            return
        }

        // Provisional hasta la F5-05: solo se marca como enviada para mostrar la confirmación
        _estado.update { it.copy(solicitudEnviada = true) }
    }

    private fun errorSiSinElegir(respuesta: Any?): Int? =
        if (respuesta == null) R.string.solicitud_error_elige_opcion else null

    private fun errorSiVacio(texto: String): Int? =
        if (texto.isBlank()) R.string.solicitud_error_campo_obligatorio else null
}