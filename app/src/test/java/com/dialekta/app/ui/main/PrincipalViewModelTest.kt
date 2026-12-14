package com.dialekta.app.ui.main

import com.dialekta.app.data.repository.ModuloRepository
import com.dialekta.app.model.Modulo
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrincipalViewModelTest {

    private val repository: ModuloRepository = mockk()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarModulos actualiza el StateFlow de modulos`() = runTest(testDispatcher) {
        val modulosPrueba = listOf(
            Modulo(id = 1, titulo = "Modulo Test", descripcion = "Desc", categoria = "Cat", orden = 1, estado = "published")
        )
        coEvery { repository.getModulos() } returns modulosPrueba

        val viewModel = PrincipalViewModel(repository)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(modulosPrueba, viewModel.modulos.value)
    }
}
