package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.ucam.petworldapplication.datos.local.dao.DaoCacheProducto
import com.ucam.petworldapplication.datos.local.entidades.aEntidadCache
import com.ucam.petworldapplication.datos.local.entidades.aProducto
import com.ucam.petworldapplication.datos.modelo.Producto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementación que lee los productos de Firestore (colección productos).
 * Los datos los cargó el script de scripts/cargar-datos (F3-03).
 *
 * Igual que los animales, cada vez que se descargan se copian en Room,
 * y si Firestore falla (por ejemplo, sin conexión) se devuelve esa copia.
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

    // Lee de Firestore y usa Room como copia de seguridad.
    // - Si Firestore responde: guarda lo descargado en Room y lo devuelve.
    // - Si Firestore falla: devuelve lo guardado en Room.
    // - Si tampoco hay nada guardado: devuelve el error de Firestore.
    // leerDeRoom devuelve null cuando no hay nada guardado
    private suspend fun <T : Any> leerConCache(
        leerDeFirestore: suspend () -> T,
        guardarEnRoom: suspend (T) -> Unit,
        leerDeRoom: suspend () -> T?
    ): Result<T> {
        val deFirestore = leer(leerDeFirestore)

        val descargado = deFirestore.getOrNull()
        if (descargado != null) {
            usarRoom("guardar la caché") { guardarEnRoom(descargado) }
            return deFirestore
        }

        // Si el servidor dice que el producto no existe, no se enseña una copia antigua
        if (deFirestore.exceptionOrNull() is NoSuchElementException) {
            return deFirestore
        }

        val guardado = usarRoom("leer la caché") { leerDeRoom() }
        return if (guardado != null) {
            Log.i(ETIQUETA_LOG, "Firestore no responde: se usan los datos guardados en Room")
            Result.success(guardado)
        } else {
            deFirestore
        }
    }

    // Si Room falla, se apunta en el Logcat y se sigue como si no hubiera caché,
    // para que un problema del móvil no rompa la tienda
    private suspend fun <T> usarRoom(accion: String, operacion: suspend () -> T): T? =
        try {
            operacion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo $accion", e)
            null
        }

    // Ejecuta una lectura y mete su resultado en un Result:
    // success con los datos si va bien, o failure con el error si algo falla
    private suspend fun <T> leer(lectura: suspend () -> T): Result<T> =
        try {
            Result.success(lectura())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudieron leer los datos", e)
            Result.failure(e)
        }

    private companion object {
        const val COLECCION_PRODUCTOS = "productos"
        const val ETIQUETA_LOG = "RepositorioProductos"
    }
}