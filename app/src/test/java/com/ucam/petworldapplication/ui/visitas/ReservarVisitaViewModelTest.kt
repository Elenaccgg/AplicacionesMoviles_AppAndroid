package com.ucam.petworldapplication.ui.visitas

import androidx.lifecycle.SavedStateHandle
import com.ucam.petworldapplication.R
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar
import java.util.TimeZone

/**
 * Pruebas unitarias de ReservarVisitaViewModel (F7-03).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ReservarVisitaViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    private val programadorRecordatorio: ProgramadorRecordatorioVisitas = mockk(relaxed = true)

    private fun crearViewModel(
        idAnimal: String = "animal-01",
        idVisita: String? = null,
        repositorioVisitas: RepositorioVisitasFalso = RepositorioVisitasFalso()
    ): ReservarVisitaViewModel {
        val parametros = mutableMapOf<String, Any>("idAnimal" to idAnimal)
        if (idVisita != null) {
            parametros["idVisita"] = idVisita
        }
        return ReservarVisitaViewModel(
            savedStateHandle = SavedStateHandle(parametros),
            repositorioAnimales = RepositorioAnimalesFalso(),
            repositorioVisitas = repositorioVisitas,
            programadorRecordatorioVisitas = programadorRecordatorio
        )
    }

    private fun obtenerMillisPasadoManana00(): Long {
        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.DAY_OF_YEAR, 2)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return utcCalendar.timeInMillis
    }

    @Test
    fun `reserva exitosa de visita programa el recordatorio y guarda la visita`() = runTest {
        // Dado: seleccionamos fecha futura (pasado mañana) y hora 11:30
        val repositorioVisitas = RepositorioVisitasFalso()
        val viewModel = crearViewModel(repositorioVisitas = repositorioVisitas)
        advanceUntilIdle()

        viewModel.alSeleccionarFecha(obtenerMillisPasadoManana00())
        viewModel.alSeleccionarHora(11, 30)

        // Cuando: se confirma la reserva
        viewModel.confirmarReserva()
        advanceUntilIdle()

        // Entonces: la visita se guarda en el repositorio y se programa el recordatorio
        val estado = viewModel.estado.value
        assertTrue(estado.visitaGuardada)
        assertNull(estado.errorEnvio)
        assertNull(estado.errorFechaHora)

        val creadas = repositorioVisitas.obtenerMisVisitas().getOrNull()
        assertNotNull(creadas)
        assertEquals(1, creadas?.size)

        verify { programadorRecordatorio.programarRecordatorio(any(), any(), any()) }
    }

    @Test
    fun `intentar reservar para una fecha u hora pasada muestra un error`() = runTest {
        // Dado: fecha de hace dos días
        val viewModel = crearViewModel()
        advanceUntilIdle()

        val haceDosDiasMillis = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -2) }.timeInMillis
        viewModel.alSeleccionarFecha(haceDosDiasMillis)
        viewModel.alSeleccionarHora(10, 0)

        // Cuando: se intenta confirmar la reserva
        viewModel.confirmarReserva()
        advanceUntilIdle()

        // Entonces: se muestra el error de fecha pasada y no se guarda la visita
        val estado = viewModel.estado.value
        assertFalse(estado.visitaGuardada)
        assertEquals(R.string.visitas_error_fecha_pasada, estado.errorFechaHora)
    }

    @Test
    fun `error de red al enviar la visita muestra mensaje de sin conexion`() = runTest {
        // Dado: repositorio con simulación sin conexión
        val repositorioFalso = RepositorioVisitasFalso(simularSinConexion = true)
        val viewModel = crearViewModel(repositorioVisitas = repositorioFalso)
        advanceUntilIdle()

        viewModel.alSeleccionarFecha(obtenerMillisPasadoManana00())
        viewModel.alSeleccionarHora(12, 0)

        // Cuando: se confirma la reserva sin conexión
        viewModel.confirmarReserva()
        advanceUntilIdle()

        // Entonces: se muestra el mensaje de error de sin conexión
        val estado = viewModel.estado.value
        assertFalse(estado.visitaGuardada)
        assertEquals(R.string.visitas_error_sin_conexion, estado.errorEnvio)
    }
}
