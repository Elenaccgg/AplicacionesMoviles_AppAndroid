package com.ucam.petworldapplication.ui.adopciones

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.GrupoFiltro
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio
import com.ucam.petworldapplication.ui.componentes.PanelFiltros
import com.ucam.petworldapplication.ui.componentes.SinResultadosFiltros
import com.ucam.petworldapplication.ui.componentes.TarjetaAnimal
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaAnimalesProtectora(
    alPulsarAnimal: (idAnimal: String) -> Unit,
    alVolver: () -> Unit,
    // F7-10: animal abierto al lado (solo en dos paneles) y si la lista va en tarjetas compactas
    idAnimalElegido: String? = null,
    listaCompacta: Boolean = false,
    viewModel: AnimalesProtectoraViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoAnimalesProtectora(
        estado = estado,
        alPulsarAnimal = alPulsarAnimal,
        idAnimalElegido = idAnimalElegido,
        listaCompacta = listaCompacta,
        alPulsarReintentar = viewModel::cargarAnimales,
        alVolver = alVolver,
        accionesFiltros = AccionesFiltros(
            alPulsarEspecie = viewModel::alternarEspecie,
            alPulsarTamano = viewModel::alternarTamano,
            alPulsarEdad = viewModel::alternarEdad,
            alLimpiar = viewModel::limpiarFiltros
        )
    )
}

/** Lo que pasa al pulsar cada chip o "Limpiar filtros", agrupado para no pasar cuatro funciones sueltas. */
internal class AccionesFiltros(
    val alPulsarEspecie: (Especie) -> Unit = {},
    val alPulsarTamano: (Tamano) -> Unit = {},
    val alPulsarEdad: (RangoEdad) -> Unit = {},
    val alLimpiar: () -> Unit = {}
)

@Composable
internal fun ContenidoAnimalesProtectora(
    estado: EstadoAnimalesProtectora,
    alPulsarAnimal: (String) -> Unit,
    alPulsarReintentar: () -> Unit,
    alVolver: () -> Unit,
    accionesFiltros: AccionesFiltros,
    idAnimalElegido: String? = null,
    listaCompacta: Boolean = false
) {
    // Scaffold + BarraSuperior: la barra superior se encarga del margen de la barra de estado
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.animales_protectora_titulo),
                alVolver = alVolver
            )
        }
    ) { margenes ->
        Column(modifier = Modifier.padding(margenes)) {
            // Kotlin obliga a tratar los tres estados: no hay "else"
            when (estado) {
                EstadoAnimalesProtectora.Cargando ->
                    MensajeCargando(stringResource(R.string.animales_protectora_cargando))

                EstadoAnimalesProtectora.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.animales_protectora_error),
                        alPulsarReintentar = alPulsarReintentar
                    )

                is EstadoAnimalesProtectora.Exito ->
                    // Si la protectora no tiene animales, no tiene sentido mostrar los filtros
                    if (estado.protectoraSinAnimales) {
                        MensajeVacio(stringResource(R.string.animales_protectora_vacio))
                    } else {
                        CuadriculaAnimales(
                            estado = estado,
                            alPulsarAnimal = alPulsarAnimal,
                            accionesFiltros = accionesFiltros,
                            idAnimalElegido = idAnimalElegido,
                            listaCompacta = listaCompacta
                        )
                    }
            }
        }
    }
}

@Composable
private fun CuadriculaAnimales(
    estado: EstadoAnimalesProtectora.Exito,
    alPulsarAnimal: (String) -> Unit,
    accionesFiltros: AccionesFiltros,
    idAnimalElegido: String?,
    listaCompacta: Boolean
) {
    // Adaptive: tantas columnas como quepan con al menos 160 dp cada una.
    // Compacta (F7-10): una columna de tarjetas en fila, más juntas
    LazyVerticalGrid(
        columns = if (listaCompacta) GridCells.Fixed(1) else GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(if (listaCompacta) 8.dp else 16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Los filtros ocupan toda la fila y se desplazan junto con los animales
        item(span = { GridItemSpan(maxLineSpan) }, key = "filtros") {
            PanelFiltrosAdopcion(filtros = estado.filtros, acciones = accionesFiltros)
        }

        if (estado.animales.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "sin_resultados") {
                SinResultadosFiltros(
                    mensaje = stringResource(R.string.filtros_sin_resultados),
                    alLimpiar = accionesFiltros.alLimpiar
                )
            }
        } else {
            // key = id: Compose identifica cada tarjeta y no se confunde si la lista cambia
            items(estado.animales, key = { it.id }) { animal ->
                TarjetaAnimal(
                    animal = animal,
                    alPulsar = { alPulsarAnimal(animal.id) },
                    seleccionada = animal.id == idAnimalElegido,
                    compacta = listaCompacta
                )
            }
        }
    }
}

/** Los filtros de adopción (especie, tamaño y edad) dentro del panel común. */
@Composable
private fun PanelFiltrosAdopcion(filtros: FiltrosAdopcion, acciones: AccionesFiltros) {
    PanelFiltros(numeroActivos = filtros.numeroActivos, alLimpiar = acciones.alLimpiar) {
        GrupoFiltro(
            titulo = R.string.filtros_especie,
            opciones = Especie.entries,
            seleccionadas = filtros.especies,
            etiqueta = { it.etiqueta() },
            alPulsar = acciones.alPulsarEspecie
        )
        GrupoFiltro(
            titulo = R.string.filtros_tamano,
            opciones = Tamano.entries,
            seleccionadas = filtros.tamanos,
            etiqueta = { it.etiqueta() },
            alPulsar = acciones.alPulsarTamano
        )
        GrupoFiltro(
            titulo = R.string.filtros_edad,
            opciones = RangoEdad.entries,
            seleccionadas = filtros.edades,
            etiqueta = { it.etiqueta() },
            alPulsar = acciones.alPulsarEdad
        )
    }
}

private fun RangoEdad.etiqueta(): Int = when (this) {
    RangoEdad.CACHORRO -> R.string.filtros_edad_cachorro
    RangoEdad.ADULTO -> R.string.filtros_edad_adulto
    RangoEdad.SENIOR -> R.string.filtros_edad_senior
}

// ---------- Previews ----------

private val animalesDePrueba = listOf(
    Animal(id = "1", nombre = "Bruno", especie = Especie.PERRO, edadMeses = 36),
    Animal(id = "2", nombre = "Salem", especie = Especie.GATO, edadMeses = 8),
    Animal(id = "3", nombre = "Copito", especie = Especie.CONEJO, edadMeses = 14)
)

@Composable
private fun VistaPrevia(estado: EstadoAnimalesProtectora) {
    PetWorldApplicationTheme {
        ContenidoAnimalesProtectora(
            estado = estado,
            alPulsarAnimal = {},
            alPulsarReintentar = {},
            alVolver = {},
            accionesFiltros = AccionesFiltros()
        )
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaAnimalesProtectora() {
    VistaPrevia(EstadoAnimalesProtectora.Exito(animalesDePrueba))
}

@Preview(name = "Con filtros", showBackground = true)
@Composable
private fun VistaPreviaAnimalesConFiltros() {
    VistaPrevia(
        EstadoAnimalesProtectora.Exito(
            animales = animalesDePrueba.take(1),
            filtros = FiltrosAdopcion(especies = setOf(Especie.PERRO)),
            protectoraSinAnimales = false
        )
    )
}

@Preview(name = "Sin resultados", showBackground = true)
@Composable
private fun VistaPreviaAnimalesSinResultados() {
    VistaPrevia(
        EstadoAnimalesProtectora.Exito(
            animales = emptyList(),
            filtros = FiltrosAdopcion(
                especies = setOf(Especie.CONEJO),
                tamanos = setOf(Tamano.GRANDE)
            ),
            protectoraSinAnimales = false
        )
    )
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaAnimalesCargando() {
    VistaPrevia(EstadoAnimalesProtectora.Cargando)
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaAnimalesError() {
    VistaPrevia(EstadoAnimalesProtectora.Error)
}

@Preview(name = "Vacío", showBackground = true)
@Composable
private fun VistaPreviaAnimalesVacio() {
    VistaPrevia(EstadoAnimalesProtectora.Exito(emptyList()))
}