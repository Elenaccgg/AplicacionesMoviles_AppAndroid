package com.ucam.petworldapplication.ui.componentes

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch

/**
 * Vista lista-detalle adaptativa (F7-01), con ListDetailPaneScaffold de Material 3.
 *
 * - Ventana expandida (tablet en horizontal): la lista y el detalle se ven a la vez.
 *   Mientras no se elige nada, el detalle muestra [sinSeleccion].
 * - Ventana compacta o mediana: se ve un panel cada vez, como antes (lista → detalle),
 *   y Atrás vuelve del detalle a la lista.
 *
 * El elemento elegido se guarda con rememberSaveable dentro del navegador del scaffold,
 * así que no se pierde al girar la pantalla.
 *
 * @param sinSeleccion lo que se ve en el detalle antes de elegir nada (normalmente, PanelSinSeleccion).
 * @param lista la pantalla de la lista. Recibe la función que hay que llamar al elegir un elemento,
 * el id del elemento elegido (solo si el detalle se ve al lado; si no, null) y si la lista debe
 * ser compacta, para no repetir la foto grande que ya sale en el detalle (F7-10).
 * @param detalle la pantalla del detalle del elemento con ese id. Recibe la acción de su flecha
 * de volver, o null cuando la lista se ve al lado y la flecha sobra.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ListaConDetalle(
    sinSeleccion: @Composable () -> Unit,
    lista: @Composable (alElegir: (id: String) -> Unit, idElegido: String?, compacta: Boolean) -> Unit,
    detalle: @Composable (id: String, alVolver: (() -> Unit)?) -> Unit,
    modifier: Modifier = Modifier
) {
    // El navegador del scaffold recuerda qué panel se ve y qué id está elegido (contentKey)
    val navegador = rememberListDetailPaneScaffoldNavigator<String>()
    val alcance = rememberCoroutineScope()

    // true si la lista y el detalle se ven a la vez (ventana expandida)
    val dosPaneles =
        navegador.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Expanded &&
                navegador.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    // F7-10: con los dos paneles a la vista, la lista resalta el elemento abierto y pasa a
    // tarjetas compactas. En un panel cada vez la lista no cambia
    val idElegido = navegador.currentDestination?.contentKey
    val idResaltado = if (dosPaneles) idElegido else null
    val listaCompacta = dosPaneles && idElegido != null

    // Navigable...: también se encarga del botón Atrás del sistema
    // (en un panel cada vez, Atrás vuelve del detalle a la lista)
    NavigableListDetailPaneScaffold(
        navigator = navegador,
        listPane = {
            AnimatedPane {
                lista(
                    { id ->
                        // navigateTo es suspend: cambia de panel con animación
                        alcance.launch {
                            navegador.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                        }
                    },
                    idResaltado,
                    listaCompacta
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val idElegido = navegador.currentDestination?.contentKey
                if (idElegido == null) {
                    // Solo se ve en dos paneles: en un panel, sin elegir nada se muestra la lista
                    sinSeleccion()
                } else {
                    // key: al cambiar de elemento, el detalle se crea de nuevo (con su ViewModel)
                    key(idElegido) {
                        detalle(
                            idElegido,
                            if (dosPaneles) null else { { alcance.launch { navegador.navigateBack() } } }
                        )
                    }
                }
            }
        },
        modifier = modifier
    )
}