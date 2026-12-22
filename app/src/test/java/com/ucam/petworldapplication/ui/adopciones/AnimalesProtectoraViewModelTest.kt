package com.ucam.petworldapplication.ui.adopciones

import androidx.lifecycle.SavedStateHandle
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import com.ucam.petworldapplication.falsos.RepositorioAnimalesConError
import com.ucam.petworldapplication.util.ReglaCorrutinas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Pruebas de AnimalesProtectoraViewModel (F7-03).
 *
 * Sirven también de ejemplo para el resto de pruebas de ViewModels:
 * - La ruta se pasa con un SavedStateHandle hecho a mano, con el mismo nombre que el
 *   parámetro de la ruta (`idProtectora`).
 * - `toRoute()` convierte los datos de la ruta en un Bundle de Android, que en una prueba normal
 *   está vacío. Por eso las pruebas de ViewModels que leen la ruta se ejecutan con Robolectric
 *   (`@RunWith(RobolectricTestRunner::class)`), que da un Android simulado sin emulador.
 *   Los que no leen la ruta (por ejemplo, TiendaViewModel) no lo necesitan y van más rápido.
 * - El estado usa `stateIn(WhileSubscribed)`, así que solo se calcula mientras alguien lo
 *   escucha: `escucharEstado` hace de pantalla.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AnimalesProtectoraViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    private fun crearViewModel(
        idProtectora: String,
        repositorio: RepositorioAnimales = RepositorioAnimalesFalso()
    ) = AnimalesProtectoraViewModel(
        savedStateHandle = SavedStateHandle(mapOf("idProtectora" to idProtectora)),
        repositorioAnimales = repositorio
    )

    // Como la pantalla: escucha el estado mientras dura la prueba
    private fun TestScope.escucharEstado(viewModel: AnimalesProtectoraViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.estado.collect {}
        }
    }

    @Test
    fun `carga solo los animales disponibles de la protectora de la ruta`() = runTest {
        // Dado: la protectora 01 tiene a Bruno y Thor disponibles, y a Greta no disponible
        val viewModel = crearViewModel("protectora-01")
        escucharEstado(viewModel)

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: se ven Bruno y Thor, y ningún animal de otra protectora
        val estado = viewModel.estado.value as EstadoAnimalesProtectora.Exito
        assertEquals(listOf("Bruno", "Thor"), estado.animales.map { it.nombre })
        assertTrue(estado.animales.all { it.idProtectora == "protectora-01" })
        assertFalse(estado.protectoraSinAnimales)
    }

    @Test
    fun `una protectora sin animales se distingue de unos filtros sin resultados`() = runTest {
        // Dado: la protectora 04 no tiene animales
        val viewModel = crearViewModel("protectora-04")
        escucharEstado(viewModel)

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: la pantalla sabe que es la protectora la que está vacía
        val estado = viewModel.estado.value as EstadoAnimalesProtectora.Exito
        assertTrue(estado.animales.isEmpty())
        assertTrue(estado.protectoraSinAnimales)
    }

    @Test
    fun `filtrar por una especie que no tiene deja la lista vacia sin protectora vacia`() = runTest {
        // Dado: la protectora 01 solo tiene perros disponibles
        val viewModel = crearViewModel("protectora-01")
        escucharEstado(viewModel)
        advanceUntilIdle()

        // Cuando: se filtra por gatos
        viewModel.alternarEspecie(Especie.GATO)
        advanceUntilIdle()

        // Entonces: no hay resultados, pero la protectora sí tiene animales
        val estado = viewModel.estado.value as EstadoAnimalesProtectora.Exito
        assertTrue(estado.animales.isEmpty())
        assertFalse(estado.protectoraSinAnimales)
        assertEquals(setOf(Especie.GATO), estado.filtros.especies)
    }

    @Test
    fun `si falla la carga se muestra el error`() = runTest {
        // Dado: un repositorio sin conexión
        val viewModel = crearViewModel("protectora-01", RepositorioAnimalesConError())
        escucharEstado(viewModel)

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: la pantalla muestra el error con «Reintentar»
        assertEquals(EstadoAnimalesProtectora.Error, viewModel.estado.value)
    }
}