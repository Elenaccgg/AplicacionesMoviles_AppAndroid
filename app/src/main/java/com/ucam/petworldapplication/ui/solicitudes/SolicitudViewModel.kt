package com.ucam.petworldapplication.ui.solicitudes

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.BorradorSolicitud
import com.ucam.petworldapplication.datos.modelo.RespuestasSolicitud
import com.ucam.petworldapplication.datos.modelo.TipoVivienda
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioBorradores
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotosHogar
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
import com.ucam.petworldapplication.datos.repositorio.ResultadoCambioSolicitud
import com.ucam.petworldapplication.datos.repositorio.ResultadoEnvioSolicitud
import com.ucam.petworldapplication.ui.navegacion.RutaSolicitudAdopcion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SolicitudViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales,
    private val repositorioSolicitudes: RepositorioSolicitudes,
    private val repositorioBorradores: RepositorioBorradores,
    private val repositorioFotosHogar: RepositorioFotosHogar
) : ViewModel() {

    // Lee los datos de la ruta, sin que la pantalla se los pase.
    // Si llega idSolicitud, se está editando una solicitud ya enviada (F5-06)
    private val ruta = savedStateHandle.toRoute<RutaSolicitudAdopcion>()
    private val idAnimal = ruta.idAnimal
    private val idSolicitud = ruta.idSolicitud

    private val _estado =
        MutableStateFlow(EstadoFormularioSolicitud(esEdicion = idSolicitud != null))
    val estado: StateFlow<EstadoFormularioSolicitud> = _estado.asStateFlow()

    // Borrador. Solo se usa al crear una solicitud nueva: al editar,
    // las respuestas salen de Firestore. Empieza en false y se activa después de leer
    // el borrador guardado, para no pisarlo con el formulario todavía vacío
    private var guardarBorrador = false

    // Tarea que guarda el borrador mientras se escribe. Se guarda para poder pararla al enviar
    private var tareaGuardarBorrador: Job? = null

    // Fotos del hogar al editar (F5-04): las que ya tenía la solicitud guardada.
    // Si se quita una de estas, su archivo no se borra hasta guardar los cambios:
    // así, si el usuario sale sin guardar, la solicitud conserva sus fotos
    private var fotosOriginales: List<String> = emptyList()
    private var cambiosGuardados = false

    init {
        cargarAnimal()
        if (idSolicitud != null) cargarRespuestas() else recuperarBorrador()
    }

    // Al editar, rellena el formulario con lo que se envió.
    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarRespuestas() {
        val id = idSolicitud ?: return
        _estado.update { it.copy(cargandoRespuestas = true, errorCargaRespuestas = null) }

        viewModelScope.launch {
            repositorioSolicitudes.obtenerSolicitud(id)
                .onSuccess { solicitud ->
                    if (!solicitud.sePuedeModificar) {
                        // La protectora ya la ha aceptado o rechazado, o se canceló
                        _estado.update {
                            it.copy(
                                cargandoRespuestas = false,
                                errorCargaRespuestas = R.string.solicitud_error_no_modificable
                            )
                        }
                        return@onSuccess
                    }
                    val respuestas = solicitud.respuestas
                    // Las fotos no están en Firestore: se leen de Room
                    val fotos = repositorioFotosHogar.obtenerFotosDeSolicitud(id)
                    fotosOriginales = fotos
                    _estado.update {
                        it.copy(
                            cargandoRespuestas = false,
                            tipoVivienda = respuestas.tipoVivienda,
                            tieneJardinOTerraza = respuestas.tieneJardinOTerraza,
                            esAlquiler = respuestas.esAlquiler,
                            experienciaPrevia = respuestas.experienciaPrevia,
                            otrosAnimales = respuestas.otrosAnimales,
                            horario = respuestas.horario,
                            motivo = respuestas.motivo,
                            rutasFotosHogar = fotos
                        )
                    }
                }
                .onFailure {
                    _estado.update {
                        it.copy(
                            cargandoRespuestas = false,
                            errorCargaRespuestas = R.string.solicitud_error_cargar_respuestas
                        )
                    }
                }
        }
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

    // ---------- Borrador (F5-03) ----------

    // Rellena el formulario con el borrador de este animal, si lo hay,
    // y a partir de ahí empieza a guardar lo que se escriba
    private fun recuperarBorrador() {
        viewModelScope.launch {
            val borrador = repositorioBorradores.obtenerBorrador(idAnimal)
            if (borrador != null) {
                // Solo las fotos que siguen en el móvil
                val fotos = repositorioFotosHogar.filtrarExistentes(borrador.rutasFotosHogar)
                _estado.update { it.conBorrador(borrador.copy(rutasFotosHogar = fotos)) }
            }
            guardarBorrador = true
            guardarBorradorAlEscribir()
        }
    }

    // Guarda el borrador cuando cambia alguna respuesta, después de medio segundo sin cambios
    // (debounce): así no se escribe en Room con cada letra. Si la app se cierra de golpe,
    // se conserva lo escrito hasta medio segundo antes
    @OptIn(FlowPreview::class) // debounce todavía se marca como experimental
    private fun guardarBorradorAlEscribir() {
        tareaGuardarBorrador = viewModelScope.launch {
            _estado
                .map { it.aBorrador(idAnimal) } // Solo las respuestas, no los errores ni la carga
                .distinctUntilChanged()         // Si las respuestas no cambian, no se guarda
                .debounce(RETARDO_GUARDADO_MS)
                .collect { borrador -> repositorioBorradores.guardarBorrador(borrador) }
        }
    }

    // Al enviar la solicitud: se deja de guardar y se borra el borrador.
    // Primero se para el guardado, para que uno pendiente no vuelva a crearlo
    private suspend fun descartarBorrador() {
        guardarBorrador = false
        tareaGuardarBorrador?.cancel()
        repositorioBorradores.borrarBorrador(idAnimal)
    }

    // Al salir de la pantalla se guarda lo último escrito, por si no había pasado el medio
    // segundo. Aquí viewModelScope ya está cancelado, así que se usa un ámbito nuevo que
    // solo dura lo que tarda Room en guardar
    override fun onCleared() {
        super.onCleared()
        if (guardarBorrador) {
            val borrador = _estado.value.aBorrador(idAnimal)
            CoroutineScope(Dispatchers.IO).launch {
                repositorioBorradores.guardarBorrador(borrador)
            }
        }

        // Al editar sin guardar (F5-04): se borran las fotos añadidas en esta visita,
        // porque la solicitud guardada no las conoce y se quedarían ocupando espacio
        if (idSolicitud != null && !cambiosGuardados) {
            val sinGuardar = _estado.value.rutasFotosHogar - fotosOriginales.toSet()
            if (sinGuardar.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    sinGuardar.forEach { repositorioFotosHogar.borrarFoto(it) }
                }
            }
        }
    }

    // ---------- Fotos del hogar (F5-04) ----------

    // SelectorFoto la llama para saber dónde guardará la foto la app de cámara
    fun crearUriParaCamara(): Uri = repositorioFotosHogar.crearUriParaCamara()

    // SelectorFoto la llama con la foto hecha o elegida: se copia a la carpeta
    // privada de la app, porque la Uri de la galería puede dejar de funcionar
    fun alAnadirFoto(uri: Uri) {
        if (!_estado.value.puedeAnadirFoto) return
        _estado.update { it.copy(anadiendoFoto = true, errorFotos = null) }

        viewModelScope.launch {
            val ruta = repositorioFotosHogar.copiarFoto(uri)
            _estado.update {
                if (ruta == null) {
                    it.copy(anadiendoFoto = false, errorFotos = R.string.solicitud_error_foto)
                } else {
                    it.copy(anadiendoFoto = false, rutasFotosHogar = it.rutasFotosHogar + ruta)
                }
            }
        }
    }

    fun alQuitarFoto(ruta: String) {
        if (_estado.value.enviando) return
        _estado.update {
            it.copy(rutasFotosHogar = it.rutasFotosHogar - ruta, errorFotos = null)
        }
        // Si es una foto que ya tenía la solicitud guardada, se borra al guardar los cambios
        if (ruta !in fotosOriginales) {
            viewModelScope.launch { repositorioFotosHogar.borrarFoto(ruta) }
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

        // Si ya se está enviando, se ignora el toque: así no se crean dos solicitudes.
        // Tampoco se envía mientras se copia una foto, para no dejarla fuera
        if (actual.enviando || actual.anadiendoFoto) return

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
                    errorMotivo = errorMotivo,
                    errorEnvio = null
                )
            }
            return
        }

        // Aquí ya está todo validado, así que los !! no pueden fallar
        val respuestas = RespuestasSolicitud(
            tipoVivienda = actual.tipoVivienda!!,
            tieneJardinOTerraza = actual.tieneJardinOTerraza!!,
            esAlquiler = actual.esAlquiler!!,
            experienciaPrevia = actual.experienciaPrevia.trim(),
            otrosAnimales = actual.otrosAnimales.trim(),
            horario = actual.horario.trim(),
            motivo = actual.motivo.trim()
        )

        if (idSolicitud != null) {
            guardarCambios(idSolicitud, respuestas)
        } else {
            crearSolicitud(actual, respuestas)
        }
    }

    private fun crearSolicitud(actual: EstadoFormularioSolicitud, respuestas: RespuestasSolicitud) {
        // Hace falta el animal cargado para saber a qué protectora va la solicitud
        val animal = (actual.animal as? CargaAnimal.Listo)?.animal
        if (animal == null) {
            _estado.update { it.copy(errorEnvio = R.string.solicitud_error_sin_animal) }
            return
        }

        _estado.update { it.copy(enviando = true, errorEnvio = null) }
        viewModelScope.launch {
            val resultado = repositorioSolicitudes.crearSolicitud(
                idAnimal = animal.id,
                idProtectora = animal.idProtectora,
                respuestas = respuestas
            )
            // Enviada con éxito: las fotos pasan del borrador a la solicitud (F5-04)
            // y el borrador ya no hace falta (F5-03)
            if (resultado is ResultadoEnvioSolicitud.Enviada) {
                if (actual.rutasFotosHogar.isNotEmpty()) {
                    repositorioFotosHogar.guardarFotosDeSolicitud(
                        resultado.idSolicitud,
                        actual.rutasFotosHogar
                    )
                }
                descartarBorrador()
            }
            _estado.update {
                when (resultado) {
                    is ResultadoEnvioSolicitud.Enviada ->
                        it.copy(enviando = false, solicitudEnviada = true)

                    ResultadoEnvioSolicitud.YaPendiente ->
                        it.copy(
                            enviando = false,
                            errorEnvio = R.string.solicitud_error_ya_pendiente
                        )

                    ResultadoEnvioSolicitud.SinConexion ->
                        it.copy(
                            enviando = false,
                            errorEnvio = R.string.solicitud_error_sin_conexion
                        )

                    ResultadoEnvioSolicitud.Error ->
                        it.copy(enviando = false, errorEnvio = R.string.solicitud_error_envio)
                }
            }
        }
    }

    // Edición (F5-06): solo cambia las respuestas; el resto de la solicitud no se toca
    private fun guardarCambios(id: String, respuestas: RespuestasSolicitud) {
        _estado.update { it.copy(enviando = true, errorEnvio = null) }
        val fotos = _estado.value.rutasFotosHogar
        viewModelScope.launch {
            val resultado = repositorioSolicitudes.actualizarRespuestas(id, respuestas)
            if (resultado == ResultadoCambioSolicitud.Hecho) {
                guardarFotosEditadas(id, fotos)
            }
            _estado.update {
                when (resultado) {
                    ResultadoCambioSolicitud.Hecho ->
                        it.copy(enviando = false, solicitudEnviada = true)

                    ResultadoCambioSolicitud.NoModificable ->
                        it.copy(
                            enviando = false,
                            errorEnvio = R.string.solicitud_error_no_modificable
                        )

                    ResultadoCambioSolicitud.SinConexion ->
                        it.copy(
                            enviando = false,
                            errorEnvio = R.string.solicitud_error_sin_conexion
                        )

                    ResultadoCambioSolicitud.Error ->
                        it.copy(enviando = false, errorEnvio = R.string.solicitud_error_guardar)
                }
            }
        }
    }

    // Al guardar los cambios (F5-04): se guarda la lista nueva y se borran los archivos
    // de las fotos originales que el usuario ha quitado
    private suspend fun guardarFotosEditadas(id: String, fotos: List<String>) {
        repositorioFotosHogar.guardarFotosDeSolicitud(id, fotos)
        (fotosOriginales - fotos.toSet()).forEach { repositorioFotosHogar.borrarFoto(it) }
        fotosOriginales = fotos
        cambiosGuardados = true
    }

    private fun errorSiSinElegir(respuesta: Any?): Int? =
        if (respuesta == null) R.string.solicitud_error_elige_opcion else null

    private fun errorSiVacio(texto: String): Int? =
        if (texto.isBlank()) R.string.solicitud_error_campo_obligatorio else null

    private companion object {
        // Tiempo sin cambios que se espera antes de guardar el borrador
        const val RETARDO_GUARDADO_MS = 500L
    }
}

// Respuestas del formulario -> borrador que se guarda en Room
private fun EstadoFormularioSolicitud.aBorrador(idAnimal: String) = BorradorSolicitud(
    idAnimal = idAnimal,
    tipoVivienda = tipoVivienda,
    tieneJardinOTerraza = tieneJardinOTerraza,
    esAlquiler = esAlquiler,
    experienciaPrevia = experienciaPrevia,
    otrosAnimales = otrosAnimales,
    horario = horario,
    motivo = motivo,
    rutasFotosHogar = rutasFotosHogar
)

// Borrador guardado -> formulario. Solo cambian las respuestas: el animal y lo demás se conserva
private fun EstadoFormularioSolicitud.conBorrador(borrador: BorradorSolicitud) = copy(
    tipoVivienda = borrador.tipoVivienda,
    tieneJardinOTerraza = borrador.tieneJardinOTerraza,
    esAlquiler = borrador.esAlquiler,
    experienciaPrevia = borrador.experienciaPrevia,
    otrosAnimales = borrador.otrosAnimales,
    horario = borrador.horario,
    motivo = borrador.motivo,
    rutasFotosHogar = borrador.rutasFotosHogar
)