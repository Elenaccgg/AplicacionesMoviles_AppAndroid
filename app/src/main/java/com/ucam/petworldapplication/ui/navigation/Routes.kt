package com.ucam.petworldapplication.ui.navigation

import kotlinx.serialization.Serializable

// Grafos: agrupan pantallas relacionadas
@Serializable data object AuthGraph
@Serializable data object MainGraph

// Autenticación
@Serializable data object LoginRoute
@Serializable data object RegisterRoute

// Inicio y adopciones
@Serializable data object HomeRoute
@Serializable data object AdoptionsRoute
@Serializable data class AnimalDetailRoute(val animalId: String)
@Serializable data class ShelterMapRoute(val shelterId: String? = null)
@Serializable data class AdoptionRequestRoute(val animalId: String, val requestId: String? = null)
@Serializable data class BookVisitRoute(val animalId: String, val visitId: String? = null)

// Tienda
@Serializable data object ShopRoute
@Serializable data class ProductDetailRoute(val productId: String)

// Cuenta
@Serializable data object ProfileRoute
@Serializable data object SettingsRoute