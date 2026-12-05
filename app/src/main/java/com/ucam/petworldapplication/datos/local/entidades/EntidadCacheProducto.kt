package com.ucam.petworldapplication.datos.local.entidades

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto

/**
 * Copia en el móvil de un producto descargado de Firestore (tabla cache_productos).
 *
 * Tiene los mismos campos que Producto. No lleva idUsuario porque la tienda
 * es igual para todos los usuarios. El stock se guarda tal cual: decidir si un
 * producto está agotado es cosa de la pantalla o del aviso de stock.
 */
@Entity(tableName = "cache_productos")
data class EntidadCacheProducto(
    @PrimaryKey val id: String,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val categoria: CategoriaProducto,
    val tipoAnimal: Especie?,
    val imagen: String,
    val stock: Int
)

// Producto (lo que usa la app). EntidadCacheProducto (lo que se guarda en Room)
fun Producto.aEntidadCache(): EntidadCacheProducto = EntidadCacheProducto(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    precio = precio,
    categoria = categoria,
    tipoAnimal = tipoAnimal,
    imagen = imagen,
    stock = stock
)

// EntidadCacheProducto (lo guardado en Room). Producto (lo que usa la app)
fun EntidadCacheProducto.aProducto(): Producto = Producto(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    precio = precio,
    categoria = categoria,
    tipoAnimal = tipoAnimal,
    imagen = imagen,
    stock = stock
)