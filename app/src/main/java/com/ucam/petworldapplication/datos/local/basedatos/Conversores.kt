package com.ucam.petworldapplication.datos.local.basedatos

import androidx.room.TypeConverter
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.datos.modelo.TipoVivienda

// Separa las URL de las fotos dentro de un mismo texto.
// En una URL el carácter | siempre va codificado (%7C), así que no se confunde
private const val SEPARADOR_FOTOS = "|"

/**
 * Enseña a Room a guardar los tipos que SQLite no conoce.
 * Cada pareja de funciones convierte en un sentido al guardar y en el otro al leer.
 */
class Conversores {

    // Lista de fotos <-> un solo texto: ["a.jpg", "b.jpg"] <-> "a.jpg|b.jpg"
    @TypeConverter
    fun fotosATexto(fotos: List<String>): String = fotos.joinToString(SEPARADOR_FOTOS)

    @TypeConverter
    fun textoAFotos(texto: String): List<String> =
        if (texto.isEmpty()) emptyList() else texto.split(SEPARADOR_FOTOS)

    // Enums <-> texto con su nombre ("PERRO"). Si el texto no es un valor conocido,
    // se usa el mismo valor por defecto que en el modelo (Animal o Producto) en vez de cerrar la app
    @TypeConverter
    fun especieATexto(especie: Especie): String = especie.name

    @TypeConverter
    fun textoAEspecie(texto: String): Especie =
        Especie.entries.firstOrNull { it.name == texto } ?: Especie.OTRO

    @TypeConverter
    fun tamanoATexto(tamano: Tamano): String = tamano.name

    @TypeConverter
    fun textoATamano(texto: String): Tamano =
        Tamano.entries.firstOrNull { it.name == texto } ?: Tamano.MEDIANO

    @TypeConverter
    fun sexoATexto(sexo: Sexo): String = sexo.name

    @TypeConverter
    fun textoASexo(texto: String): Sexo =
        Sexo.entries.firstOrNull { it.name == texto } ?: Sexo.MACHO

    @TypeConverter
    fun categoriaATexto(categoria: CategoriaProducto): String = categoria.name

    @TypeConverter
    fun textoACategoria(texto: String): CategoriaProducto =
        CategoriaProducto.entries.firstOrNull { it.name == texto } ?: CategoriaProducto.ACCESORIOS

    // Tipo de vivienda del borrador de solicitud. A diferencia de los otros enums,
    // si el texto no es un valor conocido se devuelve null y no un valor
    // por defecto: así el borrador no marca una respuesta que el usuario no ha elegido
    @TypeConverter
    fun tipoViviendaATexto(tipo: TipoVivienda?): String? = tipo?.name

    @TypeConverter
    fun textoATipoVivienda(texto: String?): TipoVivienda? =
        TipoVivienda.entries.firstOrNull { it.name == texto }
}