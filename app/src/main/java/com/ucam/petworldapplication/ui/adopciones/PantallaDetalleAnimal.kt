package com.ucam.petworldapplication.ui.adopciones

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.ui.adopciones.componentes.AccionesAdopcion
import com.ucam.petworldapplication.ui.adopciones.componentes.CarruselFotos
import com.ucam.petworldapplication.ui.adopciones.componentes.InfoPrincipalAnimal
import com.ucam.petworldapplication.ui.adopciones.componentes.SeccionesDetalle
import com.ucam.petworldapplication.ui.adopciones.componentes.TarjetaProtectoraDetalle
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Ficha de un animal. Se usa como pantalla propia (RutaDetalleAnimal) y, en pantallas
 * anchas, como panel de detalle junto a los animales de una protectora (F7-01).
 * [alVolver] es null cuando la lista se ve al lado: entonces no hay flecha de volver.
 */
@Composable
fun PantallaDetalleAnimal(
    idAnimal: String,
    alVolver: (() -> Unit)?,
    alSolicitarAdopcion: (idAnimal: String) -> Unit,
    alReservarVisita: (idAnimal: String) -> Unit,
    alVerProtectora: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier,
    // key = idAnimal: cada animal tiene su propio ViewModel, aunque se elijan varios seguidos
    viewModel: DetalleAnimalViewModel =
        hiltViewModel<DetalleAnimalViewModel, DetalleAnimalViewModel.Fabrica>(key = idAnimal) { fabrica ->
            fabrica.crear(idAnimal)
        }
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.detalle_animal_titulo),
                alVolver = alVolver
            )
        },
        modifier = modifier
    ) { margenes ->
        Column(modifier = Modifier.padding(margenes)) {
            when (val estadoActual = estado) {
                EstadoDetalleAnimal.Cargando ->
                    MensajeCargando(stringResource(R.string.detalle_animal_cargando))

                EstadoDetalleAnimal.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.detalle_animal_error),
                        alPulsarReintentar = viewModel::cargarDetalle
                    )

                EstadoDetalleAnimal.NoEncontrado ->
                    MensajeVacio(stringResource(R.string.detalle_animal_no_encontrado))

                is EstadoDetalleAnimal.Exito ->
                    ContenidoDetalleAnimal(
                        animal = estadoActual.animal,
                        protectora = estadoActual.protectora,
                        alSolicitarAdopcion = alSolicitarAdopcion,
                        alReservarVisita = alReservarVisita,
                        alVerProtectora = alVerProtectora
                    )
            }
        }
    }
}

@Composable
private fun ContenidoDetalleAnimal(
    animal: Animal,
    protectora: Protectora?,
    alSolicitarAdopcion: (String) -> Unit,
    alReservarVisita: (String) -> Unit,
    alVerProtectora: (String) -> Unit
) {
    // F7-01: se mira el ancho disponible y no el de la ventana. Así, cuando la ficha va en
    // el panel de detalle junto a la lista (tablet en horizontal), solo usa 2 columnas si caben
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val esPantallaAncha = maxWidth >= ANCHO_DOS_COLUMNAS

        if (esPantallaAncha) {
            // Modo Pantalla Ancha / Tablet (2 columnas)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    // Arriba y no centrada: así la foto empieza a la altura del nombre (F7-12)
                    contentAlignment = Alignment.TopCenter
                ) {
                    CarruselFotos(fotos = animal.fotos, nombre = animal.nombre)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoPrincipalAnimal(animal = animal)
                    SeccionesDetalle(animal = animal)
                    if (protectora != null) {
                        TarjetaProtectoraDetalle(protectora = protectora, alVerProtectora = alVerProtectora)
                    }
                    AccionesAdopcion(
                        animal = animal,
                        alSolicitarAdopcion = alSolicitarAdopcion,
                        alReservarVisita = alReservarVisita
                    )
                }
            }
        } else {
            // Modo Móvil Vertical (1 columna con scroll)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CarruselFotos(fotos = animal.fotos, nombre = animal.nombre)

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoPrincipalAnimal(animal = animal)
                    SeccionesDetalle(animal = animal)
                    if (protectora != null) {
                        TarjetaProtectoraDetalle(protectora = protectora, alVerProtectora = alVerProtectora)
                    }
                    AccionesAdopcion(
                        animal = animal,
                        alSolicitarAdopcion = alSolicitarAdopcion,
                        alReservarVisita = alReservarVisita
                    )
                }
            }
        }
    }
}

// A partir de este ancho, la ficha se reparte en 2 columnas (el mismo límite que una ventana mediana)
private val ANCHO_DOS_COLUMNAS: Dp = 600.dp

// ---------- Previews ----------

private val animalEjemplo = Animal(
    id = "animal-01",
    nombre = "Bruno",
    especie = Especie.PERRO,
    raza = "Labrador retriever",
    edadMeses = 36,
    tamano = Tamano.GRANDE,
    sexo = Sexo.MACHO,
    descripcion = "Labrador sociable que fue encontrado vagando cerca de una carretera. Le encanta el agua y los paseos largos.",
    caracter = "Cariñoso, juguetón y muy sociable",
    estadoSalud = "Vacunado, desparasitado y con microchip",
    fotos = listOf("https://images.unsplash.com/photo-1552053831-71594a27632d?w=800&q=80&auto=format&fit=crop"),
    idProtectora = "protectora-01",
    disponible = true,
    destacado = true
)

private val protectoraEjemplo = Protectora(
    id = "protectora-01",
    nombre = "Huellas de Murcia",
    direccion = "Calle de la Fuensanta 12, 30003 Murcia",
    telefono = "968000001",
    email = "contacto@huellasdemurcia.example"
)

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaDetalleAnimal() {
    PetWorldApplicationTheme {
        ContenidoDetalleAnimal(
            animal = animalEjemplo,
            protectora = protectoraEjemplo,
            alSolicitarAdopcion = {},
            alReservarVisita = {},
            alVerProtectora = {}
        )
    }
}

@Preview(name = "No disponible", showBackground = true)
@Composable
private fun VistaPreviaDetalleAnimalNoDisponible() {
    PetWorldApplicationTheme {
        ContenidoDetalleAnimal(
            animal = animalEjemplo.copy(disponible = false),
            protectora = protectoraEjemplo,
            alSolicitarAdopcion = {},
            alReservarVisita = {},
            alVerProtectora = {}
        )
    }
}