package com.example.pagoflex.viewmodel

import com.example.pagoflex.data.local.RolUsuario
import com.example.pagoflex.data.local.UsuarioEntity
import com.example.pagoflex.data.repository.DatosPrueba
import com.example.pagoflex.data.repository.PagoFlexRepository
import com.example.pagoflex.data.repository.ReglaCorrutinas
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class IncidenciasViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    private val repository = mockk<PagoFlexRepository> {
        every { usuarioActual } returns this@IncidenciasViewModelTest.usuarioActual
        coEvery { sincronizar() } returns true
        every { incidencias } returns flowOf(listOf(DatosPrueba.incidencia(id = 4, usuarioId = 1)))
        every { clientes } returns flowOf(listOf(DatosPrueba.usuario(id = 1, nombre = "Ana")))
        coEvery { resolverIncidencia(any()) } returns Unit
    }

    private fun TestScope.crearViewModel() = IncidenciasViewModel(repository).also { viewModel ->
        backgroundScope.launch { viewModel.incidencias.collect {} }
        backgroundScope.launch { viewModel.esPersonal.collect {} }
        backgroundScope.launch { viewModel.puedeReportar.collect {} }
        backgroundScope.launch { viewModel.puedeResolver.collect {} }
    }

    @Test
    fun agente_veTodasLasIncidenciasYPuedeResolver() = runTest(regla.dispatcher) {
        usuarioActual.value = DatosPrueba.usuario(id = 2, rol = RolUsuario.AGENTE)
        val viewModel = crearViewModel()

        assertTrue(viewModel.esPersonal.value)
        assertTrue(viewModel.puedeResolver.value)
        assertFalse(viewModel.puedeReportar.value)
        assertEquals(listOf("Ana"), viewModel.incidencias.value.map { it.nombreCliente })

        viewModel.resolverIncidencia(DatosPrueba.incidencia(id = 4))

        coVerify { repository.resolverIncidencia(4) }
        assertTrue(viewModel.eventos.first() is EventoUI.Exito)
    }

    @Test
    fun ejecutivo_veTodasLasIncidenciasPeroNoResuelve() = runTest(regla.dispatcher) {
        usuarioActual.value = DatosPrueba.usuario(id = 3, rol = RolUsuario.EJECUTIVO)
        val viewModel = crearViewModel()

        assertTrue(viewModel.esPersonal.value)
        assertFalse(viewModel.puedeResolver.value)
        assertFalse(viewModel.puedeReportar.value)
        assertEquals(1, viewModel.incidencias.value.size)

        viewModel.resolverIncidencia(DatosPrueba.incidencia(id = 4))

        coVerify(exactly = 0) { repository.resolverIncidencia(any()) }
        assertEquals(EventoUI.Error("Solo un agente puede resolver incidencias"), viewModel.eventos.first())
    }

    @Test
    fun detalle_menorA10Caracteres_muestraError() = runTest(regla.dispatcher) {
        usuarioActual.value = DatosPrueba.usuario(id = 1)
        every { repository.incidenciasDeUsuario(1) } returns flowOf(emptyList())
        val viewModel = crearViewModel()

        viewModel.onDetalleChange("corto")
        assertEquals("La descripción debe tener al menos 10 caracteres", viewModel.uiState.value.detalleError)

        viewModel.onDetalleChange("1234567890")
        assertEquals(null, viewModel.uiState.value.detalleError)
    }

    @Test
    fun cliente_puedeReportarPeroNoResolver() = runTest(regla.dispatcher) {
        every { repository.incidenciasDeUsuario(1) } returns flowOf(listOf(DatosPrueba.incidencia(id = 4, usuarioId = 1)))
        usuarioActual.value = DatosPrueba.usuario(id = 1)
        val viewModel = crearViewModel()

        assertFalse(viewModel.esPersonal.value)
        assertTrue(viewModel.puedeReportar.value)
        assertFalse(viewModel.puedeResolver.value)
    }
}
