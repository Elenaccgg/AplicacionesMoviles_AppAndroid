package com.ucam.petworldapplication.datos.repositorio

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.ucam.petworldapplication.datos.local.dao.DaoCacheProducto
import com.ucam.petworldapplication.datos.local.entidades.aEntidadCache
import com.ucam.petworldapplication.datos.local.entidades.aProducto
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.datos.remoto.leerConCache
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementación que lee los productos de Firestore (colección productos).
 * Los datos los cargó el script de scripts/cargar-datos (F3-03).
 *
 * Igual que los animales (F3-09), cada vez que se descargan se copian en Room,
 * y si Firestore falla (por ejemplo, sin conexión) se devuelve esa copia.
 * La lógica que decide entre Firestore y Room está en datos/remoto/LecturaConCache.
 * Las pantallas y los ViewModels no notan la diferencia.
 */
class RepositorioProductosFirestore @Inject constructor(
    firestore: FirebaseFirestore,
    private val daoCacheProducto: DaoCacheProducto // Hilt lo entrega con ModuloBaseDatos
) : RepositorioProductos {
    private val coleccionProductos = firestore.collection(COLECCION_PRODUCTOS)

    // Todos los productos, también los agotados: el stock se guarda tal cual
    override suspend fun obtenerProductos(): Result<List<Producto>> =
        leerConCache(
            etiquetaLog = ETIQUETA_LOG,
            leerDeFirestore = {
                coleccionProductos
                    .get(Source.SERVER)
                    .await()
                    .toObjects(Producto::class.java)
            },
            guardarEnRoom = { productos ->
                daoCacheProducto.reemplazarTodos(productos.map { it.aEntidadCache() })
            },
            leerDeRoom = {
                daoCacheProducto.obtenerTodos()
                    .map { it.aProducto() }
                    .takeIf { it.isNotEmpty() }
            }
        )

    override suspend fun obtenerProducto(idProducto: String): Result<Producto> =
        leerConCache(
            etiquetaLog = ETIQUETA_LOG,
            leerDeFirestore = {
                val documento = coleccionProductos.document(idProducto).get(Source.SERVER).await()
                documento.toObject(Producto::class.java)
                    ?: throw NoSuchElementException("No existe el producto $idProducto")
            },
            guardarEnRoom = { producto ->
                daoCacheProducto.guardar(listOf(producto.aEntidadCache()))
            },
            leerDeRoom = {
                daoCacheProducto.obtenerPorId(idProducto)?.aProducto()
            }
        )

    private companion object {
        const val COLECCION_PRODUCTOS = "productos"
        const val ETIQUETA_LOG = "RepositorioProductos"
    }
}