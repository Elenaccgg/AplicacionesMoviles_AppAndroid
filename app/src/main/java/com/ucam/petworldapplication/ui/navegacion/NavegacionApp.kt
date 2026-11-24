package com.ucam.petworldapplication.ui.navegacion

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.ucam.petworldapplication.ui.solicitudes.PantallaSolicitudAdopcion
import com.ucam.petworldapplication.ui.tienda.PantallaDetalleProducto
import com.ucam.petworldapplication.ui.tienda.PantallaTienda
import com.ucam.petworldapplication.ui.visitas.PantallaReservarVisita

@Composable
fun NavegacionApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination

    // La barra solo se muestra dentro del grafo principal (no en login ni registro)
    val mostrarBarra = destinoActual?.hierarchy?.any { it.hasRoute<GrafoPrincipal>() } == true

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                BarraNavegacion(
                    destinoActual = destinoActual,
                    alPulsarDestino = { destino -> navController.irADestinoPrincipal(destino) }
                )
            }
        }
    ) { margenes ->
        NavHost(
            navController = navController,
            startDestination = GrafoAcceso,
            modifier = Modifier
                .padding(margenes)
                .consumeWindowInsets(margenes)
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
                        alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) },
                        alAbrirMapa = { navController.navigate(RutaMapaProtectoras()) }
                    )
                }
                composable<RutaAnimalesProtectora> { entrada ->
                    val ruta = entrada.toRoute<RutaAnimalesProtectora>()
                    PantallaAnimalesProtectora(
                        idProtectora = ruta.idProtectora,
                        alPulsarAnimal = { id -> navController.navigate(RutaDetalleAnimal(idAnimal = id)) }
                    )
                }
                composable<RutaDetalleAnimal> { entrada ->
                    val ruta = entrada.toRoute<RutaDetalleAnimal>()
                    PantallaDetalleAnimal(
                        idAnimal = ruta.idAnimal,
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
                composable<RutaSolicitudAdopcion> { entrada ->
                    val ruta = entrada.toRoute<RutaSolicitudAdopcion>()
                    PantallaSolicitudAdopcion(
                        idAnimal = ruta.idAnimal,
                        idSolicitud = ruta.idSolicitud,
                        alTerminar = { navController.popBackStack() }
                    )
                }
                composable<RutaReservarVisita> { entrada ->
                    val ruta = entrada.toRoute<RutaReservarVisita>()
                    PantallaReservarVisita(
                        idAnimal = ruta.idAnimal,
                        idVisita = ruta.idVisita,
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
                composable<RutaDetalleProducto> { entrada ->
                    val ruta = entrada.toRoute<RutaDetalleProducto>()
                    PantallaDetalleProducto(idProducto = ruta.idProducto)
                }
                composable<RutaPerfil> {
                    PantallaPerfil(
                        alAbrirAjustes = { navController.navigate(RutaAjustes) }
                    )
                }
                composable<RutaAjustes> {
                    PantallaAjustes(
                        alCerrarSesion = { navController.irAlGrafoDeAcceso() }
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