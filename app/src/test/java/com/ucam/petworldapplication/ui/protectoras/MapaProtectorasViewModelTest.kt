package com.ucam.petworldapplication.ui.protectoras

import androidx.lifecycle.SavedStateHandle
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import com.ucam.petworldapplication.datos.ubicacion.ProveedorUbicacion
import com.ucam.petworldapplication.falsos.RepositorioAnimalesConError
import com.ucam.petworldapplication.util.ReglaCorrutinas
import io.mockk.mockk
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

/**
 * Pruebas unitarias de MapaProtectorasViewModel (F7-03).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class MapaProtectorasViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    private val proveedorUbicacion: ProveedorUbicacion = mockk(relaxed = true)

    private fun crearViewModel(
        idProtectoraInicial: String? = null,
        repositorio: com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales = RepositorioAnimalesFalso()
    ): MapaProtectorasViewModel {
        val parametros = mutableMapOf<String, Any>()
        if (idProtectoraInicial != null) {
            parametros["idProtectora"] = idProtectoraInicial
        }
        return MapaProtectorasViewModel(
            repositorioAnimales = repositorio,
            proveedorUbicacion = proveedorUbicacion,
            savedStateHandle = SavedStateHandle(parametros)
        )
    }

    @Test
    fun `carga de protectoras exitosa muestra la lista y desactiva cargando`() = runTest {
        // Dado: repositorio con protectoras de prueba (Huellas de Murcia y Refugio Canino)
        val viewModel = crearViewModel()

        // Cuando: termina la carga inicial
        advanceUntilIdle()

        // Entonces: el estado contiene las protectoras y no hay error
        val estado = viewModel.estado.value
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertTrue(estado.protectoras.isNotEmpty())
    }

    @Test
    fun `carga de protectoras con id inicial selecciona esa protectora`() = runTest {
        // Dado: se pasa el id de la protectora 01 en la ruta
        val viewModel = crearViewModel(idProtectoraInicial = "protectora-01")

        // Cuando: termina la carga inicial
        advanceUntilIdle()

        // Entonces: la protectora seleccionada es protectora-01
        val estado = viewModel.estado.value
        assertNotNull(estado.protectoraSeleccionada)
        assertEquals("protectora-01", estado.protectoraSeleccionada?.id)
    }

    @Test
    fun `si falla la carga de protectoras se muestra el error`() = runTest {
        // Dado: repositorio con error de red
        val viewModel = crearViewModel(repositorio = RepositorioAnimalesConError())

        // Cuando: termina la carga inicial
        advanceUntilIdle()

        // Entonces: el estado muestra el mensaje de error
        val estado = viewModel.estado.value
        assertFalse(estado.cargando)
        assertNotNull(estado.error)
        assertEquals("Sin conexión", estado.error)
    }
}
