package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.ucam.petworldapplication.datos.local.dao.DaoCacheProducto
import com.ucam.petworldapplication.datos.local.dao.DaoProductoFavorito
import com.ucam.petworldapplication.datos.local.entidades.EntidadProductoFavorito
import com.ucam.petworldapplication.datos.local.entidades.aEntidadCache
import com.ucam.petworldapplication.datos.local.entidades.aProducto
import com.ucam.petworldapplication.datos.local.usarRoom
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.datos.remoto.leerConCache
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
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
 * Los favoritos (F6-06) se guardan solo en Room, con el idUsuario de la sesión.
 */
class RepositorioProductosFirestore @Inject constructor(
    firestore: FirebaseFirestore,
    private val daoCacheProducto: DaoCacheProducto, // Hilt lo entrega con ModuloBaseDatos
    private val daoProductoFavorito: DaoProductoFavorito, // Hilt lo entrega con ModuloBaseDatos
    private val repositorioAcceso: RepositorioAcceso // para saber qué usuario tiene la sesión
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

    // ---------- Favoritos ----------

    // flatMapLatest: cada vez que cambia el usuario (inicia o cierra sesión),
    // deja de mirar los favoritos del anterior y pasa a mirar los del nuevo
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarEsFavorito(idProducto: String): Flow<Boolean> =
        repositorioAcceso.idUsuarioActual
            .flatMapLatest { idUsuario ->
                if (idUsuario == null) {
                    flowOf(false)
                } else {
                    daoProductoFavorito.observarEsFavorito(idUsuario, idProducto)
                }
            }
            // Si Room falla, el corazón sale vacío en vez de cerrarse la app
            .catch { e ->
                Log.w(ETIQUETA_LOG, "No se pudo leer si el producto es favorito", e)
                emit(false)
            }

    override suspend fun marcarFavorito(idProducto: String, esFavorito: Boolean) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        usarRoom(ETIQUETA_LOG, "guardar el favorito") {
            if (esFavorito) {
                daoProductoFavorito.anadir(
                    EntidadProductoFavorito(idUsuario = idUsuario, idProducto = idProducto)
                )
            } else {
                daoProductoFavorito.quitar(idUsuario, idProducto)
            }
        }
    }

    // Si Room falla, el error sigue hasta el ViewModel, que mostrará el estado de error
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarFavoritos(): Flow<List<Producto>> =
        repositorioAcceso.idUsuarioActual
            .flatMapLatest { idUsuario ->
                if (idUsuario == null) {
                    flowOf(emptyList())
                } else {
                    daoProductoFavorito.observarProductosFavoritos(idUsuario)
                        .map { entidades -> entidades.map { it.aProducto() } }
                }
            }

    private companion object {
        const val COLECCION_PRODUCTOS = "productos"
        const val ETIQUETA_LOG = "RepositorioProductos"
    }
}