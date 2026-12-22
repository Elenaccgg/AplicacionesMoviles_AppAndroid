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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.acceso.componentes.DialogoRecuperarContrasena
import com.ucam.petworldapplication.ui.componentes.LogoPetWorld
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaLogin(
    alIniciarSesion: () -> Unit,
    alIrARegistro: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Cuando el inicio de sesión termina, se avisa a la navegación una sola vez
    LaunchedEffect(estado.sesionIniciada) {
        if (estado.sesionIniciada) alIniciarSesion()
    }

    ContenidoLogin(
        estado = estado,
        alCambiarCorreo = viewModel::alCambiarCorreo,
        alCambiarContrasena = viewModel::alCambiarContrasena,
        alPulsarEntrar = viewModel::iniciarSesion,
        alAbrirRecuperacion = viewModel::abrirDialogoRecuperacion,
        alIrARegistro = alIrARegistro
    )

    if (estado.mostrarDialogoRecuperacion) {
        DialogoRecuperarContrasena(
            estado = estado,
            alCambiarCorreo = viewModel::alCambiarCorreoRecuperacion,
            alConfirmar = viewModel::enviarCorreoRecuperacion,
            alCerrar = viewModel::cerrarDialogoRecuperacion
        )
    }
}

@Composable
internal fun ContenidoLogin(
    estado: EstadoLogin,
    alCambiarCorreo: (String) -> Unit,
    alCambiarContrasena: (String) -> Unit,
    alPulsarEntrar: () -> Unit,
    alAbrirRecuperacion: () -> Unit,
    alIrARegistro: () -> Unit
) {
    val gestorFoco = LocalFocusManager.current
    val textoCargando = stringResource(R.string.login_cargando)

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
                    text = stringResource(R.string.login_titulo),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = stringResource(R.string.login_subtitulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = estado.correo,
                    onValueChange = alCambiarCorreo,
                    label = { Text(stringResource(R.string.login_campo_correo)) },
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
                    label = { Text(stringResource(R.string.login_campo_contrasena)) },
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
                            alPulsarEntrar()
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Enlace "¿No recuerdas tu contraseña?" (F2-06)
                TextButton(
                    onClick = alAbrirRecuperacion,
                    enabled = !estado.cargando,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(stringResource(R.string.login_olvide_contrasena))
                }

                // liveRegion hace que TalkBack lea el error en cuanto aparece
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
                        alPulsarEntrar()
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
                        Text(stringResource(R.string.login_boton_entrar))
                    }
                }

                TextButton(
                    onClick = alIrARegistro,
                    enabled = !estado.cargando,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.login_ir_a_registro))
                }
            }
        }
    }
}

// Devuelve el texto de error bajo el campo, o null si no hay error
private fun mensajeError(@StringRes idError: Int?): (@Composable () -> Unit)? {
    if (idError == null) return null
    return { Text(stringResource(idError)) }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaLogin() {
    PetWorldApplicationTheme {
        ContenidoLogin(
            estado = EstadoLogin(
                correo = "pepe@correo.com",
                contrasena = "123456",
                errorGeneral = R.string.login_error_credenciales
            ),
            alCambiarCorreo = {},
            alCambiarContrasena = {},
            alPulsarEntrar = {},
            alAbrirRecuperacion = {},
            alIrARegistro = {}
        )
    }
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaLoginCargando() {
    PetWorldApplicationTheme {
        ContenidoLogin(
            estado = EstadoLogin(
                correo = "pepe@correo.com",
                contrasena = "123456",
                cargando = true
            ),
            alCambiarCorreo = {},
            alCambiarContrasena = {},
            alPulsarEntrar = {},
            alAbrirRecuperacion = {},
            alIrARegistro = {}
        )
    }
}
