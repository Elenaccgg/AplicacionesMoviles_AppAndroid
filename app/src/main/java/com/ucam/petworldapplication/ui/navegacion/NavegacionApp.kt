package com.ucam.petworldapplication.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ucam.petworldapplication.ui.acceso.PantallaLogin
import com.ucam.petworldapplication.ui.acceso.PantallaRegistro
import com.ucam.petworldapplication.ui.adopciones.PantallaAnimalesProtectora
import com.ucam.petworldapplication.ui.adopciones.PantallaDetalleAnimal
import com.ucam.petworldapplication.ui.inicio.PantallaInicio
import com.ucam.petworldapplication.ui.perfil.PantallaAjustes
import com.ucam.petworldapplication.ui.perfil.PantallaPerfil
import com.ucam.petworldapplication.ui.protectoras.PantallaMapaProtectoras
import com.ucam.petworldapplication.ui.solicitudes.PantallaMisSolicitudes
import com.ucam.petworldapplication.ui.solicitudes.PantallaSolicitudAdopcion
import com.ucam.petworldapplication.ui.tienda.PantallaDetalleProducto
import com.ucam.petworldapplication.ui.tienda.PantallaTienda
import com.ucam.petworldapplication.ui.visitas.PantallaMisVisitas
import com.ucam.petworldapplication.ui.visitas.PantallaReservarVisita
import com.ucam.petworldapplication.ui.tienda.PantallaMisFavoritos

@Composable
fun NavegacionApp(
    haySesion: Boolean,
    alCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    abrirMisSolicitudes: Boolean = false,
    alAbrirMisSolicitudes: () -> Unit = {},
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
            navController.navigate(RutaMisSolicitudes) { launchSingleTop = true }
            alAbrirMisSolicitudes()
        }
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
                        alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) }
                    )
                }
                composable<RutaAnimalesProtectora> {
                    PantallaAnimalesProtectora(
                        alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) },
                        alVolver = { navController.popBackStack() }
                    )
                }
                composable<RutaDetalleAnimal> {
                    PantallaDetalleAnimal(
                        alVolver = { navController.popBackStack() },
                        alSolicitarAdopcion = { id ->
                            navController.navigate(
                                RutaSolicitudAdopcion(
                                    idAnimal = id
                                )
                            )
                        },
                        alReservarVisita = { id ->
                            navController.navigate(
                                RutaReservarVisita(
                                    idAnimal = id
                                )
                            )
                        },
                        alVerProtectora = { id ->
                            navController.navigate(
                                RutaMapaProtectoras(
                                    idProtectora = id
                                )
                            )
                        }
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
                composable<RutaTienda> {
                    PantallaTienda(
                        alPulsarProducto = { id ->
                            navController.navigate(
                                RutaDetalleProducto(
                                    idProducto = id
                                )
                            )
                        }
                    )
                }
                composable<RutaDetalleProducto> {
                    PantallaDetalleProducto(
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
                        alCerrarSesion = alCerrarSesion
                    )
                }
            }
        }
    }
}

/** Cambia de pestaña sin acumular pantallas y recordando el estado de cada una. */
private fun NavHostController.irADestinoPrincipal(destino: DestinoPrincipal) {
    navigate(destino.ruta) {
        popUpTo(RutaInicio) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Tras iniciar sesión: entra en la app y borra login/registro de la pila. */
private fun NavHostController.irAlGrafoPrincipal() {
    navigate(GrafoPrincipal) {
        popUpTo(GrafoAcceso) { inclusive = true }
    }
}

/** Al cerrar sesión: vuelve al login y borra toda la app de la pila. */
private fun NavHostController.irAlGrafoDeAcceso() {
    navigate(GrafoAcceso) {
        popUpTo(GrafoPrincipal) { inclusive = true }
    }
}