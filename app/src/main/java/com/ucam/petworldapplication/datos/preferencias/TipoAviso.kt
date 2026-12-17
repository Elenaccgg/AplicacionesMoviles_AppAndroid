package com.ucam.petworldapplication.datos.preferencias

// Los tres tipos de aviso que el usuario puede activar o desactivar en Ajustes.
// Cada uno lleva el nombre con el que se guarda en DataStore
enum class TipoAviso(val clave: String) {
    STOCK("aviso_stock"),
    SOLICITUDES("aviso_solicitudes"),
    VISITAS("aviso_visitas")
}