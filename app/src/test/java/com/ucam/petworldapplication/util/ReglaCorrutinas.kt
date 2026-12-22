package com.ucam.petworldapplication.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regla para las pruebas de ViewModels (F7-03).
 *
 * `viewModelScope` usa `Dispatchers.Main`, que en una prueba normal (sin móvil) no existe.
 * Esta regla lo cambia por un dispatcher de prueba antes de cada test y lo deja como estaba al
 * terminar. Como `runTest` usa el mismo reloj, con `advanceUntilIdle()` se espera a que terminen
 * todas las corrutinas del ViewModel, sin esperas reales.
 *
 * Uso:
 * ```
 * @get:Rule
 * val reglaCorrutinas = ReglaCorrutinas()
 * ```
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReglaCorrutinas(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}