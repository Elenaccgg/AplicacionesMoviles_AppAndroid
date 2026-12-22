package com.ucam.petworldapplication.ui.solicitudes

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.TipoVivienda
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de interfaz del cuestionario de solicitud (F7-04).
 *
 * Se prueba ContenidoSolicitud con estados de ejemplo, sin ViewModel ni Firebase:
 * se comprueba que la pantalla muestra lo que dice el estado y que cada control llama
 * a su acción. La validación en sí ya se prueba en SolicitudViewModelTest (F7-03).
 *
 * Los textos se leen de strings.xml con [texto], así la prueba no se rompe si cambia uno.
 * El formulario se desplaza, así que antes de pulsar algo de abajo se usa performScrollTo().
 */
class PantallaSolicitudAdopcionTest {

    @get:Rule
    val regla = createAndroidComposeRule<ComponentActivity>()

    private fun texto(@StringRes id: Int, vararg datos: Any): String =
        regla.activity.getString(id, *datos)

    private val luna = Animal(id = "animal-01", nombre = "Luna", especie = Especie.PERRO, edadMeses = 24)

    private val formularioVacio = EstadoFormularioSolicitud(animal = CargaAnimal.Listo(luna))

    // Lo que la pantalla ha pedido hacer al pulsar o escribir
    private var tipoElegido: TipoVivienda? = null
    private var jardinElegido: Boolean? = null
    private var motivoEscrito: String? = null
    private var vecesEnviar = 0

    private fun mostrar(estado: EstadoFormularioSolicitud) {
        regla.setContent {
            PetWorldApplicationTheme {
                ContenidoSolicitud(
                    estado = estado,
                    alVolver = {},
                    alReintentarAnimal = {},
                    alReintentarRespuestas = {},
                    alCambiarTipoVivienda = { tipoElegido = it },
                    alCambiarJardinOTerraza = { jardinElegido = it },
                    alCambiarAlquiler = {},
                    alCambiarExperienciaPrevia = {},
                    alCambiarOtrosAnimales = {},
                    alCambiarHorario = {},
                    alCambiarMotivo = { motivoEscrito = it },
                    alPulsarAnadirFoto = {},
                    alQuitarFoto = {},
                    alPulsarEnviar = { vecesEnviar++ }
                )
            }
        }
    }

    @Test
    fun muestraElAnimalLasPreguntasYElBotonDeEnviar() {
        // Dado: el formulario de una solicitud nueva para Luna
        mostrar(formularioVacio)

        // Entonces: se ven el título, a quién se adopta, las preguntas y el botón
        regla.onNodeWithText(texto(R.string.solicitud_titulo)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.solicitud_para, "Luna")).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.solicitud_pregunta_vivienda)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.solicitud_campo_motivo)).performScrollTo().assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.solicitud_boton_enviar)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun conErroresCadaPreguntaMuestraElSuyo() {
        // Dado: el estado después de pulsar «Enviar» sin contestar nada
        mostrar(
            formularioVacio.copy(
                errorTipoVivienda = R.string.solicitud_error_elige_opcion,
                errorJardinOTerraza = R.string.solicitud_error_elige_opcion,
                errorAlquiler = R.string.solicitud_error_elige_opcion,
                errorExperienciaPrevia = R.string.solicitud_error_campo_obligatorio,
                errorOtrosAnimales = R.string.solicitud_error_campo_obligatorio,
                errorHorario = R.string.solicitud_error_campo_obligatorio,
                errorMotivo = R.string.solicitud_error_campo_obligatorio
            )
        )

        // Entonces: «Elige una opción» bajo las 3 preguntas de opciones
        // y «Este campo es obligatorio» bajo los 4 campos de texto
        regla.onAllNodesWithText(texto(R.string.solicitud_error_elige_opcion), useUnmergedTree = true)
            .assertCountEquals(3)
        regla.onAllNodesWithText(texto(R.string.solicitud_error_campo_obligatorio), useUnmergedTree = true)
            .assertCountEquals(4)
    }

    @Test
    fun elegirUnaOpcionLlamaASuAccion() {
        // Dado: el formulario vacío
        mostrar(formularioVacio)

        // Cuando: se elige «Casa» y «Sí» en la pregunta del jardín.
        // Los botones de Sí/No se buscan por lo que lee TalkBack, que incluye la pregunta,
        // porque hay dos preguntas con «Sí»
        regla.onNodeWithText(texto(R.string.solicitud_vivienda_casa)).performClick()
        val siJardin = texto(
            R.string.solicitud_opcion_respuesta,
            texto(R.string.solicitud_pregunta_jardin),
            texto(R.string.solicitud_opcion_si)
        )
        regla.onNodeWithContentDescription(siJardin).performScrollTo().performClick()

        // Entonces: la pantalla avisa de cada respuesta
        assertEquals(TipoVivienda.CASA, tipoElegido)
        assertEquals(true, jardinElegido)
    }

    @Test
    fun escribirEnUnCampoLlamaASuAccion() {
        // Dado: el formulario vacío
        mostrar(formularioVacio)

        // Cuando: se escribe el motivo
        regla.onNodeWithText(texto(R.string.solicitud_campo_motivo))
            .performScrollTo()
            .performTextInput("Quiero darle un hogar")

        // Entonces: la pantalla pasa el texto escrito
        assertEquals("Quiero darle un hogar", motivoEscrito)
    }

    @Test
    fun pulsarEnviarLlamaAEnviar() {
        // Dado: el formulario
        mostrar(formularioVacio)

        // Cuando: se pulsa «Enviar solicitud»
        regla.onNodeWithText(texto(R.string.solicitud_boton_enviar)).performScrollTo().performClick()

        // Entonces: se pide enviar una vez
        assertEquals(1, vecesEnviar)
    }

    @Test
    fun mientrasSeEnviaElBotonNoSePuedePulsar() {
        // Dado: la solicitud enviándose
        mostrar(formularioVacio.copy(enviando = true))

        // Cuando: se intenta pulsar otra vez
        val boton = regla.onNodeWithText(texto(R.string.solicitud_boton_enviar)).performScrollTo()
        boton.assertIsNotEnabled()
        boton.performClick()

        // Entonces: no se pide enviar otra vez
        assertEquals(0, vecesEnviar)
    }

    @Test
    fun elErrorDeEnvioSeMuestraEncimaDelBoton() {
        // Dado: el envío ha fallado por falta de conexión
        mostrar(formularioVacio.copy(errorEnvio = R.string.solicitud_error_sin_conexion))

        // Entonces: se ve el mensaje
        regla.onNodeWithText(texto(R.string.solicitud_error_sin_conexion)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun alEditarCambianElTituloYElBoton() {
        // Dado: una solicitud que se está editando
        mostrar(formularioVacio.copy(esEdicion = true))

        // Entonces: el título y el botón son los de edición
        regla.onNodeWithText(texto(R.string.solicitud_titulo_editar)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.solicitud_boton_guardar)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun siLaSolicitudYaNoSePuedeEditarNoSeMuestraElFormulario() {
        // Dado: la protectora ya ha aceptado la solicitud que se quería editar
        mostrar(
            formularioVacio.copy(
                esEdicion = true,
                errorCargaRespuestas = R.string.solicitud_error_no_modificable
            )
        )

        // Entonces: se ve el aviso y no hay ni preguntas ni botón de guardar
        regla.onNodeWithText(texto(R.string.solicitud_error_no_modificable)).assertIsDisplayed()
        regla.onAllNodesWithText(texto(R.string.solicitud_pregunta_vivienda)).assertCountEquals(0)
        regla.onAllNodesWithText(texto(R.string.solicitud_boton_guardar)).assertCountEquals(0)
    }
}