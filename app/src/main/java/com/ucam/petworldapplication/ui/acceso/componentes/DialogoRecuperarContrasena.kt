package com.ucam.petworldapplication.ui.acceso.componentes

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.acceso.EstadoLogin
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/** Diálogo de restablecimiento de contraseña (F2-06). */
@Composable
fun DialogoRecuperarContrasena(
    estado: EstadoLogin,
    alCambiarCorreo: (String) -> Unit,
    alConfirmar: () -> Unit,
    alCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (estado.recuperacionEnviada) {
        // Mensaje genérico de confirmación por privacidad (sin revelar si la cuenta existe o no)
        AlertDialog(
            onDismissRequest = alCerrar,
            modifier = modifier,
            confirmButton = {
                TextButton(onClick = alCerrar) {
                    Text(stringResource(R.string.comun_volver))
                }
            },
            title = { Text(stringResource(R.string.login_recuperar_confirmacion_titulo)) },
            text = { Text(stringResource(R.string.login_recuperar_confirmacion_texto)) }
        )
    } else {
        AlertDialog(
            onDismissRequest = { if (!estado.enviandoRecuperacion) alCerrar() },
            modifier = modifier,
            confirmButton = {
                Button(
                    onClick = alConfirmar,
                    enabled = !estado.enviandoRecuperacion
                ) {
                    if (estado.enviandoRecuperacion) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(stringResource(R.string.login_recuperar_boton_enviar))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = alCerrar,
                    enabled = !estado.enviandoRecuperacion
                ) {
                    Text(stringResource(R.string.comun_cancelar))
                }
            },
            title = { Text(stringResource(R.string.login_recuperar_titulo)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.login_recuperar_subtitulo),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = estado.correoRecuperacion,
                        onValueChange = alCambiarCorreo,
                        label = { Text(stringResource(R.string.login_campo_correo)) },
                        isError = estado.errorCorreoRecuperacion != null,
                        supportingText = mensajeError(estado.errorCorreoRecuperacion),
                        singleLine = true,
                        enabled = !estado.enviandoRecuperacion,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = { alConfirmar() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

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
@Composable
private fun VistaPreviaDialogoRecuperacion() {
    PetWorldApplicationTheme {
        DialogoRecuperarContrasena(
            estado = EstadoLogin(
                mostrarDialogoRecuperacion = true,
                correoRecuperacion = "pepe@correo.com"
            ),
            alCambiarCorreo = {},
            alConfirmar = {},
            alCerrar = {}
        )
    }
}
