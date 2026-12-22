package com.ucam.petworldapplication.ui.acceso

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.componentes.LogoPetWorld
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaRegistro(
    alRegistrarse: () -> Unit,
    alIrALogin: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Cuando el registro termina, se avisa a la navegación una sola vez
    LaunchedEffect(estado.registroCompletado) {
        if (estado.registroCompletado) alRegistrarse()
    }

    ContenidoRegistro(
        estado = estado,
        alCambiarNombre = viewModel::alCambiarNombre,
        alCambiarCorreo = viewModel::alCambiarCorreo,
        alCambiarContrasena = viewModel::alCambiarContrasena,
        alPulsarCrear = viewModel::registrar,
        alIrALogin = alIrALogin
    )
}

@Composable
internal fun ContenidoRegistro(
    estado: EstadoRegistro,
    alCambiarNombre: (String) -> Unit,
    alCambiarCorreo: (String) -> Unit,
    alCambiarContrasena: (String) -> Unit,
    alPulsarCrear: () -> Unit,
    alIrALogin: () -> Unit
) {
    val gestorFoco = LocalFocusManager.current
    val textoCargando = stringResource(R.string.registro_cargando)

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // En pantallas anchas el formulario no pasa de 480 dp y queda centrado
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // F7-11: logotipo de PetWorld encima del formulario
                LogoPetWorld(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp)
                )
                Text(
                    text = stringResource(R.string.registro_titulo),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = stringResource(R.string.registro_subtitulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = alCambiarNombre,
                    label = { Text(stringResource(R.string.registro_campo_nombre)) },
                    isError = estado.errorNombre != null,
                    supportingText = mensajeError(estado.errorNombre),
                    singleLine = true,
                    enabled = !estado.cargando,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = estado.correo,
                    onValueChange = alCambiarCorreo,
                    label = { Text(stringResource(R.string.registro_campo_correo)) },
                    isError = estado.errorCorreo != null,
                    supportingText = mensajeError(estado.errorCorreo),
                    singleLine = true,
                    enabled = !estado.cargando,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = estado.contrasena,
                    onValueChange = alCambiarContrasena,
                    label = { Text(stringResource(R.string.registro_campo_contrasena)) },
                    isError = estado.errorContrasena != null,
                    supportingText = mensajeError(estado.errorContrasena),
                    singleLine = true,
                    enabled = !estado.cargando,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            gestorFoco.clearFocus()
                            alPulsarCrear()
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                estado.errorGeneral?.let { idError ->
                    Text(
                        text = stringResource(idError),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }

                Button(
                    onClick = {
                        gestorFoco.clearFocus()
                        alPulsarCrear()
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .semantics { contentDescription = textoCargando },
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current
                        )
                    } else {
                        Text(stringResource(R.string.registro_boton_crear))
                    }
                }

                TextButton(
                    onClick = alIrALogin,
                    enabled = !estado.cargando,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.registro_ir_a_login))
                }
            }
        }
    }
}

// Devuelve el texto de error bajo el campo, o null si no hay error
private fun mensajeError(@StringRes idError: Int?): (@Composable () -> Unit)? {
    if (idError == null) return null
    return {
        Text(
            text = stringResource(idError),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaRegistro() {
    PetWorldApplicationTheme {
        ContenidoRegistro(
            estado = EstadoRegistro(
                correo = "pepe@",
                errorCorreo = R.string.registro_error_correo_no_valido
            ),
            alCambiarNombre = {},
            alCambiarCorreo = {},
            alCambiarContrasena = {},
            alPulsarCrear = {},
            alIrALogin = {}
        )
    }
}
