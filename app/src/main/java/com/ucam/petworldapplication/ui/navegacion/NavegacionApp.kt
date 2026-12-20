package com.ucam.petworldapplication.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.acceso.PantallaLogin
import com.ucam.petworldapplication.ui.acceso.PantallaRegistro
import com.ucam.petworldapplication.ui.adopciones.PantallaAnimalesProtectora
import com.ucam.petworldapplication.ui.adopciones.PantallaDetalleAnimal
import com.ucam.petworldapplication.ui.componentes.ListaConDetalle
import com.ucam.petworldapplication.ui.componentes.PanelSinSeleccion
import com.ucam.petworldapplication.ui.inicio.AccionesInicio
import com.ucam.petworldapplication.ui.inicio.PantallaInicio
import com.ucam.petworldapplication.ui.perfil.PantallaAjustes
import com.ucam.petworldapplication.ui.perfil.PantallaPerfil
import com.ucam.petworldapplication.ui.protectoras.PantallaMapaProtectoras
import com.ucam.petworldapplication.ui.solicitudes.PantallaMisSolicitudes
import com.ucam.petworldapplication.ui.solicitudes.PantallaSolicitudAdopcion
import com.ucam.petworldapplication.ui.tienda.PantallaDetalleProducto
import com.ucam.petworldapplication.ui.tienda.PantallaMisFavoritos
import com.ucam.petworldapplication.ui.tienda.PantallaTienda
import com.ucam.petworldapplication.ui.visitas.PantallaMisVisitas
import com.ucam.petworldapplication.ui.visitas.PantallaReservarVisita

@Composable
fun NavegacionApp(
    haySesion: Boolean,
    alCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    abrirMisSolicitudes: Boolean = false,
    alAbrirMisSolicitudes: () -> Unit = {},
    abrirMisVisitas: Boolean = false,
    alAbrirMisVisitas: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    // El grafo de inicio se decide una sola vez, al abrir la app. Si cambiara
    // después, NavHost reconstruiría el grafo y se perdería la pila de pantallas.
    // Se guarda el Boolean (y no el grafo) porque así sobrevive al girar la pantalla
    val empezarConSesion = rememberSaveable { haySesion }
    val grafoInicial: Any = if (empezarConSesion) GrafoPrincipal else GrafoAcceso

    // Si se cierra la sesión estando dentro de la app, se vuelve al login
    // y se vacía la pila, para que Atrás no lleve a pantallas privadas
    LaunchedEffect(haySesion) {
        val dentroDeLaApp = navController.currentBackStackEntry?.destination
            ?.hierarchy?.any { it.hasRoute<GrafoPrincipal>() } == true
        if (!haySesion && dentroDeLaApp) {
            navController.irAlGrafoDeAcceso()
        }
    }
    // Al pulsar un aviso de solicitud (F6-09) se va a «Mis solicitudes», encima de Inicio:
    // así Atrás lleva a Inicio. Solo con sesión; si no, se queda en el login
    LaunchedEffect(abrirMisSolicitudes, haySesion) {
        if (abrirMisSolicitudes && haySesion) {
            navController.abrirEnPerfil(RutaMisSolicitudes)
            alAbrirMisSolicitudes()
        }
    }
    // Al pulsar un recordatorio de visita (F6-10) se va a «Mis visitas» dentro de Perfil:
    LaunchedEffect(abrirMisVisitas, haySesion) {
        if (abrirMisVisitas && haySesion) {
            navController.abrirEnPerfil(RutaMisVisitas)
            alAbrirMisVisitas()
        }
    }

    // Acciones de la ficha del animal. Se usan en dos sitios: en su propia pantalla
    // (RutaDetalleAnimal) y en el panel de detalle junto a la lista (F7-01)
    val abrirSolicitud: (String) -> Unit = { id ->
        navController.navigate(RutaSolicitudAdopcion(idAnimal = id))
    }
    val abrirReservaVisita: (String) -> Unit = { id ->
        navController.navigate(RutaReservarVisita(idAnimal = id))
    }
    val abrirProtectoraEnMapa: (String) -> Unit = { id ->
        navController.navigate(RutaMapaProtectoras(idProtectora = id))
    }

    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination

    // La navegación solo se muestra dentro del grafo principal (no en login ni registro)
    val mostrarNavegacion = destinoActual?.hierarchy?.any { it.hasRoute<GrafoPrincipal>() } == true

    ArmazonNavegacion(
        destinoActual = destinoActual,
        mostrarNavegacion = mostrarNavegacion,
        alPulsarDestino = { destino -> navController.irADestinoPrincipal(destino) },
        modifier = modifier
    ) {
        NavHost(
            navController = navController,
            startDestination = grafoInicial
        ) {

            // ---------- Grafo de acceso: login y registro ----------
            navigation<GrafoAcceso>(startDestination = RutaLogin) {
                composable<RutaLogin> {
                    PantallaLogin(
                        alIniciarSesion = { navController.irAlGrafoPrincipal() },
                        alIrARegistro = { navController.navigate(RutaRegistro) }
                    )
                }
                composable<RutaRegistro> {
                    PantallaRegistro(
                        alRegistrarse = { navController.irAlGrafoPrincipal() },
                        alIrALogin = { navController.popBackStack() }
                    )
                }
            }

            // ---------- Grafo principal: el resto de la app ----------
            navigation<GrafoPrincipal>(startDestination = RutaInicio) {
                composable<RutaInicio> {
                    PantallaInicio(
                        acciones = AccionesInicio(
                            alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) },
                            alPulsarProducto = { id -> navController.navigate(RutaDetalleProducto(idProducto = id)) },
                            // Adoptar y Tienda cambian de pestaña igual que la barra de navegación
                            alAbrirAdopciones = { navController.irADestinoPrincipal(DestinoPrincipal.ADOPCIONES) },
                            alAbrirTienda = { navController.irADestinoPrincipal(DestinoPrincipal.TIENDA) },
                            // Son pantallas de la pestaña Perfil: se abren dentro de ella
                            alAbrirMisSolicitudes = { navController.abrirEnPerfil(RutaMisSolicitudes) },
                            alAbrirMisFavoritos = { navController.abrirEnPerfil(RutaMisFavoritos) },
                            alAbrirMisVisitas = { navController.abrirEnPerfil(RutaMisVisitas) }
                        )
                    )
                }
                // F7-01: lista de animales y ficha. En tablet en horizontal se ven a la vez;
                // en móvil, primero la lista y al pulsar un animal, su ficha
                composable<RutaAnimalesProtectora> {
                    ListaConDetalle(
                        sinSeleccion = {
                            PanelSinSeleccion(
                                icono = R.drawable.ic_adopciones,
                                titulo = stringResource(R.string.lista_detalle_animal_titulo),
                                texto = stringResource(R.string.lista_detalle_animal_texto)
                            )
                        },
                        lista = { alElegirAnimal, idElegido, compacta ->
                            PantallaAnimalesProtectora(
                                alPulsarAnimal = alElegirAnimal,
                                alVolver = { navController.popBackStack() },
                                idAnimalElegido = idElegido,
                                listaCompacta = compacta
                            )
                        },
                        detalle = { idAnimal, alVolverALaLista ->
                            PantallaDetalleAnimal(
                                idAnimal = idAnimal,
                                alVolver = alVolverALaLista,
                                alSolicitarAdopcion = abrirSolicitud,
                                alReservarVisita = abrirReservaVisita,
                                alVerProtectora = abrirProtectoraEnMapa
                            )
                        }
                    )
                }
                // La ficha como pantalla propia: se abre desde Inicio, Mis solicitudes y Mis visitas
                composable<RutaDetalleAnimal> { entrada ->
                    PantallaDetalleAnimal(
                        idAnimal = entrada.toRoute<RutaDetalleAnimal>().idAnimal,
                        alVolver = { navController.popBackStack() },
                        alSolicitarAdopcion = abrirSolicitud,
                        alReservarVisita = abrirReservaVisita,
                        alVerProtectora = abrirProtectoraEnMapa
                    )
                }
                composable<RutaMapaProtectoras> { entrada ->
                    val ruta = entrada.toRoute<RutaMapaProtectoras>()
                    PantallaMapaProtectoras(
                        idProtectora = ruta.idProtectora,
                        alPulsarProtectora = { id ->
                            navController.navigate(RutaAnimalesProtectora(idProtectora = id))
                        }
                    )
                }
                composable<RutaSolicitudAdopcion> {
                    PantallaSolicitudAdopcion(
                        alVolver = { navController.popBackStack() },
                        alTerminar = { navController.popBackStack() }
                    )
                }
                composable<RutaReservarVisita> {
                    PantallaReservarVisita(
                        alVolver = { navController.popBackStack() },
                        alTerminar = { navController.popBackStack() }
                    )
                }
                // F7-01: Tienda y detalle del producto, igual que los animales
                composable<RutaTienda> {
                    ListaConDetalle(
                        sinSeleccion = {
                            PanelSinSeleccion(
                                icono = R.drawable.ic_tienda,
                                titulo = stringResource(R.string.lista_detalle_producto_titulo),
                                texto = stringResource(R.string.lista_detalle_producto_texto)
                            )
                        },
                        lista = { alElegirProducto, idElegido, compacta ->
                            PantallaTienda(
                                alPulsarProducto = alElegirProducto,
                                idProductoElegido = idElegido,
                                listaCompacta = compacta
                            )
                        },
                        detalle = { idProducto, alVolverALaLista ->
                            PantallaDetalleProducto(
                                idProducto = idProducto,
                                alVolver = alVolverALaLista
                            )
                        }
                    )
                }
                // El detalle como pantalla propia: se abre desde «Mis favoritos»
                composable<RutaDetalleProducto> { entrada ->
                    PantallaDetalleProducto(
                        idProducto = entrada.toRoute<RutaDetalleProducto>().idProducto,
                        alVolver = { navController.popBackStack() }
                    )
                }
                composable<RutaPerfil> {
                    PantallaPerfil(
                        alAbrirAjustes = { navController.navigate(RutaAjustes) },
                        alAbrirMisSolicitudes = { navController.navigate(RutaMisSolicitudes) },
                        alAbrirMisVisitas = { navController.navigate(RutaMisVisitas) },
                        alAbrirMisFavoritos = { navController.navigate(RutaMisFavoritos) }
                    )
                }
                composable<RutaMisVisitas> {
                    PantallaMisVisitas(
                        alVolver = { navController.popBackStack() },
                        alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) },
                        alExplorarAnimales = { navController.navigate(RutaMapaProtectoras()) },
                        alModificarVisita = { idAnimal, idVisita ->
                            navController.navigate(RutaReservarVisita(idAnimal = idAnimal, idVisita = idVisita))
                        }
                    )
                }
                composable<RutaMisSolicitudes> {
                    PantallaMisSolicitudes(
                        alVolver = { navController.popBackStack() },
                        alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) },
                        alExplorarAnimales = { navController.navigate(RutaMapaProtectoras()) },
                        alEditarSolicitud = { idAnimal, idSolicitud ->
                            navController.navigate(
                                RutaSolicitudAdopcion(
                                    idAnimal = idAnimal,
                                    idSolicitud = idSolicitud
                                )
                            )
                        }
                    )
                }
                composable<RutaMisFavoritos> {
                    PantallaMisFavoritos(
                        alVolver = { navController.popBackStack() },
                        alPulsarProducto = { id ->
                            navController.navigate(RutaDetalleProducto(idProducto = id))
                        },
                        // Cambia a la pestaña Tienda igual que si se pulsara en la barra
                        alIrATienda = { navController.irADestinoPrincipal(DestinoPrincipal.TIENDA) }
                    )
                }
                composable<RutaAjustes> {
                    PantallaAjustes(
                        alVolver = { navController.popBackStack() },
                        alCerrarSesion = alCerrarSesion
                    )
                }
            }
        }
    }
}

/** Cambia de pestaña sin acumular pantallas y recordando el estado de cada una. */
private fun NavHostController.irADestinoPrincipal(destino: DestinoPrincipal) {
    // Inicio es la base de la pila: para volver basta con quitar lo que tiene encima.
    // No se usa navigate con restoreState porque, al ser también el destino del popUpTo,
    // Navigation le asocia la pila que se acaba de guardar y la volvía a poner encima:
    // desde «Mis solicitudes», pulsar Inicio no hacía nada (F7-12)
    if (destino == DestinoPrincipal.INICIO) {
        popBackStack(RutaInicio, inclusive = false, saveState = true)
        return
    }
    navigate(destino.ruta) {
        popUpTo(RutaInicio) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Abre una pantalla de la pestaña Perfil (Mis solicitudes, Mis visitas, Mis favoritos) desde
 * fuera de ella, por ejemplo desde los accesos rápidos del Inicio. Primero se cambia a Perfil
 * y luego se abre la pantalla, así la barra marca la pestaña correcta y Atrás vuelve al Perfil.
 * Se borra antes lo que Perfil tuviera guardado para no dejar debajo pantallas de otra vez.
 */
private fun NavHostController.abrirEnPerfil(ruta: Any) {
    clearBackStack<RutaPerfil>()
    irADestinoPrincipal(DestinoPrincipal.PERFIL)
    navigate(ruta) { launchSingleTop = true }
}

/** Tras iniciar sesión: entra en la app y borra login/registro de la pila. */
private fun NavHostController.irAlGrafoPrincipal() {
    navigate(GrafoPrincipal) {
        popUpTo(GrafoAcceso) { inclusive = true }
    }
}

/**
 * Al cerrar sesión: vuelve al login, borra toda la app de la pila y vacía
 * la pila guardada de cada pestaña, para que la siguiente cuenta empiece de cero.
 */
private fun NavHostController.irAlGrafoDeAcceso() {
    navigate(GrafoAcceso) {
        popUpTo(GrafoPrincipal) { inclusive = true }
    }
    // Inicio no hace falta: nunca se guarda, porque es el destino del popUpTo
    clearBackStack<RutaMapaProtectoras>()
    clearBackStack<RutaTienda>()
    clearBackStack<RutaPerfil>()
}
