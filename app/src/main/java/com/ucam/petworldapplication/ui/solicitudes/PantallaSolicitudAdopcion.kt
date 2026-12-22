package com.ucam.petworldapplication.ui.solicitudes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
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
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.SelectorFoto
import com.ucam.petworldapplication.ui.componentes.SolicitadorPermisoNotificaciones
import com.ucam.petworldapplication.ui.solicitudes.componentes.CabeceraAnimal
import com.ucam.petworldapplication.ui.solicitudes.componentes.CampoTexto
import com.ucam.petworldapplication.ui.solicitudes.componentes.FotosHogar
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

    // Diálogo cámara/galería de las fotos del hogar (F5-04).
    // rememberSaveable: sigue abierto si se gira la pantalla
    var mostrarSelectorFoto by rememberSaveable { mutableStateOf(false) }

    ContenidoSolicitud(
        estado = estado,
        alVolver = alVolver,
        alReintentarAnimal = viewModel::cargarAnimal,
        alReintentarRespuestas = viewModel::cargarRespuestas,
        alCambiarTipoVivienda = viewModel::alCambiarTipoVivienda,
        alCambiarJardinOTerraza = viewModel::alCambiarJardinOTerraza,
        alCambiarAlquiler = viewModel::alCambiarAlquiler,
        alCambiarExperienciaPrevia = viewModel::alCambiarExperienciaPrevia,
        alCambiarOtrosAnimales = viewModel::alCambiarOtrosAnimales,
        alCambiarHorario = viewModel::alCambiarHorario,
        alCambiarMotivo = viewModel::alCambiarMotivo,
        alPulsarAnadirFoto = { mostrarSelectorFoto = true },
        alQuitarFoto = viewModel::alQuitarFoto,
        alPulsarEnviar = viewModel::enviar
    )

    // El mismo selector que la foto de perfil: el permiso de cámara se pide al pulsar
    // «Hacer foto», y si se deniega sigue funcionando la galería
    SelectorFoto(
        visible = mostrarSelectorFoto,
        alCerrar = { mostrarSelectorFoto = false },
        crearUriCamara = viewModel::crearUriParaCamara,
        alElegirFoto = viewModel::alAnadirFoto
    )

    // Tras enviar una solicitud nueva se pide el permiso de notificaciones (F6-09), para
    // poder avisar cuando la protectora responda. Si ya se tiene, no se muestra nada,
    // y si se deniega, la solicitud se ha enviado igual
    SolicitadorPermisoNotificaciones(
        solicitar = estado.solicitudEnviada && !estado.esEdicion,
        alResponderPermiso = {}
    )

    // La solicitud (o sus cambios) ya está en Firestore: al aceptar se vuelve atrás
    if (estado.solicitudEnviada) {
        AlertDialog(
            onDismissRequest = alTerminar,
            confirmButton = {
                TextButton(onClick = alTerminar) {
                    Text(stringResource(R.string.solicitud_confirmacion_aceptar))
                }
            },
            title = {
                Text(
                    stringResource(
                        if (estado.esEdicion) R.string.solicitud_cambios_guardados_titulo
                        else R.string.solicitud_confirmacion_titulo
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        if (estado.esEdicion) R.string.solicitud_cambios_guardados_texto
                        else R.string.solicitud_confirmacion_texto
                    )
                )
            }
        )
    }
}

@Composable // internal (no private) para poder probarla en las pruebas de interfaz (F7-04)
internal fun ContenidoSolicitud(
    estado: EstadoFormularioSolicitud,
    alVolver: () -> Unit,
    alReintentarAnimal: () -> Unit,
    alReintentarRespuestas: () -> Unit,
    alCambiarTipoVivienda: (TipoVivienda) -> Unit,
    alCambiarJardinOTerraza: (Boolean) -> Unit,
    alCambiarAlquiler: (Boolean) -> Unit,
    alCambiarExperienciaPrevia: (String) -> Unit,
    alCambiarOtrosAnimales: (String) -> Unit,
    alCambiarHorario: (String) -> Unit,
    alCambiarMotivo: (String) -> Unit,
    alPulsarAnadirFoto: () -> Unit,
    alQuitarFoto: (String) -> Unit,
    alPulsarEnviar: () -> Unit
) {
    // Scaffold + BarraSuperior: la barra superior se encarga del margen de la barra de estado
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(
                    if (estado.esEdicion) R.string.solicitud_titulo_editar else R.string.solicitud_titulo
                ),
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

                // Al editar, el formulario no se muestra hasta tener las respuestas guardadas
                when {
                    estado.cargandoRespuestas -> MensajeCargando(
                        descripcion = stringResource(R.string.solicitud_cargando_respuestas),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )

                    estado.errorCargaRespuestas != null -> MensajeError(
                        mensaje = stringResource(estado.errorCargaRespuestas),
                        alPulsarReintentar = alReintentarRespuestas,
                        modifier = Modifier.fillMaxWidth()
                    )

                    else -> {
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
                            SelectorSiNo(
                                seleccionada = estado.tieneJardinOTerraza,
                                alElegir = alCambiarJardinOTerraza,
                                pregunta = stringResource(R.string.solicitud_pregunta_jardin)
                            )
                        }

                        Pregunta(
                            titulo = R.string.solicitud_pregunta_alquiler,
                            error = estado.errorAlquiler
                        ) {
                            SelectorSiNo(
                                seleccionada = estado.esAlquiler,
                                alElegir = alCambiarAlquiler,
                                pregunta = stringResource(R.string.solicitud_pregunta_alquiler)
                            )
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

                        // Opcional: no cuenta para la validación del envío
                        FotosHogar(
                            rutas = estado.rutasFotosHogar,
                            anadiendo = estado.anadiendoFoto,
                            habilitado = !estado.enviando,
                            error = estado.errorFotos,
                            alPulsarAnadir = alPulsarAnadirFoto,
                            alQuitar = alQuitarFoto
                        )

                        // Error del envío (sin conexión, ya pendiente...), justo encima del botón
                        if (estado.errorEnvio != null) {
                            Text(
                                text = stringResource(estado.errorEnvio),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }

                        BotonPrincipal(
                            texto = stringResource(
                                if (estado.esEdicion) R.string.solicitud_boton_guardar
                                else R.string.solicitud_boton_enviar
                            ),
                            alPulsar = alPulsarEnviar,
                            cargando = estado.enviando,
                            icono = if (estado.esEdicion) R.drawable.ic_hecho else R.drawable.ic_solicitudes
                        )
                    }
                }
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
            alReintentarRespuestas = {},
            alCambiarTipoVivienda = {},
            alCambiarJardinOTerraza = {},
            alCambiarAlquiler = {},
            alCambiarExperienciaPrevia = {},
            alCambiarOtrosAnimales = {},
            alCambiarHorario = {},
            alCambiarMotivo = {},
            alPulsarAnadirFoto = {},
            alQuitarFoto = {},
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

@Preview(name = "Editar solicitud", showBackground = true, heightDp = 1100)
@Composable
private fun VistaPreviaSolicitudEditar() {
    VistaPrevia(
        EstadoFormularioSolicitud(
            animal = CargaAnimal.Listo(animalEjemplo),
            esEdicion = true,
            tipoVivienda = TipoVivienda.PISO,
            tieneJardinOTerraza = false,
            esAlquiler = true,
            experienciaPrevia = "He tenido perro durante diez años",
            otrosAnimales = "Un gato",
            horario = "Teletrabajo por las mañanas",
            motivo = "Queremos darle un hogar",
            rutasFotosHogar = listOf("salon.jpg", "terraza.jpg")
        )
    )
}

@Preview(name = "Editar: ya no está pendiente", showBackground = true)
@Composable
private fun VistaPreviaSolicitudNoModificable() {
    VistaPrevia(
        EstadoFormularioSolicitud(
            animal = CargaAnimal.Listo(animalEjemplo),
            esEdicion = true,
            errorCargaRespuestas = R.string.solicitud_error_no_modificable
        )
    )
}