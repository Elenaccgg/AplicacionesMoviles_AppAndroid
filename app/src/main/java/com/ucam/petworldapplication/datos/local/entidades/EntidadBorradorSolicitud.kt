package com.ucam.petworldapplication.datos.local.entidades

import androidx.room.Entity
import com.ucam.petworldapplication.datos.modelo.BorradorSolicitud
import com.ucam.petworldapplication.datos.modelo.TipoVivienda

/**
 * Borrador del cuestionario de solicitud guardado en el móvil (tabla borradores_solicitud).
 *
 * La clave es la pareja idUsuario + idAnimal: cada cuenta tiene como mucho un borrador
 * por animal. Así cada animal tiene el suyo y dos cuentas en el mismo móvil no se mezclan.
 */
@Entity(
    tableName = "borradores_solicitud",
    primaryKeys = ["idUsuario", "idAnimal"]
)
data class EntidadBorradorSolicitud(
    val idUsuario: String,
    val idAnimal: String,
    val tipoVivienda: TipoVivienda?,
    val tieneJardinOTerraza: Boolean?,
    val esAlquiler: Boolean?,
    val experienciaPrevia: String,
    val otrosAnimales: String,
    val horario: String,
    val motivo: String,
    // Se guarda como un solo texto con el conversor de las fotos (F5-04)
    val rutasFotosHogar: List<String>
)

// BorradorSolicitud (lo que usa la app). EntidadBorradorSolicitud (lo que se guarda en Room).
// El idUsuario lo pone el repositorio
fun BorradorSolicitud.aEntidad(idUsuario: String): EntidadBorradorSolicitud =
    EntidadBorradorSolicitud(
        idUsuario = idUsuario,
        idAnimal = idAnimal,
        tipoVivienda = tipoVivienda,
        tieneJardinOTerraza = tieneJardinOTerraza,
        esAlquiler = esAlquiler,
        experienciaPrevia = experienciaPrevia,
        otrosAnimales = otrosAnimales,
        horario = horario,
        motivo = motivo,
        rutasFotosHogar = rutasFotosHogar
    )

// EntidadBorradorSolicitud (lo guardado en Room). BorradorSolicitud (lo que usa la app)
fun EntidadBorradorSolicitud.aBorrador(): BorradorSolicitud = BorradorSolicitud(
    idAnimal = idAnimal,
    tipoVivienda = tipoVivienda,
    tieneJardinOTerraza = tieneJardinOTerraza,
    esAlquiler = esAlquiler,
    experienciaPrevia = experienciaPrevia,
    otrosAnimales = otrosAnimales,
    horario = horario,
    motivo = motivo,
    rutasFotosHogar = rutasFotosHogar
)