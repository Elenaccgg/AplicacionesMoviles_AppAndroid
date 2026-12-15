package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Logotipo de PetWorld (F7-11): el icono (huella sobre un mundo) y, debajo, el nombre.
 * Se usa en el Login y el Registro, y se podrá usar en la cabecera del Inicio (F7-12).
 */
@Composable
fun LogoPetWorld(
    modifier: Modifier = Modifier,
    tamanoIcono: Dp = 96.dp,
    conNombre: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        // TalkBack lee solo "PetWorld", una vez, y no el icono por separado
        modifier = modifier.semantics(mergeDescendants = true) {}
    ) {
        Image(
            painter = painterResource(R.drawable.logo_petworld),
            contentDescription = if (conNombre) null else stringResource(R.string.app_name),
            modifier = Modifier.size(tamanoIcono)
        )
        if (conNombre) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaLogo() {
    PetWorldApplicationTheme {
        Surface {
            LogoPetWorld(modifier = Modifier.padding(24.dp))
        }
    }
}