package com.ucam.petworldapplication.ui.componentes

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano

/**
 * Edad aproximada en texto: en meses por debajo de 2 años y en años desde ahí.
 * Dividir entre 12 descarta los meses sobrantes, por eso es "aproximada".
 */
@Composable
fun textoEdad(edadMeses: Int): String {
    return if (edadMeses < 24) {
        pluralStringResource(R.plurals.animales_protectora_edad_meses, edadMeses, edadMeses)
    } else {
        val anios = edadMeses / 12
        pluralStringResource(R.plurals.animales_protectora_edad_anios, anios, anios)
    }
}

/** Texto (en strings.xml) con el nombre de la especie, para usar con stringResource(). */
@StringRes
fun Especie.etiqueta(): Int = when (this) {
    Especie.PERRO -> R.string.especie_perro
    Especie.GATO -> R.string.especie_gato
    Especie.CONEJO -> R.string.especie_conejo
    Especie.OTRO -> R.string.especie_otro
}

/** Texto (en strings.xml) con el nombre del tamaño, para usar con stringResource(). */
@StringRes
fun Tamano.etiqueta(): Int = when (this) {
    Tamano.PEQUENO -> R.string.tamano_pequeno
    Tamano.MEDIANO -> R.string.tamano_mediano
    Tamano.GRANDE -> R.string.tamano_grande
}

/** Texto (en strings.xml) con el nombre del sexo del animal, para usar con stringResource(). */
@StringRes
fun Sexo.etiqueta(): Int = when (this) {
    Sexo.MACHO -> R.string.sexo_macho
    Sexo.HEMBRA -> R.string.sexo_hembra
}

/** Texto (en strings.xml) con el nombre de la categoría del producto, para usar con stringResource(). */
@StringRes
fun CategoriaProducto.etiqueta(): Int = when (this) {
    CategoriaProducto.ALIMENTACION -> R.string.categoria_alimentacion
    CategoriaProducto.JUGUETES -> R.string.categoria_juguetes
    CategoriaProducto.HIGIENE -> R.string.categoria_higiene
    CategoriaProducto.ACCESORIOS -> R.string.categoria_accesorios
    CategoriaProducto.SALUD -> R.string.categoria_salud
}