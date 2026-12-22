package com.ucam.petworldapplication.ui.acceso

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de interfaz del registro de usuario (F7-04).
 *
 * Se prueba ContenidoRegistro con estados de ejemplo, sin ViewModel ni Firebase:
 * se comprueba que la pantalla muestra lo que dice el estado y que cada control
 * llama a su acción.
 */
class PantallaRegistroTest {

    @get:Rule
    val regla = createAndroidComposeRule<ComponentActivity>()

    private fun texto(@StringRes id: Int, vararg datos: Any): String =
        regla.activity.getString(id, *datos)

    private var nombreCambiado: String? = null
    private var correoCambiado: String? = null
    private var contrasenaCambiada: String? = null
    private var vecesCrear = 0
    private var vecesIrALogin = 0

    private fun mostrar(estado: EstadoRegistro) {
        regla.setContent {
            PetWorldApplicationTheme {
                ContenidoRegistro(
                    estado = estado,
                    alCambiarNombre = { nombreCambiado = it },
                    alCambiarCorreo = { correoCambiado = it },
                    alCambiarContrasena = { contrasenaCambiada = it },
                    alPulsarCrear = { vecesCrear++ },
                    alIrALogin = { vecesIrALogin++ }
                )
            }
        }
    }

    @Test
    fun muestraCamposYBotonCrearCuenta() {
        // Dado: el formulario de registro recién abierto
        mostrar(EstadoRegistro())

        // Entonces: se ven el título, los campos de nombre, correo y contraseña, y los botones
        regla.onAllNodesWithText(texto(R.string.registro_titulo)).onFirst().assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.registro_campo_nombre)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.registro_campo_correo)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.registro_campo_contrasena)).assertIsDisplayed()
        regla.onNode(hasText(texto(R.string.registro_boton_crear)) and hasClickAction()).performScrollTo().assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.registro_ir_a_login)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun conErroresCadaCampoMuestraElSuyo() {
        // Dado: un estado con errores en nombre, correo y contraseña
        mostrar(
            EstadoRegistro(
                errorNombre = R.string.registro_error_nombre_vacio,
                errorCorreo = R.string.registro_error_correo_no_valido,
                errorContrasena = R.string.registro_error_contrasena_corta
            )
        )

        // Entonces: se muestran los mensajes de error bajo los campos
        regla.onNodeWithText(texto(R.string.registro_error_nombre_vacio)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.registro_error_correo_no_valido)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.registro_error_contrasena_corta)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun mientrasCargaElBotonCrearEstaDeshabilitado() {
        // Dado: el registro en progreso
        mostrar(EstadoRegistro(cargando = true))

        // Cuando: se busca el botón en carga y se intenta pulsar
        val boton = regla.onNode(hasAnyChild(hasContentDescription(texto(R.string.registro_cargando))))
        boton.performScrollTo()
        boton.assertIsNotEnabled()
        boton.performClick()

        // Entonces: no se llama a la acción de registrar
        assertEquals(0, vecesCrear)
    }

    @Test
    fun pulsarCrearCuentaLlamaARegistrar() {
        // Dado: el formulario con datos completos
        mostrar(EstadoRegistro(nombre = "Elena", correo = "elena@correo.com", contrasena = "123456"))

        // Cuando: se pulsa el botón «Crear cuenta»
        regla.onNode(hasText(texto(R.string.registro_boton_crear)) and hasClickAction()).performScrollTo().performClick()

        // Entonces: se pide registrar una vez
        assertEquals(1, vecesCrear)
    }

    @Test
    fun escribirEnUnCampoLlamaASuAccion() {
        // Dado: el formulario recién abierto
        mostrar(EstadoRegistro())

        // Cuando: se escribe en el campo de nombre
        regla.onNodeWithText(texto(R.string.registro_campo_nombre)).performTextInput("Elena")

        // Entonces: la pantalla pasa el texto escrito
        assertEquals("Elena", nombreCambiado)
    }
}
