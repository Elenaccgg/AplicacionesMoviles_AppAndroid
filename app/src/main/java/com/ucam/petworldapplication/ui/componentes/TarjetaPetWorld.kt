package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Tarjeta base de PetWorld, con el margen interior y la forma del tema.
 * Si se pasa [alPulsar], toda la tarjeta se puede pulsar.
 */
@Composable
fun TarjetaPetWorld(
    modifier: Modifier = Modifier,
    alPulsar: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val interior: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = contenido
        )
    }

    // Card(onClick) da la respuesta táctil y el rol de botón para TalkBack
    if (alPulsar != null) {
        Card(onClick = alPulsar, modifier = modifier.fillMaxWidth()) { interior() }
    } else {
        Card(modifier = modifier.fillMaxWidth()) { interior() }
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaTarjetaPetWorld() {
    PetWorldApplicationTheme {
        TarjetaPetWorld(alPulsar = {}, modifier = Modifier.padding(16.dp)) {
            Text("Solicitud para Bruno", style = MaterialTheme.typography.titleMedium)
            Text("Pendiente", style = MaterialTheme.typography.bodyMedium)
        }
    }
}