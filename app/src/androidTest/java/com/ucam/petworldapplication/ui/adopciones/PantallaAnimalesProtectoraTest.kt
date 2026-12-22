package com.ucam.petworldapplication.ui.adopciones

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de interfaz de los animales de una protectora y sus filtros (F7-04).
 * Usan ContenidoAnimalesProtectora con estados de ejemplo, sin ViewModel ni Firebase.
 */
class PantallaAnimalesProtectoraTest {

    @get:Rule
    val regla = createAndroidComposeRule<ComponentActivity>()

    private val animales = listOf(
        Animal(id = "1", nombre = "Bruno", especie = Especie.PERRO, edadMeses = 36),
        Animal(id = "2", nombre = "Salem", especie = Especie.GATO, edadMeses = 8),
        Animal(id = "3", nombre = "Copito", especie = Especie.CONEJO, edadMeses = 14)
    )

    // Apuntan lo que se ha pulsado, en lugar del ViewModel
    private var idPulsado: String? = null
    private var especiePulsada: Especie? = null
    private var tamanoPulsado: Tamano? = null
    private var edadPulsada: RangoEdad? = null
    private var vecesLimpiar = 0
    private var vecesReintentar = 0

    private fun mostrar(estado: EstadoAnimalesProtectora) {
        regla.setContent {
            PetWorldApplicationTheme {
                ContenidoAnimalesProtectora(
                    estado = estado,
                    alPulsarAnimal = { idPulsado = it },
                    alPulsarReintentar = { vecesReintentar++ },
                    alVolver = {},
                    accionesFiltros = AccionesFiltros(
                        alPulsarEspecie = { especiePulsada = it },
                        alPulsarTamano = { tamanoPulsado = it },
                        alPulsarEdad = { edadPulsada = it },
                        alLimpiar = { vecesLimpiar++ }
                    )
                )
            }
        }
    }

    // Lee el texto de strings.xml: si se cambia, la prueba no se rompe
    private fun texto(@StringRes id: Int, vararg argumentos: Any): String =
        regla.activity.getString(id, *argumentos)

    // La cuadrícula solo crea lo que cabe en pantalla: hay que desplazarse hasta el elemento
    private fun irA(elemento: SemanticsMatcher) {
        regla.onNode(hasScrollToNodeAction()).performScrollToNode(elemento)
    }

    @Test
    fun conAnimales_seVenTodosYAlPulsarUnoAvisaConSuId() {
        // Dado: una protectora con tres animales
        mostrar(EstadoAnimalesProtectora.Exito(animales))

        // Entonces: se ven los tres
        animales.forEach { animal ->
            irA(hasText(animal.nombre))
            regla.onNodeWithText(animal.nombre).assertIsDisplayed()
        }

        // Cuando: se pulsa a Salem
        irA(hasText("Salem"))
        regla.onNodeWithText("Salem").performClick()

        // Entonces: avisa con su id
        regla.runOnIdle { assertEquals("2", idPulsado) }
    }

    @Test
    fun pulsarFiltros_despliegaLosChips() {
        // Dado: el panel de filtros empieza plegado
        mostrar(EstadoAnimalesProtectora.Exito(animales))
        regla.onNodeWithText(texto(R.string.filtros_edad_cachorro)).assertDoesNotExist()

        // Cuando: se pulsa «Filtros»
        regla.onNodeWithText(texto(R.string.filtros_boton)).performClick()

        // Entonces: se ven los tres grupos y sus chips
        regla.onNodeWithText(texto(R.string.filtros_especie)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.filtros_tamano)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.filtros_edad)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.filtros_edad_cachorro)).assertIsDisplayed()
    }

    @Test
    fun pulsarUnChip_avisaConLaOpcionElegida() {
        // Dado: el panel desplegado
        mostrar(EstadoAnimalesProtectora.Exito(animales))
        regla.onNodeWithText(texto(R.string.filtros_boton)).performClick()

        // Cuando: se pulsa un chip de cada grupo.
        // La tarjeta de Bruno también contiene «Perro»: hasTextExactly se queda solo con el chip
        regla.onNode(hasTextExactly(texto(R.string.especie_perro))).performClick()
        regla.onNodeWithText(texto(R.string.tamano_pequeno)).performClick()
        regla.onNodeWithText(texto(R.string.filtros_edad_cachorro)).performClick()

        // Entonces: cada uno llama a su acción
        regla.runOnIdle {
            assertEquals(Especie.PERRO, especiePulsada)
            assertEquals(Tamano.PEQUENO, tamanoPulsado)
            assertEquals(RangoEdad.CACHORRO, edadPulsada)
        }
    }

    @Test
    fun conFiltrosActivos_muestraCuantosHayYPermiteLimpiarlos() {
        // Dado: dos filtros activos que solo cumple Bruno
        mostrar(
            EstadoAnimalesProtectora.Exito(
                animales = animales.take(1),
                filtros = FiltrosAdopcion(
                    especies = setOf(Especie.PERRO),
                    edades = setOf(RangoEdad.ADULTO)
                )
            )
        )

        // Entonces: el botón pone «Filtros (2)»
        regla.onNodeWithText(texto(R.string.filtros_boton_activos, 2)).assertIsDisplayed()

        // Cuando: se pulsa «Limpiar filtros»
        regla.onNodeWithText(texto(R.string.filtros_limpiar)).performClick()

        // Entonces: llama a su acción
        regla.runOnIdle { assertEquals(1, vecesLimpiar) }
    }

    @Test
    fun ningunoCumpleLosFiltros_muestraElAvisoYPermiteLimpiar() {
        // Dado: la protectora tiene animales, pero ninguno cumple el filtro
        mostrar(
            EstadoAnimalesProtectora.Exito(
                animales = emptyList(),
                filtros = FiltrosAdopcion(especies = setOf(Especie.OTRO)),
                protectoraSinAnimales = false
            )
        )

        // Entonces: se ve el aviso
        regla.onNodeWithText(texto(R.string.filtros_sin_resultados)).assertIsDisplayed()

        // Cuando: se pulsa «Limpiar filtros». Sale dos veces: en el panel y debajo del aviso
        val botonesLimpiar = regla.onAllNodesWithText(texto(R.string.filtros_limpiar))
        botonesLimpiar.assertCountEquals(2)
        botonesLimpiar.onLast().performClick()

        // Entonces: llama a su acción
        regla.runOnIdle { assertEquals(1, vecesLimpiar) }
    }

    @Test
    fun protectoraSinAnimales_muestraElAvisoSinFiltros() {
        // Dado: una protectora sin animales
        mostrar(EstadoAnimalesProtectora.Exito(emptyList()))

        // Entonces: se ve el aviso y no hay nada que filtrar
        regla.onNodeWithText(texto(R.string.animales_protectora_vacio)).assertIsDisplayed()
        regla.onNodeWithText(texto(R.string.filtros_boton)).assertDoesNotExist()
    }

    @Test
    fun siFallaLaCarga_muestraElErrorYPermiteReintentar() {
        // Dado: un error al cargar
        mostrar(EstadoAnimalesProtectora.Error)
        regla.onNodeWithText(texto(R.string.animales_protectora_error)).assertIsDisplayed()

        // Cuando: se pulsa «Reintentar»
        regla.onNodeWithText(texto(R.string.comun_reintentar)).performClick()

        // Entonces: llama a su acción
        regla.runOnIdle { assertEquals(1, vecesReintentar) }
    }
}