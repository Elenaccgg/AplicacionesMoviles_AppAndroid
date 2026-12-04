package com.ucam.petworldapplication.datos.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano

/**
 * Copia en el móvil de un animal descargado de Firestore (tabla cache_animales).
 *
 * Tiene los mismos campos que Animal. No lleva idUsuario porque el catálogo
 * es igual para todos los usuarios.
 */
@Entity(tableName = "cache_animales")
data class EntidadCacheAnimal(
    @PrimaryKey val id: String,
    val nombre: String,
    val especie: Especie,
    val raza: String,
    val edadMeses: Int,
    val tamano: Tamano,
    val sexo: Sexo,
    val descripcion: String,
    val caracter: String,
    val estadoSalud: String,
    val fotos: List<String>,
    val idProtectora: String,
    val disponible: Boolean,
    val destacado: Boolean
)

// Animal (lo que usa la app). EntidadCacheAnimal (lo que se guarda en Room)
fun Animal.aEntidadCache(): EntidadCacheAnimal = EntidadCacheAnimal(
    id = id,
    nombre = nombre,
    especie = especie,
    raza = raza,
    edadMeses = edadMeses,
    tamano = tamano,
    sexo = sexo,
    descripcion = descripcion,
    caracter = caracter,
    estadoSalud = estadoSalud,
    fotos = fotos,
    idProtectora = idProtectora,
    disponible = disponible,
    destacado = destacado
)

// EntidadCacheAnimal (lo guardado en Room). Animal (lo que usa la app)
fun EntidadCacheAnimal.aAnimal(): Animal = Animal(
    id = id,
    nombre = nombre,
    especie = especie,
    raza = raza,
    edadMeses = edadMeses,
    tamano = tamano,
    sexo = sexo,
    descripcion = descripcion,
    caracter = caracter,
    estadoSalud = estadoSalud,
    fotos = fotos,
    idProtectora = idProtectora,
    disponible = disponible,
    destacado = destacado
)