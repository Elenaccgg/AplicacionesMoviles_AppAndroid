package com.ucam.petworldapplication.datos.modelo

data class Producto(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val categoria: CategoriaProducto = CategoriaProducto.ACCESORIOS,
    val tipoAnimal: TipoAnimal = TipoAnimal.TODOS,
    val imagen: String = "",
    val stock: Int = 0
)
