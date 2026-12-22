package com.ucam.petworldapplication.ui.acceso

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
 * Pruebas de interfaz del inicio de sesión (F7-04).
 *
 * Se prueba ContenidoLogin con estados de ejemplo, sin ViewModel ni Firebase:
 * se comprueba que la pantalla muestra lo que dice el estado y que cada control
 * llama a su acción.
 */
class PantallaLoginTest {

    @get:Rule
    val regla = createAndroidComposeRule<ComponentActivity>()

    private fun texto(@StringRes id: Int, vararg datos: Any): String =
        regla.activity.getString(id, *datos)

    private var correoCambiado: String? = null
    private var contrasenaCambiada: String? = null
    private var vecesEntrar = 0
    private var vecesAbrirRecuperacion = 0
    private var vecesIrARegistro = 0

    private fun mostrar(estado: EstadoLogin) {
        regla.setContent {
            PetWorldApplicationTheme {
                ContenidoLogin(
                    estado = estado,
                    alCambiarCorreo = { correoCambiado = it },
                    alCambiarContrasena = { contrasenaCambiada = it },
                    alPulsarEntrar = { vecesEntrar++ },
                    alAbrirRecuperacion = { vecesAbrirRecuperacion++ },
                    alIrARegistro = { vecesIrARegistro++ }
                )
            }
        }
    }

    @Test
    fun muestraCamposBotonesYEnlaceRecuperacion() {
        // Dado: el formulario de inicio de sesión recién abierto
        mostrar(EstadoLogin())

        // Entonces: se ven el título, el subtítulo, los campos de correo y contraseña,
        // el enlace de recuperación, el botón de entrar y el enlace a registro
        regla.onNodeWithText(texto(R.string.login_titulo)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_subtitulo)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_campo_correo)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_campo_contrasena)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_olvide_contrasena)).performScrollTo().assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_boton_entrar)).performScrollTo().assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_ir_a_registro)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun conErroresCadaCampoMuestraElSuyo() {
        // Dado: un estado con errores en correo, contraseña y error general
        mostrar(
            EstadoLogin(
                errorCorreo = R.string.login_error_correo_no_valido,
                errorContrasena = R.string.login_error_contrasena_vacia,
                errorGeneral = R.string.login_error_credenciales
            )
        )

        // Entonces: se muestran los textos de error bajo cada campo y el error general
        regla.onNodeWithText(texto(R.string.login_error_correo_no_valido)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_error_contrasena_vacia)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.login_error_credenciales)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun mientrasCargaElBotonEntrarEstaDeshabilitado() {
        // Dado: el inicio de sesión en progreso
        mostrar(EstadoLogin(cargando = true))

        // Cuando: se busca el botón contenedor que tiene el indicador de carga dentro
        val boton = regla.onNode(hasAnyChild(hasContentDescription(texto(R.string.login_cargando))))
        boton.performScrollTo()
        boton.assertIsNotEnabled()
        boton.performClick()

        // Entonces: no se llama a la acción de entrar
        assertEquals(0, vecesEntrar)
    }

    @Test
    fun pulsarEntrarLlamaAIniciarSesion() {
        // Dado: el formulario con correo y contraseña escritos
        mostrar(EstadoLogin(correo = "pepe@correo.com", contrasena = "123456"))

        // Cuando: se pulsa «Entrar»
        regla.onNodeWithText(texto(R.string.login_boton_entrar)).performScrollTo().performClick()

        // Entonces: se pide iniciar sesión una vez
        assertEquals(1, vecesEntrar)
    }

    @Test
    fun pulsarOlvideContrasenaAbreElDialogoRecuperacion() {
        // Dado: la pantalla de login
        mostrar(EstadoLogin())

        // Cuando: se desplaza y pulsa «¿No recuerdas tu contraseña?»
        regla.onNodeWithText(texto(R.string.login_olvide_contrasena)).performScrollTo().performClick()

        // Entonces: se llama a la acción para abrir el diálogo de recuperación
        assertEquals(1, vecesAbrirRecuperacion)
    }

    @Test
    fun escribirEnUnCampoLlamaASuAccion() {
        // Dado: el formulario recién abierto
        mostrar(EstadoLogin())

        // Cuando: se escribe en el campo de correo
        regla.onNodeWithText(texto(R.string.login_campo_correo)).performTextInput("pepe@correo.com")

        // Entonces: la pantalla pasa el texto escrito
        assertEquals("pepe@correo.com", correoCambiado)
    }
}
