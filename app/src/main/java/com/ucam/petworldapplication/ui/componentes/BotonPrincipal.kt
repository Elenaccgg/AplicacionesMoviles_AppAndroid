package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Botón principal de una pantalla (Entrar, Enviar solicitud, Reservar…).
 * Ocupa todo el ancho y mide al menos 48 dp de alto.
 * Mientras [cargando] es true, muestra un indicador junto al texto y no se puede pulsar,
 * para evitar que se envíe dos veces.
 * Si se pasa [icono] (F7-12), se ve delante del texto mientras no está cargando.
 */
@Composable
fun BotonPrincipal(
    texto: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    cargando: Boolean = false,
    @DrawableRes icono: Int? = null
) {
    Button(
        onClick = alPulsar,
        enabled = habilitado && !cargando,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = LocalContentColor.current
            )
            Spacer(Modifier.width(12.dp))
        } else if (icono != null) {
            // Decoración: el texto ya dice lo que hace el botón
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        }
        // El texto se mantiene también al cargar, para que TalkBack siga leyendo qué hace el botón
        Text(text = texto)
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaBotonPrincipal() {
    PetWorldApplicationTheme {
        BotonPrincipal(texto = "Enviar solicitud", alPulsar = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Con icono", showBackground = true)
@Composable
private fun VistaPreviaBotonPrincipalConIcono() {
    PetWorldApplicationTheme {
        BotonPrincipal(
            texto = "Solicitar adopción",
            alPulsar = {},
            icono = R.drawable.ic_solicitudes,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaBotonPrincipalCargando() {
    PetWorldApplicationTheme {
        BotonPrincipal(
            texto = "Enviar solicitud",
            alPulsar = {},
            cargando = true,
            modifier = Modifier.padding(16.dp)
        )
    }
}