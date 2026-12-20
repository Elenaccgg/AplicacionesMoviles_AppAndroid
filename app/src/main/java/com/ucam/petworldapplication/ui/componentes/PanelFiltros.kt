package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/**
 * Panel de filtros plegable, común a Adopciones y Tienda.
 * Empieza plegado para que la lista se vea nada más entrar; el chip "Filtros (n)" lo despliega.
 * Cada pantalla mete dentro sus propios grupos de chips en [contenido].
 */
@Composable
fun PanelFiltros(
    numeroActivos: Int,
    alLimpiar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    // Es estado solo de la pantalla (no afecta a los datos), así que vive aquí y no en el
    // ViewModel. rememberSaveable lo conserva al girar la pantalla.
    var desplegado by rememberSaveable { mutableStateOf(false) }
    val textoEstado = stringResource(
        if (desplegado) R.string.filtros_desplegados else R.string.filtros_plegados
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = desplegado,
                onClick = { desplegado = !desplegado },
                label = {
                    Text(
                        if (numeroActivos > 0) {
                            stringResource(R.string.filtros_boton_activos, numeroActivos)
                        } else {
                            stringResource(R.string.filtros_boton)
                        }
                    )
                },
                modifier = Modifier.semantics { stateDescription = textoEstado }
            )
            Spacer(modifier = Modifier.weight(1f))
            // "Limpiar filtros" se ve aunque el panel esté plegado, si hay alguno activo
            if (numeroActivos > 0) {
                TextButton(onClick = alLimpiar) {
                    Text(stringResource(R.string.filtros_limpiar))
                }
            }
        }

        AnimatedVisibility(visible = desplegado) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                contenido()
            }
        }
    }
}

/** Un grupo de chips (especie, categoría...). Si no caben, la fila se desplaza en horizontal. */
@Composable
fun <T> GrupoFiltro(
    @StringRes titulo: Int,
    opciones: List<T>,
    seleccionadas: Set<T>,
    etiqueta: (T) -> Int,
    alPulsar: (T) -> Unit
) {
    Column {
        Text(
            text = stringResource(titulo),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = opcion in seleccionadas,
                    onClick = { alPulsar(opcion) },
                    label = { Text(stringResource(etiqueta(opcion))) }
                )
            }
        }
    }
}

/** Mensaje cuando hay datos pero ninguno cumple los filtros, con acceso a limpiarlos. */
@Composable
fun SinResultadosFiltros(mensaje: String, alLimpiar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = alLimpiar) {
            Text(stringResource(R.string.filtros_limpiar))
        }
    }
}

// ---------- Previews ----------

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaGrupoFiltro() {
    PetWorldApplicationTheme {
        GrupoFiltro(
            titulo = R.string.filtros_especie,
            opciones = Especie.entries,
            seleccionadas = setOf(Especie.GATO),
            etiqueta = { it.etiqueta() },
            alPulsar = {}
        )
    }
}