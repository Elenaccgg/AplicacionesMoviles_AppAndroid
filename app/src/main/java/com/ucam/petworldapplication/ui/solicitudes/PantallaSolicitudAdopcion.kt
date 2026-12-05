package com.ucam.petworldapplication.ui.solicitudes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.TipoVivienda
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.BotonPrincipal
import com.ucam.petworldapplication.ui.solicitudes.componentes.CabeceraAnimal
import com.ucam.petworldapplication.ui.solicitudes.componentes.CampoTexto
import com.ucam.petworldapplication.ui.solicitudes.componentes.Pregunta
import com.ucam.petworldapplication.ui.solicitudes.componentes.SelectorOpciones
import com.ucam.petworldapplication.ui.solicitudes.componentes.SelectorSiNo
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

    // La solicitud ya está en Firestore: al aceptar se vuelve a la ficha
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

                // Error del envío (sin conexión, ya pendiente...), justo encima del botón
                if (estado.errorEnvio != null) {
                    Text(
                        text = stringResource(estado.errorEnvio),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                BotonPrincipal(
                    texto = stringResource(R.string.solicitud_boton_enviar),
                    alPulsar = alPulsarEnviar,
                    cargando = estado.enviando
                )
            }
        }
    }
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

@Preview(name = "Enviando y error de envío", showBackground = true, heightDp = 1100)
@Composable
private fun VistaPreviaSolicitudErrorEnvio() {
    VistaPrevia(
        EstadoFormularioSolicitud(
            animal = CargaAnimal.Listo(animalEjemplo),
            tipoVivienda = TipoVivienda.CASA,
            tieneJardinOTerraza = true,
            esAlquiler = false,
            experienciaPrevia = "He tenido perro durante diez años",
            otrosAnimales = "Ninguno",
            horario = "Teletrabajo por las mañanas",
            motivo = "Queremos darle un hogar",
            errorEnvio = R.string.solicitud_error_sin_conexion
        )
    )
}