package com.ucam.petworldapplication.ui.tienda

import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStock
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductosFalso
import com.ucam.petworldapplication.falsos.RepositorioAvisosStockFalso
import com.ucam.petworldapplication.falsos.RepositorioProductosConError
import com.ucam.petworldapplication.tareas.ProgramadorAvisoStock
import com.ucam.petworldapplication.util.ReglaCorrutinas
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de DetalleProductoViewModel (F7-03): carga, producto inexistente, error,
 * aviso de stock y favorito.
 * El idProducto llega por el constructor y no por la ruta, así que no necesita Robolectric.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetalleProductoViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    // Simulado porque el de verdad necesita un Context de Android
    private val programador = mockk<ProgramadorAvisoStock>(relaxed = true)

    private fun crearViewModel(
        idProducto: String,
        repositorio: RepositorioProductos = RepositorioProductosFalso(),
        avisos: RepositorioAvisosStock = RepositorioAvisosStockFalso()
    ) = DetalleProductoViewModel(
        idProducto = idProducto,
        repositorioProductos = repositorio,
        repositorioAvisosStock = avisos,
        programadorAvisoStock = programador
    )

    @Test
    fun `carga el producto y si ya tiene aviso de stock`() = runTest {
        // Dado: un producto agotado con el aviso ya activado
        val viewModel = crearViewModel(
            idProducto = "producto-12",
            avisos = RepositorioAvisosStockFalso(suscritosAlEmpezar = setOf("producto-12"))
        )

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: se ve ese producto y el aviso aparece activado
        val estado = viewModel.estado.value as EstadoDetalleProducto.Exito
        assertEquals("Arnés y correa para gatos", estado.producto.nombre)
        assertEquals(0, estado.producto.stock)
        assertTrue(estado.suscritoAvisoStock)
    }

    @Test
    fun `un producto que no existe se distingue de un error de carga`() = runTest {
        // Dado: un id que no está en la tienda
        val viewModel = crearViewModel("producto-99")

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: se avisa de que no existe
        assertEquals(EstadoDetalleProducto.NoEncontrado, viewModel.estado.value)
    }

    @Test
    fun `si falla la carga se muestra el error`() = runTest {
        // Dado: un repositorio sin conexión
        val viewModel = crearViewModel("producto-12", repositorio = RepositorioProductosConError())

        // Cuando: termina la carga
        advanceUntilIdle()

        // Entonces: la pantalla muestra el error con «Reintentar»
        assertEquals(EstadoDetalleProducto.Error, viewModel.estado.value)
    }

    @Test
    fun `activar el aviso de stock lo guarda y programa la comprobacion`() = runTest {
        // Dado: un producto agotado sin aviso
        val avisos = RepositorioAvisosStockFalso()
        val viewModel = crearViewModel("producto-12", avisos = avisos)
        advanceUntilIdle()

        // Cuando: se pulsa «Avísame cuando haya stock»
        viewModel.alternarSuscripcionStock()
        advanceUntilIdle()

        // Entonces: queda guardado, la pantalla lo sabe y se programa la comprobación
        assertTrue(avisos.estaSuscrito("producto-12"))
        assertTrue((viewModel.estado.value as EstadoDetalleProducto.Exito).suscritoAvisoStock)
        verify(exactly = 1) { programador.programarComprobacionPeriodica() }
    }

    @Test
    fun `desactivar el aviso de stock lo borra sin programar nada`() = runTest {
        // Dado: un producto con el aviso activado
        val avisos = RepositorioAvisosStockFalso(suscritosAlEmpezar = setOf("producto-12"))
        val viewModel = crearViewModel("producto-12", avisos = avisos)
        advanceUntilIdle()

        // Cuando: se vuelve a pulsar el botón
        viewModel.alternarSuscripcionStock()
        advanceUntilIdle()

        // Entonces: el aviso se borra y no se programa ninguna comprobación
        assertFalse(avisos.estaSuscrito("producto-12"))
        assertFalse((viewModel.estado.value as EstadoDetalleProducto.Exito).suscritoAvisoStock)
        verify(exactly = 0) { programador.programarComprobacionPeriodica() }
    }

    @Test
    fun `marcar el producto como favorito actualiza el corazon`() = runTest {
        // Dado: un producto que no es favorito. esFavorito usa stateIn, así que hay que escucharlo
        val viewModel = crearViewModel("producto-12")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.esFavorito.collect {}
        }
        advanceUntilIdle()
        assertFalse(viewModel.esFavorito.value)

        // Cuando: se pulsa el corazón
        viewModel.marcarFavorito(true)
        advanceUntilIdle()

        // Entonces: el corazón aparece marcado
        assertTrue(viewModel.esFavorito.value)
    }
}