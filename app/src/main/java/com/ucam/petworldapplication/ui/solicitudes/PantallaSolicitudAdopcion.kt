package com.ucam.petworldapplication.ui.solicitudes

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.TipoVivienda
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.BotonPrincipal
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.componentes.textoEdad
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaSolicitudAdopcion(
    alVolver: () -> Unit,
    alTerminar: () -> Unit,
    viewModel: SolicitudViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoSolicitud(
        estado = estado,
        alVolver = alVolver,
        alReintentarAnimal = viewModel::cargarAnimal,
        alCambiarTipoVivienda = viewModel::alCambiarTipoVivienda,
        alCambiarJardinOTerraza = viewModel::alCambiarJardinOTerraza,
        alCambiarAlquiler = viewModel::alCambiarAlquiler,
        alCambiarExperienciaPrevia = viewModel::alCambiarExperienciaPrevia,
        alCambiarOtrosAnimales = viewModel::alCambiarOtrosAnimales,
        alCambiarHorario = viewModel::alCambiarHorario,
        alCambiarMotivo = viewModel::alCambiarMotivo,
        alPulsarEnviar = viewModel::enviar
    )

    // Confirmación provisional hasta la F5-05: al aceptarla se vuelve a la ficha
    if (estado.solicitudEnviada) {
        AlertDialog(
            onDismissRequest = alTerminar,
            confirmButton = {
                TextButton(onClick = alTerminar) {
                    Text(stringResource(R.string.solicitud_confirmacion_aceptar))
                }
            },
            title = { Text(stringResource(R.string.solicitud_confirmacion_titulo)) },
            text = { Text(stringResource(R.string.solicitud_confirmacion_texto)) }
        )
    }
}

@Composable
private fun ContenidoSolicitud(
    estado: EstadoFormularioSolicitud,
    alVolver: () -> Unit,
    alReintentarAnimal: () -> Unit,
    alCambiarTipoVivienda: (TipoVivienda) -> Unit,
    alCambiarJardinOTerraza: (Boolean) -> Unit,
    alCambiarAlquiler: (Boolean) -> Unit,
    alCambiarExperienciaPrevia: (String) -> Unit,
    alCambiarOtrosAnimales: (String) -> Unit,
    alCambiarHorario: (String) -> Unit,
    alCambiarMotivo: (String) -> Unit,
    alPulsarEnviar: () -> Unit
) {
    // Scaffold + BarraSuperior: la barra superior se encarga del margen de la barra de estado
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.solicitud_titulo),
                alVolver = alVolver
            )
        }
    ) { margenes ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // En pantallas anchas el formulario no pasa de 600 dp y queda centrado
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CabeceraAnimal(carga = estado.animal, alReintentar = alReintentarAnimal)

                Pregunta(
                    titulo = R.string.solicitud_pregunta_vivienda,
                    error = estado.errorTipoVivienda
                ) {
                    SelectorOpciones(
                        opciones = TipoVivienda.entries,
                        seleccionada = estado.tipoVivienda,
                        etiqueta = { it.etiqueta() },
                        alElegir = alCambiarTipoVivienda
                    )
                }

                Pregunta(
                    titulo = R.string.solicitud_pregunta_jardin,
                    error = estado.errorJardinOTerraza
                ) {
                    SelectorSiNo(seleccionada = estado.tieneJardinOTerraza, alElegir = alCambiarJardinOTerraza)
                }

                Pregunta(
                    titulo = R.string.solicitud_pregunta_alquiler,
                    error = estado.errorAlquiler
                ) {
                    SelectorSiNo(seleccionada = estado.esAlquiler, alElegir = alCambiarAlquiler)
                }

                CampoTexto(
                    valor = estado.experienciaPrevia,
                    alCambiar = alCambiarExperienciaPrevia,
                    etiqueta = R.string.solicitud_campo_experiencia,
                    error = estado.errorExperienciaPrevia
                )
                CampoTexto(
                    valor = estado.otrosAnimales,
                    alCambiar = alCambiarOtrosAnimales,
                    etiqueta = R.string.solicitud_campo_otros_animales,
                    error = estado.errorOtrosAnimales
                )
                CampoTexto(
                    valor = estado.horario,
                    alCambiar = alCambiarHorario,
                    etiqueta = R.string.solicitud_campo_horario,
                    error = estado.errorHorario
                )
                CampoTexto(
                    valor = estado.motivo,
                    alCambiar = alCambiarMotivo,
                    etiqueta = R.string.solicitud_campo_motivo,
                    error = estado.errorMotivo,
                    lineasMinimas = 4,
                    ultimo = true
                )

                BotonPrincipal(
                    texto = stringResource(R.string.solicitud_boton_enviar),
                    alPulsar = alPulsarEnviar
                )
            }
        }
    }
}

/** Foto y datos del animal al que corresponde la solicitud, o su carga o error. */
@Composable
private fun CabeceraAnimal(carga: CargaAnimal, alReintentar: () -> Unit) {
    when (carga) {
        CargaAnimal.Cargando -> MensajeCargando(
            descripcion = stringResource(R.string.solicitud_cargando_animal),
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
        )

        CargaAnimal.Error -> MensajeError(
            mensaje = stringResource(R.string.solicitud_error_animal),
            alPulsarReintentar = alReintentar,
            modifier = Modifier.fillMaxWidth()
        )

        is CargaAnimal.Listo -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = carga.animal.fotos.firstOrNull(),
                contentDescription = stringResource(R.string.solicitud_foto_animal, carga.animal.nombre),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column {
                Text(
                    text = stringResource(R.string.solicitud_para, carga.animal.nombre),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${stringResource(carga.animal.especie.etiqueta())} · ${textoEdad(carga.animal.edadMeses)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Una pregunta de opción: el enunciado, las opciones y, si hace falta, el error debajo. */
@Composable
private fun Pregunta(
    @StringRes titulo: Int,
    @StringRes error: Int?,
    opciones: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(titulo), style = MaterialTheme.typography.titleSmall)
        opciones()
        if (error != null) {
            Text(
                text = stringResource(error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/** Fila de botones segmentados en la que solo se puede elegir una opción. */
@Composable
private fun <T> SelectorOpciones(
    opciones: List<T>,
    seleccionada: T?,
    etiqueta: (T) -> Int,
    alElegir: (T) -> Unit
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        opciones.forEachIndexed { indice, opcion ->
            SegmentedButton(
                selected = opcion == seleccionada,
                onClick = { alElegir(opcion) },
                shape = SegmentedButtonDefaults.itemShape(index = indice, count = opciones.size)
            ) {
                Text(stringResource(etiqueta(opcion)))
            }
        }
    }
}

@Composable
private fun SelectorSiNo(seleccionada: Boolean?, alElegir: (Boolean) -> Unit) {
    SelectorOpciones(
        opciones = listOf(true, false),
        seleccionada = seleccionada,
        etiqueta = { if (it) R.string.solicitud_opcion_si else R.string.solicitud_opcion_no },
        alElegir = alElegir
    )
}

@Composable
private fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    @StringRes etiqueta: Int,
    @StringRes error: Int?,
    lineasMinimas: Int = 2,
    ultimo: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(stringResource(etiqueta)) },
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it)) } },
        minLines = lineasMinimas,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            // En el último campo el teclado muestra "Listo" en vez de "Siguiente"
            imeAction = if (ultimo) ImeAction.Done else ImeAction.Next
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

private fun TipoVivienda.etiqueta(): Int = when (this) {
    TipoVivienda.PISO -> R.string.solicitud_vivienda_piso
    TipoVivienda.CASA -> R.string.solicitud_vivienda_casa
    TipoVivienda.OTRA -> R.string.solicitud_vivienda_otra
}

// ---------- Previews ----------

private val animalEjemplo = Animal(id = "1", nombre = "Luna", especie = Especie.PERRO, edadMeses = 24)

@Composable
private fun VistaPrevia(estado: EstadoFormularioSolicitud) {
    PetWorldApplicationTheme {
        ContenidoSolicitud(
            estado = estado,
            alVolver = {},
            alReintentarAnimal = {},
            alCambiarTipoVivienda = {},
            alCambiarJardinOTerraza = {},
            alCambiarAlquiler = {},
            alCambiarExperienciaPrevia = {},
            alCambiarOtrosAnimales = {},
            alCambiarHorario = {},
            alCambiarMotivo = {},
            alPulsarEnviar = {}
        )
    }
}

@Preview(name = "Claro", showBackground = true, heightDp = 1100)
@Preview(name = "Oscuro", showBackground = true, heightDp = 1100, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 1100)
@Composable
private fun VistaPreviaSolicitud() {
    VistaPrevia(
        EstadoFormularioSolicitud(
            animal = CargaAnimal.Listo(animalEjemplo),
            tipoVivienda = TipoVivienda.PISO,
            tieneJardinOTerraza = false,
            experienciaPrevia = "He tenido perro durante diez años"
        )
    )
}

@Preview(name = "Con errores", showBackground = true, heightDp = 1100)
@Composable
private fun VistaPreviaSolicitudErrores() {
    VistaPrevia(
        EstadoFormularioSolicitud(
            animal = CargaAnimal.Listo(animalEjemplo),
            errorTipoVivienda = R.string.solicitud_error_elige_opcion,
            errorJardinOTerraza = R.string.solicitud_error_elige_opcion,
            errorAlquiler = R.string.solicitud_error_elige_opcion,
            errorExperienciaPrevia = R.string.solicitud_error_campo_obligatorio,
            errorOtrosAnimales = R.string.solicitud_error_campo_obligatorio,
            errorHorario = R.string.solicitud_error_campo_obligatorio,
            errorMotivo = R.string.solicitud_error_campo_obligatorio
        )
    )
}

@Preview(name = "Error al cargar el animal", showBackground = true)
@Composable
private fun VistaPreviaSolicitudErrorAnimal() {
    VistaPrevia(EstadoFormularioSolicitud(animal = CargaAnimal.Error))
}