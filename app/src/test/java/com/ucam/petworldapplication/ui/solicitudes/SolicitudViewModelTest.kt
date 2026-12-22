package com.ucam.petworldapplication.ui.solicitudes

import androidx.lifecycle.SavedStateHandle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.BorradorSolicitud
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.RespuestasSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import com.ucam.petworldapplication.datos.modelo.TipoVivienda
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import com.ucam.petworldapplication.falsos.RepositorioBorradoresFalso
import com.ucam.petworldapplication.falsos.RepositorioFotosHogarFalso
import com.ucam.petworldapplication.falsos.RepositorioSolicitudesFalso
import com.ucam.petworldapplication.util.ReglaCorrutinas
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Pruebas de SolicitudViewModel (F7-03): validación, envío, borrador y edición.
 * Lee la ruta con toRoute(), así que va con Robolectric.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class SolicitudViewModelTest {

    @get:Rule
    val reglaCorrutinas = ReglaCorrutinas()

    private val solicitudes = RepositorioSolicitudesFalso()
    private val borradores = RepositorioBorradoresFalso()
    private val fotos = RepositorioFotosHogarFalso()

    // Bruno (animal-01) es de la protectora 01 en RepositorioAnimalesFalso
    private fun crearViewModel(
        idAnimal: String = "animal-01",
        idSolicitud: String? = null,
        repositorioSolicitudes: RepositorioSolicitudesFalso = solicitudes,
        repositorioBorradores: RepositorioBorradoresFalso = borradores
    ): SolicitudViewModel {
        val datosRuta = mutableMapOf<String, Any>("idAnimal" to idAnimal)
        if (idSolicitud != null) datosRuta["idSolicitud"] = idSolicitud
        return SolicitudViewModel(
            savedStateHandle = SavedStateHandle(datosRuta),
            repositorioAnimales = RepositorioAnimalesFalso(),
            repositorioSolicitudes = repositorioSolicitudes,
            repositorioBorradores = repositorioBorradores,
            repositorioFotosHogar = fotos
        )
    }

    // Contesta todas las preguntas, con espacios de más en los textos
    private fun SolicitudViewModel.rellenarFormulario() {
        alCambiarTipoVivienda(TipoVivienda.CASA)
        alCambiarJardinOTerraza(true)
        alCambiarAlquiler(false)
        alCambiarExperienciaPrevia("  He tenido dos perros  ")
        alCambiarOtrosAnimales("Un gato")
        alCambiarHorario("Trabajo por las mañanas")
        alCambiarMotivo("Quiero darle un hogar")
    }

    private val respuestasEsperadas = RespuestasSolicitud(
        tipoVivienda = TipoVivienda.CASA,
        tieneJardinOTerraza = true,
        esAlquiler = false,
        experienciaPrevia = "He tenido dos perros",
        otrosAnimales = "Un gato",
        horario = "Trabajo por las mañanas",
        motivo = "Quiero darle un hogar"
    )

    @Test
    fun `enviar sin rellenar marca todas las preguntas y no envia nada`() = runTest {
        // Dado: el formulario recién abierto, sin contestar
        val viewModel = crearViewModel()
        advanceUntilIdle()

        // Cuando: se pulsa «Enviar solicitud»
        viewModel.enviar()
        advanceUntilIdle()

        // Entonces: cada pregunta muestra su error y no se crea ninguna solicitud
        val estado = viewModel.estado.value
        assertEquals(R.string.solicitud_error_elige_opcion, estado.errorTipoVivienda)
        assertEquals(R.string.solicitud_error_elige_opcion, estado.errorJardinOTerraza)
        assertEquals(R.string.solicitud_error_elige_opcion, estado.errorAlquiler)
        assertEquals(R.string.solicitud_error_campo_obligatorio, estado.errorExperienciaPrevia)
        assertEquals(R.string.solicitud_error_campo_obligatorio, estado.errorOtrosAnimales)
        assertEquals(R.string.solicitud_error_campo_obligatorio, estado.errorHorario)
        assertEquals(R.string.solicitud_error_campo_obligatorio, estado.errorMotivo)
        assertFalse(estado.solicitudEnviada)
        assertTrue(solicitudes.solicitudes.isEmpty())
    }

    @Test
    fun `al contestar una pregunta se borra su error`() = runTest {
        // Dado: el formulario con los errores a la vista
        val viewModel = crearViewModel()
        advanceUntilIdle()
        viewModel.enviar()

        // Cuando: se contesta el motivo
        viewModel.alCambiarMotivo("Quiero darle un hogar")

        // Entonces: desaparece su error, pero los demás siguen
        assertNull(viewModel.estado.value.errorMotivo)
        assertEquals(R.string.solicitud_error_campo_obligatorio, viewModel.estado.value.errorHorario)
    }

    @Test
    fun `enviar con todo contestado crea la solicitud y borra el borrador`() = runTest {
        // Dado: el formulario contestado, con un borrador guardado de antes
        val viewModel = crearViewModel()
        advanceUntilIdle()
        viewModel.rellenarFormulario()
        advanceUntilIdle()
        assertTrue("animal-01" in borradores.borradores)

        // Cuando: se envía
        viewModel.enviar()
        advanceUntilIdle()

        // Entonces: la solicitud va a la protectora de Bruno, sin los espacios de más,
        // la pantalla muestra la confirmación y el borrador ya no está
        val enviada = solicitudes.solicitudes.single()
        assertEquals("animal-01", enviada.idAnimal)
        assertEquals("protectora-01", enviada.idProtectora)
        assertEquals(respuestasEsperadas, enviada.respuestas)
        assertTrue(viewModel.estado.value.solicitudEnviada)
        assertFalse(viewModel.estado.value.enviando)
        assertFalse("animal-01" in borradores.borradores)
    }

    @Test
    fun `no deja enviar otra solicitud si ya hay una pendiente para ese animal`() = runTest {
        // Dado: ya hay una solicitud pendiente para Bruno
        solicitudes.solicitudes.add(
            Solicitud(id = "solicitud-anterior", idAnimal = "animal-01", estado = EstadoSolicitud.PENDIENTE)
        )
        val viewModel = crearViewModel()
        advanceUntilIdle()
        viewModel.rellenarFormulario()

        // Cuando: se envía
        viewModel.enviar()
        advanceUntilIdle()

        // Entonces: se avisa y no se crea otra
        assertEquals(R.string.solicitud_error_ya_pendiente, viewModel.estado.value.errorEnvio)
        assertFalse(viewModel.estado.value.solicitudEnviada)
        assertEquals(1, solicitudes.solicitudes.size)
    }

    @Test
    fun `sin conexion se muestra el error y se conserva lo escrito`() = runTest {
        // Dado: el formulario contestado y sin conexión
        val viewModel = crearViewModel(repositorioSolicitudes = RepositorioSolicitudesFalso(sinConexion = true))
        advanceUntilIdle()
        viewModel.rellenarFormulario()

        // Cuando: se envía
        viewModel.enviar()
        advanceUntilIdle()

        // Entonces: sale el error de conexión, se puede volver a pulsar y las respuestas siguen ahí
        val estado = viewModel.estado.value
        assertEquals(R.string.solicitud_error_sin_conexion, estado.errorEnvio)
        assertFalse(estado.enviando)
        assertFalse(estado.solicitudEnviada)
        assertEquals("Quiero darle un hogar", estado.motivo)
    }

    @Test
    fun `al abrir el formulario se recupera el borrador de ese animal`() = runTest {
        // Dado: un borrador guardado para Bruno
        val repositorioBorradores = RepositorioBorradoresFalso(
            BorradorSolicitud(idAnimal = "animal-01", tipoVivienda = TipoVivienda.PISO, motivo = "Me encantan los perros")
        )

        // Cuando: se abre el formulario
        val viewModel = crearViewModel(repositorioBorradores = repositorioBorradores)
        advanceUntilIdle()

        // Entonces: aparecen las respuestas del borrador
        assertEquals(TipoVivienda.PISO, viewModel.estado.value.tipoVivienda)
        assertEquals("Me encantan los perros", viewModel.estado.value.motivo)
    }

    @Test
    fun `el borrador se guarda medio segundo despues de dejar de escribir`() = runTest {
        // Dado: el formulario abierto
        val viewModel = crearViewModel()
        advanceUntilIdle()

        // Cuando: se escribe el motivo y pasan menos de 500 ms
        viewModel.alCambiarMotivo("Quiero darle un hogar")
        advanceTimeBy(300)

        // Entonces: todavía no se ha guardado (como mucho, el formulario vacío del principio)
        assertTrue(borradores.borradores["animal-01"]?.motivo.isNullOrEmpty())

        // Cuando: pasa el resto del medio segundo
        advanceTimeBy(300)

        // Entonces: ya está guardado
        assertEquals("Quiero darle un hogar", borradores.borradores["animal-01"]?.motivo)
    }

    @Test
    fun `al editar se cargan las respuestas enviadas y se guardan los cambios`() = runTest {
        // Dado: una solicitud pendiente ya enviada
        solicitudes.solicitudes.add(
            Solicitud(id = "solicitud-1", idAnimal = "animal-01", respuestas = respuestasEsperadas)
        )
        val viewModel = crearViewModel(idSolicitud = "solicitud-1")
        advanceUntilIdle()
        assertTrue(viewModel.estado.value.esEdicion)
        assertEquals("Quiero darle un hogar", viewModel.estado.value.motivo)

        // Cuando: se cambia el horario y se guarda
        viewModel.alCambiarHorario("Teletrabajo")
        viewModel.enviar()
        advanceUntilIdle()

        // Entonces: se actualiza la misma solicitud, sin crear otra
        assertTrue(viewModel.estado.value.solicitudEnviada)
        assertEquals(1, solicitudes.solicitudes.size)
        assertEquals("Teletrabajo", solicitudes.solicitudes.single().respuestas.horario)
    }

    @Test
    fun `no se puede editar una solicitud que ya no esta pendiente`() = runTest {
        // Dado: una solicitud que la protectora ya ha aceptado
        solicitudes.solicitudes.add(
            Solicitud(id = "solicitud-1", idAnimal = "animal-01", estado = EstadoSolicitud.ACEPTADA)
        )

        // Cuando: se abre para editarla
        val viewModel = crearViewModel(idSolicitud = "solicitud-1")
        advanceUntilIdle()

        // Entonces: se avisa de que ya no se puede modificar
        assertEquals(R.string.solicitud_error_no_modificable, viewModel.estado.value.errorCargaRespuestas)
        assertFalse(viewModel.estado.value.cargandoRespuestas)
    }
}