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
class LoginViewModel @Inject constructor(
    private val repositorioAcceso: RepositorioAcceso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLogin())
    val estado: StateFlow<EstadoLogin> = _estado.asStateFlow()

    // Al escribir en un campo se borra su error, para no dejar un mensaje desfasado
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

    fun iniciarSesion() {
        val actual = _estado.value
        if (actual.cargando) return // Evita la doble pulsación

        val correo = actual.correo.trim()
        val contrasena = actual.contrasena

        val errorCorreo = when {
            correo.isBlank() -> R.string.login_error_correo_vacio
            !esCorreoValido(correo) -> R.string.login_error_correo_no_valido
            else -> null
        }
        // En el login no se comprueba la longitud: eso solo se exige al crear la cuenta
        val errorContrasena =
            if (contrasena.isEmpty()) R.string.login_error_contrasena_vacia else null

        // Si hay algún error, se muestra y no se llama a Firebase
        if (errorCorreo != null || errorContrasena != null) {
            _estado.update {
                it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena)
            }
            return
        }

        _estado.update { it.copy(cargando = true, errorGeneral = null) }

        viewModelScope.launch {
            when (val resultado = repositorioAcceso.iniciarSesion(correo, contrasena)) {
                is ResultadoAcceso.Exito ->
                    _estado.update { it.copy(cargando = false, sesionIniciada = true) }

                is ResultadoAcceso.Error -> mostrarError(resultado.tipo)
            }
        }
    }

    // ---------- Recuperación de contraseña (F2-06) ----------

    fun abrirDialogoRecuperacion() {
        _estado.update {
            it.copy(
                mostrarDialogoRecuperacion = true,
                correoRecuperacion = it.correo.trim(),
                errorCorreoRecuperacion = null,
                recuperacionEnviada = false
            )
        }
    }

    fun cerrarDialogoRecuperacion() {
        _estado.update {
            it.copy(
                mostrarDialogoRecuperacion = false,
                enviandoRecuperacion = false,
                recuperacionEnviada = false
            )
        }
    }

    fun alCambiarCorreoRecuperacion(correo: String) {
        _estado.update {
            it.copy(
                correoRecuperacion = correo,
                errorCorreoRecuperacion = null
            )
        }
    }

    fun enviarCorreoRecuperacion() {
        val actual = _estado.value
        if (actual.enviandoRecuperacion) return

        val correo = actual.correoRecuperacion.trim()
        val error = when {
            correo.isBlank() -> R.string.login_error_correo_vacio
            !esCorreoValido(correo) -> R.string.login_error_correo_no_valido
            else -> null
        }

        if (error != null) {
            _estado.update { it.copy(errorCorreoRecuperacion = error) }
            return
        }

        _estado.update { it.copy(enviandoRecuperacion = true, errorCorreoRecuperacion = null) }

        viewModelScope.launch {
            when (val resultado = repositorioAcceso.enviarCorreoRecuperacion(correo)) {
                is ResultadoAcceso.Exito -> {
                    _estado.update {
                        it.copy(
                            enviandoRecuperacion = false,
                            recuperacionEnviada = true
                        )
                    }
                }
                is ResultadoAcceso.Error -> {
                    val idError = when (resultado.tipo) {
                        ErrorAcceso.SIN_CONEXION -> R.string.login_error_sin_conexion
                        ErrorAcceso.DEMASIADOS_INTENTOS -> R.string.login_error_demasiados_intentos
                        ErrorAcceso.CORREO_NO_VALIDO -> R.string.login_error_correo_no_valido
                        else -> R.string.login_error_desconocido
                    }
                    _estado.update {
                        it.copy(
                            enviandoRecuperacion = false,
                            errorCorreoRecuperacion = idError
                        )
                    }
                }
            }
        }
    }

    // En el login todos los errores de Firebase se muestran como error general
    private fun mostrarError(tipo: ErrorAcceso) {
        val idError = when (tipo) {
            ErrorAcceso.CREDENCIALES_INCORRECTAS -> R.string.login_error_credenciales
            ErrorAcceso.DEMASIADOS_INTENTOS -> R.string.login_error_demasiados_intentos
            ErrorAcceso.SIN_CONEXION -> R.string.login_error_sin_conexion
            // Estos solo los devuelve el registro: el login nunca los recibe
            ErrorAcceso.CORREO_YA_REGISTRADO,
            ErrorAcceso.CORREO_NO_VALIDO,
            ErrorAcceso.CONTRASENA_DEBIL,
            ErrorAcceso.DESCONOCIDO -> R.string.login_error_desconocido
        }
        _estado.update { it.copy(cargando = false, errorGeneral = idError) }
    }
}
