package com.ucam.petworldapplication.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.repositorio.ErrorAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.ResultadoPerfil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val repositorioAcceso: RepositorioAcceso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoPerfil())
    val estado: StateFlow<EstadoPerfil> = _estado.asStateFlow()

    // Se carga al crear el ViewModel. Al girar la pantalla el ViewModel sigue vivo,
    // asi que no se vuelve a pedir a Firestore
    init {
        cargarPerfil()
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

    private fun mostrarError(tipo: ErrorAcceso) {
        val idError = when (tipo) {
            ErrorAcceso.SIN_CONEXION -> R.string.perfil_error_sin_conexion
            // El resto son errores de registro o login: aquí no llegan
            else -> R.string.perfil_error_desconocido
        }
        _estado.update { it.copy(cargando = false, error = idError) }
    }
}