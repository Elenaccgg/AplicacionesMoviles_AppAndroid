package com.ucam.petworldapplication.ui.acceso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.repositorio.ErrorAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.ResultadoAcceso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val repositorioAcceso: RepositorioAcceso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRegistro())
    val estado: StateFlow<EstadoRegistro> = _estado.asStateFlow()

    // Al escribir en un campo se borra su error, para no dejar un mensaje desfasado
    fun alCambiarNombre(nombre: String) {
        _estado.update { it.copy(nombre = nombre, errorNombre = null, errorGeneral = null) }
    }

    fun alCambiarCorreo(correo: String) {
        _estado.update { it.copy(correo = correo, errorCorreo = null, errorGeneral = null) }
    }

    fun alCambiarContrasena(contrasena: String) {
        _estado.update {
            it.copy(
                contrasena = contrasena,
                errorContrasena = null,
                errorGeneral = null
            )
        }
    }

    fun registrar() {
        val actual = _estado.value
        if (actual.cargando) return // Evita la doble pulsación

        val nombre = actual.nombre.trim()
        val correo = actual.correo.trim()
        val contrasena = actual.contrasena

        val errorNombre = if (nombre.isBlank()) R.string.registro_error_nombre_vacio else null
        val errorCorreo = when {
            correo.isBlank() -> R.string.registro_error_correo_vacio
            !esCorreoValido(correo) -> R.string.registro_error_correo_no_valido
            else -> null
        }
        val errorContrasena = when {
            contrasena.isEmpty() -> R.string.registro_error_contrasena_vacia
            contrasena.length < LONGITUD_MINIMA_CONTRASENA -> R.string.registro_error_contrasena_corta
            else -> null
        }

        // Si hay algún error, se muestra y no se llama a Firebase
        if (errorNombre != null || errorCorreo != null || errorContrasena != null) {
            _estado.update {
                it.copy(
                    errorNombre = errorNombre,
                    errorCorreo = errorCorreo,
                    errorContrasena = errorContrasena
                )
            }
            return
        }

        _estado.update { it.copy(cargando = true, errorGeneral = null) }

        viewModelScope.launch {
            when (val resultado = repositorioAcceso.registrar(nombre, correo, contrasena)) {
                is ResultadoAcceso.Exito ->
                    _estado.update { it.copy(cargando = false, registroCompletado = true) }

                is ResultadoAcceso.Error -> mostrarError(resultado.tipo)
            }
        }
    }

    // Los errores de un campo se muestran bajo ese campo; el resto, como error general
    private fun mostrarError(tipo: ErrorAcceso) {
        _estado.update {
            when (tipo) {
                ErrorAcceso.CORREO_YA_REGISTRADO ->
                    it.copy(
                        cargando = false,
                        errorCorreo = R.string.registro_error_correo_ya_registrado
                    )

                ErrorAcceso.CORREO_NO_VALIDO ->
                    it.copy(
                        cargando = false,
                        errorCorreo = R.string.registro_error_correo_no_valido
                    )

                ErrorAcceso.CONTRASENA_DEBIL ->
                    it.copy(
                        cargando = false,
                        errorContrasena = R.string.registro_error_contrasena_corta
                    )

                ErrorAcceso.SIN_CONEXION ->
                    it.copy(cargando = false, errorGeneral = R.string.registro_error_sin_conexion)

                ErrorAcceso.DESCONOCIDO ->
                    it.copy(cargando = false, errorGeneral = R.string.registro_error_desconocido)
            }
        }
    }

    private fun esCorreoValido(correo: String): Boolean = REGEX_CORREO.matches(correo)

    private companion object {
        const val LONGITUD_MINIMA_CONTRASENA = 6
        val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}