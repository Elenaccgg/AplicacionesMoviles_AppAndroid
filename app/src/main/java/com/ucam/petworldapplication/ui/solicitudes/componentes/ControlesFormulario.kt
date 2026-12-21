package com.ucam.petworldapplication.ui.solicitudes.componentes

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/*
 * Piezas del cuestionario de solicitud. Se reutilizarán al editar una solicitud (F5-06)
 * y al añadir las fotos del hogar (F5-04).
 */

/** Una pregunta de opción: el enunciado, las opciones y, si hace falta, el error debajo. */
@Composable
fun Pregunta(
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
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

/** Fila de botones segmentados en la que solo se puede elegir una opción. */
@Composable
fun <T> SelectorOpciones(
    opciones: List<T>,
    seleccionada: T?,
    etiqueta: (T) -> Int,
    alElegir: (T) -> Unit,
    descripcionOpcion: ((T) -> String)? = null
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        opciones.forEachIndexed { indice, opcion ->
            val textoElegido = stringResource(etiqueta(opcion))
            val hablarTexto = descripcionOpcion?.invoke(opcion) ?: textoElegido
            SegmentedButton(
                selected = opcion == seleccionada,
                onClick = { alElegir(opcion) },
                shape = SegmentedButtonDefaults.itemShape(index = indice, count = opciones.size),
                modifier = Modifier.semantics {
                    contentDescription = hablarTexto
                }
            ) {
                Text(textoElegido)
            }
        }
    }
}

@Composable
fun SelectorSiNo(
    seleccionada: Boolean?,
    alElegir: (Boolean) -> Unit,
    pregunta: String = ""
) {
    val textoSi = stringResource(R.string.solicitud_opcion_si)
    val textoNo = stringResource(R.string.solicitud_opcion_no)
    val formatoRespuesta = stringResource(R.string.solicitud_opcion_respuesta)

    SelectorOpciones(
        opciones = listOf(true, false),
        seleccionada = seleccionada,
        etiqueta = { if (it) R.string.solicitud_opcion_si else R.string.solicitud_opcion_no },
        alElegir = alElegir,
        descripcionOpcion = if (pregunta.isNotBlank()) {
            { si ->
                val respuesta = if (si) textoSi else textoNo
                String.format(formatoRespuesta, pregunta, respuesta)
            }
        } else null
    )
}

@Composable
fun CampoTexto(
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
        supportingText = error?.let {
            {
                Text(
                    text = stringResource(it),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        },
        minLines = lineasMinimas,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            // En el último campo el teclado muestra "Listo" en vez de "Siguiente"
            imeAction = if (ultimo) ImeAction.Done else ImeAction.Next
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaPreguntas() {
    PetWorldApplicationTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Pregunta(titulo = R.string.solicitud_pregunta_alquiler, error = null) {
                    SelectorSiNo(
                        seleccionada = true,
                        alElegir = {},
                        pregunta = stringResource(R.string.solicitud_pregunta_alquiler)
                    )
                }
                Pregunta(
                    titulo = R.string.solicitud_pregunta_jardin,
                    error = R.string.solicitud_error_elige_opcion
                ) {
                    SelectorSiNo(
                        seleccionada = null,
                        alElegir = {},
                        pregunta = stringResource(R.string.solicitud_pregunta_jardin)
                    )
                }
                CampoTexto(
                    valor = "",
                    alCambiar = {},
                    etiqueta = R.string.solicitud_campo_motivo,
                    error = R.string.solicitud_error_campo_obligatorio
                )
            }
        }
    }
}
