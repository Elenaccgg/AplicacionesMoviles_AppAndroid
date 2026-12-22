package com.ucam.petworldapplication.ui.visitas

import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Visita
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import com.ucam.petworldapplication.falsos.RepositorioVisitasFalso
import com.ucam.petworldapplication.tareas.ProgramadorRecordatorioVisitas
import com.ucam.petworldapplication.util.ReglaCorrutinas
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Date

/**
 * Pruebas unitarias de MisVisitasViewModel (F7-03).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MisVisitasViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    private val programadorRecordatorio: ProgramadorRecordatorioVisitas = mockk(relaxed = true)

    private fun crearVisitaTest(
        id: String,
        diasOffset: Int,
        estado: EstadoVisita = EstadoVisita.PROGRAMADA
    ): Visita {
        val fechaMillis = System.currentTimeMillis() + (diasOffset * 86_400_000L)
        return Visita(
            id = id,
            idUsuario = "usuario-test",
            idAnimal = "animal-01",
            idProtectora = "protectora-01",
            fechaHora = Timestamp(Date(fechaMillis)),
            estado = estado
        )
    }

    @Test
    fun `carga de mis visitas separa correctamente proximas y anteriores`() = runTest {
        // Dado: una visita próxima (en 3 días) y una visita pasada (hace 2 días)
        val proxima = crearVisitaTest("v1", 3, EstadoVisita.PROGRAMADA)
        val pasada = crearVisitaTest("v2", -2, EstadoVisita.PROGRAMADA)

        val repositorioFalso = RepositorioVisitasFalso(listOf(proxima, pasada))
        val viewModel = MisVisitasViewModel(
            repositorioVisitas = repositorioFalso,
            repositorioAnimales = RepositorioAnimalesFalso(),
            programadorRecordatorioVisitas = programadorRecordatorio
        )

        // Cuando: termina la carga inicial de visitas
        advanceUntilIdle()

        // Entonces: la lista se divide en próximas y anteriores
        val estado = viewModel.estado.value as EstadoMisVisitas.Exito
        assertEquals(1, estado.proximas.size)
        assertEquals("v1", estado.proximas.first().visita.id)

        assertEquals(1, estado.anteriores.size)
        assertEquals("v2", estado.anteriores.first().visita.id)
    }

    @Test
    fun `anular visita cancela el recordatorio y recarga la lista`() = runTest {
        // Dado: una visita futura programada
        val proxima = crearVisitaTest("v1", 2, EstadoVisita.PROGRAMADA)
        val repositorioFalso = RepositorioVisitasFalso(listOf(proxima))
        val viewModel = MisVisitasViewModel(
            repositorioVisitas = repositorioFalso,
            repositorioAnimales = RepositorioAnimalesFalso(),
            programadorRecordatorioVisitas = programadorRecordatorio
        )
        advanceUntilIdle()

        // Cuando: se anula la visita
        viewModel.anularVisita("v1")
        advanceUntilIdle()

        // Entonces: el recordatorio se cancela y el mensaje de confirmación se muestra
        assertEquals(R.string.mis_visitas_anulada, viewModel.mensaje.value)
        verify { programadorRecordatorio.cancelarRecordatorio("v1") }

        val estado = viewModel.estado.value as EstadoMisVisitas.Exito
        assertTrue(estado.proximas.isEmpty())
        assertEquals(1, estado.anteriores.size)
        assertEquals(EstadoVisita.CANCELADA, estado.anteriores.first().visita.estado)
    }
}
