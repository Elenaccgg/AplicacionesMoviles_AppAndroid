package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora

/**
 * Contrato para obtener animales y protectoras.
 *
 * Todas las funciones son suspend (se esperan sin bloquear la pantalla) y devuelven
 * Result: si la lectura falla (por ejemplo, sin conexión) el ViewModel recibe el
 * error como valor y puede mostrarlo, en vez de cerrarse la app.
 */
interface RepositorioAnimales
{
    /** Devuelve todas las protectoras. Falla si no se pueden leer los datos. */
    suspend fun obtenerProtectoras(): Result<List<Protectora>>

    /**
     * Devuelve una protectora por su id para poder mostrar sus datos en la ficha del animal.
     * Falla si la protectora no existe o si no se pueden leer los datos.
     */
    suspend fun obtenerProtectora(idProtectora: String): Result<Protectora>

    /**
     * Devuelve los animales disponibles de una protectora.
     * Si la protectora no existe o no tiene animales disponibles, devuelve una lista
     * vacía (no es un error). Falla solo si no se pueden leer los datos.
     */
    suspend fun obtenerAnimalesDeProtectora(idProtectora: String): Result<List<Animal>>

    /**
     * Devuelve un animal por su id, esté o no disponible, para poder abrir su ficha.
     * Falla si el animal no existe o si no se pueden leer los datos.
     */
    suspend fun obtenerAnimal(idAnimal: String): Result<Animal>

    /**
     * Devuelve los animales destacados (destacado = true) que además están
     * disponibles, de todas las protectoras. Es lo que muestra la pantalla de Inicio.
     * Falla solo si no se pueden leer los datos.
     */
    suspend fun obtenerAnimalesDestacados(): Result<List<Animal>>
}
