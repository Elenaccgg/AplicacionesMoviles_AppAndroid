package com.ucam.petworldapplication.datos.remoto

import com.ucam.petworldapplication.datos.local.dao.DaoCacheProducto
import com.ucam.petworldapplication.datos.local.entidades.aEntidadCache
import com.ucam.petworldapplication.datos.local.entidades.aProducto
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.falsos.DaoCacheProductoFalso
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la caché de productos (F7-03): cuándo se usa Firestore y cuándo la copia de Room.
 *
 * Se prueba leerConCache, que es donde se toma esa decisión, con las mismas operaciones
 * que RepositorioProductosFirestore. Firestore se sustituye por una función que devuelve
 * productos o lanza un error, y Room por DaoCacheProductoFalso.
 */
class LecturaConCacheTest {

    private val pienso = Producto(
        id = "producto-01",
        nombre = "Pienso adulto para perro",
        descripcion = "Saco de 3 kg.",
        precio = 24.9,
        categoria = CategoriaProducto.ALIMENTACION,
        tipoAnimal = Especie.PERRO,
        imagen = "https://ejemplo.com/pienso.jpg",
        stock = 40
    )

    // Sin tipo de animal, para comprobar que el null también se guarda y se recupera
    private val toalla = Producto(
        id = "producto-13",
        nombre = "Toalla de secado rápido",
        descripcion = "Toalla de microfibra.",
        precio = 9.9,
        categoria = CategoriaProducto.HIGIENE,
        tipoAnimal = null,
        imagen = "https://ejemplo.com/toalla.jpg",
        stock = 0
    )

    // Igual que obtenerProductos() en RepositorioProductosFirestore
    private suspend fun leerProductos(
        dao: DaoCacheProducto,
        leerDeFirestore: suspend () -> List<Producto>
    ): Result<List<Producto>> = leerConCache(
        etiquetaLog = "Prueba",
        leerDeFirestore = leerDeFirestore,
        guardarEnRoom = { productos -> dao.reemplazarTodos(productos.map { it.aEntidadCache() }) },
        leerDeRoom = { dao.obtenerTodos().map { it.aProducto() }.takeIf { it.isNotEmpty() } }
    )

    @Test
    fun `con conexion devuelve lo de Firestore y sustituye la copia de Room`() = runTest {
        // Dado: Room tiene la toalla de una descarga anterior
        val dao = DaoCacheProductoFalso()
        dao.guardar(listOf(toalla.aEntidadCache()))

        // Cuando: Firestore responde solo con el pienso
        val resultado = leerProductos(dao) { listOf(pienso) }

        // Entonces: se devuelve el pienso, y en Room ya no queda la toalla
        assertEquals(listOf(pienso), resultado.getOrNull())
        assertEquals(listOf(pienso), dao.obtenerTodos().map { it.aProducto() })
    }

    @Test
    fun `sin conexion devuelve la copia guardada en Room`() = runTest {
        // Dado: Room tiene los dos productos
        val dao = DaoCacheProductoFalso()
        dao.guardar(listOf(pienso.aEntidadCache(), toalla.aEntidadCache()))

        // Cuando: Firestore falla
        val resultado = leerProductos(dao) { throw Exception("Sin conexión") }

        // Entonces: se devuelven los guardados, con todos sus campos iguales
        assertEquals(listOf(pienso, toalla), resultado.getOrNull())
    }

    @Test
    fun `sin conexion y sin copia devuelve el error de Firestore`() = runTest {
        // Dado: Room está vacío
        val dao = DaoCacheProductoFalso()

        // Cuando: Firestore falla
        val resultado = leerProductos(dao) { throw Exception("Sin conexión") }

        // Entonces: llega el error de Firestore
        assertTrue(resultado.isFailure)
        assertEquals("Sin conexión", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun `si el producto ya no existe no se usa la copia antigua`() = runTest {
        // Dado: el pienso sigue guardado en Room
        val dao = DaoCacheProductoFalso()
        dao.guardar(listOf(pienso.aEntidadCache()))

        // Cuando: Firestore responde que no existe
        val resultado = leerProductos(dao) { throw NoSuchElementException("No existe") }

        // Entonces: se devuelve el error y no el producto antiguo
        assertTrue(resultado.exceptionOrNull() is NoSuchElementException)
    }

    @Test
    fun `si Room falla se devuelve igualmente lo de Firestore`() = runTest {
        // Dado: Room no funciona
        val dao = DaoCacheProductoFalso(falla = true)

        // Cuando: Firestore responde
        val resultado = leerProductos(dao) { listOf(pienso) }

        // Entonces: el usuario ve los productos aunque no se hayan podido guardar
        assertEquals(listOf(pienso), resultado.getOrNull())
    }
}