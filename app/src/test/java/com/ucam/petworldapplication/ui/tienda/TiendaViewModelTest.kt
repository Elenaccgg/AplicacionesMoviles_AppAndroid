package com.ucam.petworldapplication.ui.tienda

import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductosFalso
import com.ucam.petworldapplication.falsos.RepositorioProductosConError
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

/**
 * Pruebas de TiendaViewModel (F7-03): carga, filtros, favoritos y error.
 * No lee la ruta, así que no necesita Robolectric.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TiendaViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    // Como la pantalla: escucha el estado y los favoritos mientras dura la prueba
    private fun TestScope.escucharEstado(viewModel: TiendaViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.estado.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.idsFavoritos.collect {}
        }
    }

    @Test
    fun `carga todos los productos, tambien los agotados`() = runTest {
        // Dado: una tienda con cuatro productos, uno de ellos agotado (producto-12)
        val viewModel = TiendaViewModel(RepositorioProductosFalso())
        escucharEstado(viewModel)

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: se ven los cuatro
        val estado = viewModel.estado.value as EstadoTienda.Exito
        assertEquals(
            listOf("producto-01", "producto-08", "producto-12", "producto-13"),
            estado.productos.map { it.id }
        )
        assertFalse(estado.tiendaSinProductos)
    }

    @Test
    fun `filtrar por gato incluye los productos validos para cualquier animal`() = runTest {
        // Dado: la tienda cargada. La toalla (producto-13) no tiene tipo de animal
        val viewModel = TiendaViewModel(RepositorioProductosFalso())
        escucharEstado(viewModel)
        advanceUntilIdle()

        // Cuando: se filtra por gatos
        viewModel.alternarTipoAnimal(Especie.GATO)
        advanceUntilIdle()

        // Entonces: salen los dos de gato y la toalla, pero no el pienso de perro
        val estado = viewModel.estado.value as EstadoTienda.Exito
        assertEquals(
            listOf("producto-08", "producto-12", "producto-13"),
            estado.productos.map { it.id }
        )
    }

    @Test
    fun `unos filtros sin resultados no son una tienda vacia y se pueden limpiar`() = runTest {
        // Dado: la tienda cargada, sin ningún juguete para perros
        val viewModel = TiendaViewModel(RepositorioProductosFalso())
        escucharEstado(viewModel)
        advanceUntilIdle()

        // Cuando: se combinan los filtros de perro y juguetes
        viewModel.alternarTipoAnimal(Especie.PERRO)
        viewModel.alternarCategoria(CategoriaProducto.JUGUETES)
        advanceUntilIdle()

        // Entonces: no hay resultados, pero la tienda sí tiene productos
        val filtrado = viewModel.estado.value as EstadoTienda.Exito
        assertTrue(filtrado.productos.isEmpty())
        assertFalse(filtrado.tiendaSinProductos)
        assertEquals(2, filtrado.filtros.numeroActivos)

        // Cuando: se limpian los filtros
        viewModel.limpiarFiltros()
        advanceUntilIdle()

        // Entonces: vuelven a verse los cuatro productos
        val limpio = viewModel.estado.value as EstadoTienda.Exito
        assertEquals(4, limpio.productos.size)
        assertFalse(limpio.filtros.hayAlguno)
    }

    @Test
    fun `marcar y desmarcar un favorito actualiza los corazones`() = runTest {
        // Dado: la tienda cargada y sin favoritos
        val viewModel = TiendaViewModel(RepositorioProductosFalso())
        escucharEstado(viewModel)
        advanceUntilIdle()
        assertTrue(viewModel.idsFavoritos.value.isEmpty())

        // Cuando: se marca un producto
        viewModel.marcarFavorito("producto-08", esFavorito = true)
        advanceUntilIdle()

        // Entonces: su id está entre los favoritos
        assertEquals(setOf("producto-08"), viewModel.idsFavoritos.value)

        // Cuando: se desmarca
        viewModel.marcarFavorito("producto-08", esFavorito = false)
        advanceUntilIdle()

        // Entonces: ya no hay favoritos
        assertTrue(viewModel.idsFavoritos.value.isEmpty())
    }

    @Test
    fun `si falla la carga se muestra el error`() = runTest {
        // Dado: un repositorio sin conexión
        val viewModel = TiendaViewModel(RepositorioProductosConError())
        escucharEstado(viewModel)

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: la pantalla muestra el error con «Reintentar»
        assertEquals(EstadoTienda.Error, viewModel.estado.value)
    }
}