package com.ucam.petworldapplication.ui.visitas.componentes

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.utilidades.generarCodigoQr
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/** Diálogo que muestra el código QR de la reserva para enseñarlo en la protectora (F7-02). */
@Composable
fun DialogoCodigoQr(
    idVisita: String,
    alCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val qrBitmap = remember(idVisita) {
        generarCodigoQr(idVisita)
    }

    AlertDialog(
        onDismissRequest = alCerrar,
        modifier = modifier,
        confirmButton = {
            TextButton(onClick = alCerrar) {
                Text(stringResource(R.string.visitas_qr_dialogo_cerrar))
            }
        },
        title = {
            Text(stringResource(R.string.visitas_qr_dialogo_titulo))
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.visitas_qr_dialogo_instruccion),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                // Contenedor blanco neutro para asegurar lectura del QR en tema claro y oscuro
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = stringResource(R.string.visitas_qr_dialogo_titulo),
                            modifier = Modifier
                                .size(220.dp)
                                .padding(12.dp)
                        )
                    }
                }
            }
        }
    )
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaDialogoQr() {
    PetWorldApplicationTheme {
        DialogoCodigoQr(
            idVisita = "visita-123",
            alCerrar = {}
        )
    }
}
