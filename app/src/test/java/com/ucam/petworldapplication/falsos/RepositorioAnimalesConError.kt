package com.ucam.petworldapplication.falsos

import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales

/**
 * Repositorio de animales que siempre falla, como si no hubiera conexión (F7-03).
 * Sirve para probar los mensajes de error y el botón «Reintentar».
 * Para los casos con datos se usa RepositorioAnimalesFalso, que ya está en el código de la app.
 */
class RepositorioAnimalesConError : RepositorioAnimales {

    private val error = Exception("Sin conexión")

    override suspend fun obtenerProtectoras(): Result<List<Protectora>> = Result.failure(error)

    override suspend fun obtenerProtectora(idProtectora: String): Result<Protectora> =
        Result.failure(error)

    override suspend fun obtenerAnimalesDeProtectora(idProtectora: String): Result<List<Animal>> =
        Result.failure(error)

    override suspend fun obtenerAnimal(idAnimal: String): Result<Animal> = Result.failure(error)

    override suspend fun obtenerAnimalesDestacados(): Result<List<Animal>> = Result.failure(error)
}