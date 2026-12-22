package com.ucam.petworldapplication.falsos

import com.google.firebase.Timestamp
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Visita
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.ResultadoCambioVisita
import com.ucam.petworldapplication.datos.repositorio.ResultadoEnvioVisita

/**
 * Repositorio falso de reservas de visitas para pruebas unitarias (F7-03).
 */
class RepositorioVisitasFalso(
    visitasIniciales: List<Visita> = emptyList(),
    var simularSinConexion: Boolean = false,
    var simularError: Boolean = false
) : RepositorioVisitas {

    private val visitas = visitasIniciales.toMutableList()

    override suspend fun crearVisita(
        idAnimal: String,
        idProtectora: String,
        fechaHora: Timestamp
    ): ResultadoEnvioVisita {
        if (simularSinConexion) return ResultadoEnvioVisita.SinConexion
        if (simularError) return ResultadoEnvioVisita.Error

        val idGenerado = "visita-${visitas.size + 1}"
        val nuevaVisita = Visita(
            id = idGenerado,
            idUsuario = "usuario-test",
            idAnimal = idAnimal,
            idProtectora = idProtectora,
            fechaHora = fechaHora,
            estado = EstadoVisita.PROGRAMADA
        )
        visitas.add(nuevaVisita)
        return ResultadoEnvioVisita.Creada(idGenerado)
    }

    override suspend fun obtenerMisVisitas(): Result<List<Visita>> {
        if (simularSinConexion || simularError) {
            return Result.failure(Exception("Error de conexion"))
        }
        return Result.success(visitas.toList())
    }

    override suspend fun obtenerVisita(idVisita: String): Result<Visita> {
        if (simularSinConexion || simularError) {
            return Result.failure(Exception("Error de conexion"))
        }
        val visita = visitas.find { it.id == idVisita }
            ?: return Result.failure(NoSuchElementException("No existe la visita $idVisita"))
        return Result.success(visita)
    }

    override suspend fun cambiarFechaHora(
        idVisita: String,
        fechaHora: Timestamp
    ): ResultadoCambioVisita {
        if (simularSinConexion) return ResultadoCambioVisita.SinConexion
        if (simularError) return ResultadoCambioVisita.Error

        val indice = visitas.indexOfFirst { it.id == idVisita }
        if (indice == -1) return ResultadoCambioVisita.Error

        val actual = visitas[indice]
        if (actual.estado != EstadoVisita.PROGRAMADA || actual.esPasada) {
            return ResultadoCambioVisita.NoModificable
        }

        visitas[indice] = actual.copy(fechaHora = fechaHora)
        return ResultadoCambioVisita.Hecho
    }

    override suspend fun anularVisita(idVisita: String): ResultadoCambioVisita {
        if (simularSinConexion) return ResultadoCambioVisita.SinConexion
        if (simularError) return ResultadoCambioVisita.Error

        val indice = visitas.indexOfFirst { it.id == idVisita }
        if (indice == -1) return ResultadoCambioVisita.Error

        val actual = visitas[indice]
        if (actual.estado != EstadoVisita.PROGRAMADA || actual.esPasada) {
            return ResultadoCambioVisita.NoModificable
        }

        visitas[indice] = actual.copy(estado = EstadoVisita.CANCELADA)
        return ResultadoCambioVisita.Hecho
    }
}
