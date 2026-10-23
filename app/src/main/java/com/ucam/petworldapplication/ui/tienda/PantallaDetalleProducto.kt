package com.ucam.petworldapplication.ui.tienda

import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaDetalleProducto(
    idProducto: String
) {
    PantallaProvisional(titulo = "Detalle de producto", detalles = "idProducto = $idProducto")
}