package com.ucam.petworldapplication.ui.perfil

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.repositorio.ErrorAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotoPerfil
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.ResultadoPerfil
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val repositorioAcceso: RepositorioAcceso,
    private val repositorioFotoPerfil: RepositorioFotoPerfil,
    private val repositorioSolicitudes: RepositorioSolicitudes,
    private val repositorioVisitas: RepositorioVisitas,
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPerfil())
    val estado: StateFlow<EstadoPerfil> = _estado.asStateFlow()

    // Se carga al crear el ViewModel. Al girar la pantalla el ViewModel sigue vivo,
    // asi que no se vuelve a pedir a Firestore
    init {
        cargarPerfil()
        observarFotoPerfil()
        observarFavoritos()
    }

    // Tambien la usa el botón "Reintentar" si falla la carga
    fun cargarPerfil() {
        _estado.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            when (val resultado = repositorioAcceso.obtenerPerfil()) {
                is ResultadoPerfil.Exito -> _estado.update {
                    it.copy(
                        cargando = false,
                        nombre = resultado.perfil.nombre,
                        correo = resultado.perfil.correo
                    )
                }

                is ResultadoPerfil.Error -> mostrarError(resultado.tipo)
            }
        }
    }

    // La foto está en el móvil, no en Firestore: se escucha aparte y se actualiza sola
    // cada vez que cambia (al guardar una nueva o al cambiar de cuenta)
    private fun observarFotoPerfil() {
        viewModelScope.launch {
            repositorioFotoPerfil.rutaFoto.collect { ruta ->
                _estado.update { it.copy(rutaFoto = ruta) }
            }
        }
    }

    // Cuenta las solicitudes y las visitas próximas para la cabecera (F7-12).
    // La pantalla la llama cada vez que vuelve a verse, para que los números estén al día
    // después de enviar una solicitud o anular una visita. Si falla, se deja el guion
    fun cargarContadores() {
        viewModelScope.launch {
            repositorioSolicitudes.obtenerMisSolicitudes().onSuccess { solicitudes ->
                // Las canceladas por el usuario ya no cuentan
                val activas = solicitudes.count { it.estado != EstadoSolicitud.CANCELADA }
                _estado.update { it.copy(numSolicitudes = activas) }
            }
        }
        viewModelScope.launch {
            repositorioVisitas.obtenerMisVisitas().onSuccess { visitas ->
                // Mismo criterio que «Mis visitas»: programadas y todavía por llegar
                val proximas = visitas.count { it.estado == EstadoVisita.PROGRAMADA && !it.esPasada }
                _estado.update { it.copy(numVisitasProximas = proximas) }
            }
        }
    }

    // Los favoritos están en Room: el número se actualiza solo al marcar o desmarcar uno
    private fun observarFavoritos() {
        viewModelScope.launch {
            repositorioProductos.observarFavoritos().collect { favoritos ->
                _estado.update { it.copy(numFavoritos = favoritos.size) }
            }
        }
    }

    // SelectorFoto la llama justo antes de abrir la cámara
    fun crearUriParaCamara(): Uri = repositorioFotoPerfil.crearUriParaCamara()

    // SelectorFoto la llama con la foto hecha o elegida. No hace falta poner la ruta
    // en el estado: la recibe observarFotoPerfil en cuanto se guarda
    fun cambiarFoto(uri: Uri) {
        _estado.update { it.copy(errorFoto = null) }

        viewModelScope.launch {
            val guardada = repositorioFotoPerfil.cambiarFoto(uri)
            if (!guardada) {
                _estado.update { it.copy(errorFoto = R.string.perfil_error_foto) }
            }
        }
    }

    // SelectorFoto la llama al pulsar «Quitar foto». Igual que al cambiarla,
    // no hace falta tocar rutaFoto: llega null por observarFotoPerfil
    fun quitarFoto() {
        _estado.update { it.copy(errorFoto = null) }

        viewModelScope.launch {
            val quitada = repositorioFotoPerfil.quitarFoto()
            if (!quitada) {
                _estado.update { it.copy(errorFoto = R.string.perfil_error_quitar_foto) }
            }
        }
    }

    private fun mostrarError(tipo: ErrorAcceso) {
        val idError = when (tipo) {
            ErrorAcceso.SIN_CONEXION -> R.string.perfil_error_sin_conexion
            // El resto son errores de registro o login: aquí no llegan
            else -> R.string.perfil_error_desconocido
        }
        _estado.update { it.copy(cargando = false, error = idError) }
    }
}