package com.ucam.petworldapplication.ui.solicitudes

import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import com.ucam.petworldapplication.falsos.RepositorioSolicitudesFalso
import com.ucam.petworldapplication.util.ReglaCorrutinas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de MisSolicitudesViewModel (F7-03): carga de la lista y cancelación.
 * No lee la ruta, así que no necesita Robolectric.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MisSolicitudesViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    // Una pendiente para Bruno, una aceptada para Salem y una de un animal que ya no existe
    private fun solicitudesDePrueba() = listOf(
        Solicitud(id = "solicitud-1", idAnimal = "animal-01", estado = EstadoSolicitud.PENDIENTE),
        Solicitud(id = "solicitud-2", idAnimal = "animal-11", estado = EstadoSolicitud.ACEPTADA),
        Solicitud(id = "solicitud-3", idAnimal = "animal-borrado", estado = EstadoSolicitud.RECHAZADA)
    )

    private fun crearViewModel(repositorio: RepositorioSolicitudesFalso) =
        MisSolicitudesViewModel(
            repositorioSolicitudes = repositorio,
            repositorioAnimales = RepositorioAnimalesFalso()
        )

    // Estado de una solicitud dentro de la lista que ve el usuario
    private fun EstadoMisSolicitudes.Exito.estadoDe(idSolicitud: String) =
        solicitudes.first { it.solicitud.id == idSolicitud }.solicitud.estado

    @Test
    fun `carga las solicitudes con el nombre de su animal`() = runTest {
        // Dado: tres solicitudes guardadas
        val viewModel = crearViewModel(RepositorioSolicitudesFalso(solicitudesDePrueba()))

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: salen las tres, con su animal. Si el animal ya no existe, la solicitud
        // se muestra igual, sin animal
        val estado = viewModel.estado.value as EstadoMisSolicitudes.Exito
        assertEquals(listOf("solicitud-1", "solicitud-2", "solicitud-3"), estado.solicitudes.map { it.solicitud.id })
        assertEquals("Bruno", estado.solicitudes[0].animal?.nombre)
        assertEquals("Salem", estado.solicitudes[1].animal?.nombre)
        assertNull(estado.solicitudes[2].animal)
    }

    @Test
    fun `si falla la carga se muestra el error`() = runTest {
        // Dado: sin conexión
        val viewModel = crearViewModel(RepositorioSolicitudesFalso(solicitudesDePrueba(), sinConexion = true))

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: la pantalla muestra el error con «Reintentar»
        assertEquals(EstadoMisSolicitudes.Error, viewModel.estado.value)
    }

    @Test
    fun `cancelar una solicitud pendiente la marca como cancelada`() = runTest {
        // Dado: la lista cargada
        val repositorio = RepositorioSolicitudesFalso(solicitudesDePrueba())
        val viewModel = crearViewModel(repositorio)
        advanceUntilIdle()

        // Cuando: se cancela la pendiente
        viewModel.cancelarSolicitud("solicitud-1")
        advanceUntilIdle()

        // Entonces: se guarda como cancelada y la lista se actualiza sin volver a cargarla
        val estado = viewModel.estado.value as EstadoMisSolicitudes.Exito
        assertEquals(EstadoSolicitud.CANCELADA, estado.estadoDe("solicitud-1"))
        assertEquals(EstadoSolicitud.CANCELADA, repositorio.solicitudes.first { it.id == "solicitud-1" }.estado)
        assertNull(estado.idCancelando)
        assertNull(estado.errorCancelar)
    }

    @Test
    fun `no se puede cancelar una solicitud que ya no esta pendiente`() = runTest {
        // Dado: la lista cargada
        val viewModel = crearViewModel(RepositorioSolicitudesFalso(solicitudesDePrueba()))
        advanceUntilIdle()

        // Cuando: se intenta cancelar la aceptada
        viewModel.cancelarSolicitud("solicitud-2")
        advanceUntilIdle()

        // Entonces: se avisa y sigue aceptada
        val estado = viewModel.estado.value as EstadoMisSolicitudes.Exito
        assertEquals(R.string.mis_solicitudes_error_no_modificable, estado.errorCancelar)
        assertEquals(EstadoSolicitud.ACEPTADA, estado.estadoDe("solicitud-2"))
    }

    @Test
    fun `sin conexion al cancelar se avisa y la solicitud sigue pendiente`() = runTest {
        // Dado: la lista cargada, y después se pierde la conexión
        val repositorio = RepositorioSolicitudesFalso(solicitudesDePrueba())
        val viewModel = crearViewModel(repositorio)
        advanceUntilIdle()
        repositorio.sinConexion = true

        // Cuando: se intenta cancelar la pendiente
        viewModel.cancelarSolicitud("solicitud-1")
        advanceUntilIdle()

        // Entonces: sale el error de conexión y no cambia nada
        val estado = viewModel.estado.value as EstadoMisSolicitudes.Exito
        assertEquals(R.string.mis_solicitudes_error_sin_conexion, estado.errorCancelar)
        assertEquals(EstadoSolicitud.PENDIENTE, estado.estadoDe("solicitud-1"))
        assertNull(estado.idCancelando)
    }
}