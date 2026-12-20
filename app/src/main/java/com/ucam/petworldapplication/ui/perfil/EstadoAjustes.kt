package com.ucam.petworldapplication.ui.perfil

import com.ucam.petworldapplication.datos.preferencias.PreferenciaTema

data class EstadoAjustes(
    // SISTEMA mientras el usuario no haya tocado el interruptor
    val tema: PreferenciaTema = PreferenciaTema.SISTEMA,
    // Interruptores de la sección «Notificaciones». Activados por defecto
    val avisosStock: Boolean = true,
    val avisosSolicitudes: Boolean = true,
    val recordatoriosVisitas: Boolean = true
)