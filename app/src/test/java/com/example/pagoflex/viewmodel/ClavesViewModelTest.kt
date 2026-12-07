package com.example.pagoflex.viewmodel

import com.example.pagoflex.data.repository.PagoFlexRepository
import com.example.pagoflex.data.repository.ReglaCorrutinas
import com.example.pagoflex.data.repository.ServidorNoDisponibleException
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ClavesViewModelTest {

    @get:Rule
    val regla = ReglaCorrutinas()

    private val repository = mockk<PagoFlexRepository>()

    private fun cambiarClaveConDatosValidos() = CambiarClaveViewModel(repository).apply {
        onClaveActualChange("Clave#2024")
        onClaveChange("Nueva#2025")
        onConfirmarClaveChange("Nueva#2025")
        cambiarClave()
    }

    private fun recuperarClaveConDatosValidos() = RecuperarClaveViewModel(repository).apply {
        onCorreoChange("ana@pagoflex.cl")
        onTelefonoChange("+56912345678")
        onClaveChange("Nueva#2025")
        onConfirmarClaveChange("Nueva#2025")
        restablecerClave()
    }

    @Test
    fun cambiarClave_claveActualRechazadaPorServidor_marcaElCampo() {
        coEvery { repository.cambiarClave("Clave#2024", "Nueva#2025") } returns false

        val estado = cambiarClaveConDatosValidos().uiState.value

        assertEquals("La clave actual no es correcta", estado.claveActualError)
        assertNull(estado.errorGeneral)
        assertFalse(estado.cargando)
    }

    @Test
    fun cambiarClave_servidorNoDisponible_muestraErrorDeConexion() {
        coEvery { repository.cambiarClave(any(), any()) } throws ServidorNoDisponibleException()

        val estado = cambiarClaveConDatosValidos().uiState.value

        assertEquals(ERROR_CONEXION, estado.errorGeneral)
        assertNull(estado.claveActualError)
        assertFalse(estado.cargando)
    }

    @Test
    fun cambiarClave_aceptada_muestraMensajeDeExito() {
        coEvery { repository.cambiarClave("Clave#2024", "Nueva#2025") } returns true

        assertEquals("Clave actualizada correctamente", cambiarClaveConDatosValidos().uiState.value.mensajeExito)
    }

    @Test
    fun recuperarClave_datosQueNoCoinciden_muestraErrorGeneral() {
        coEvery { repository.restablecerClave("ana@pagoflex.cl", "+56912345678", "Nueva#2025") } returns false

        val estado = recuperarClaveConDatosValidos().uiState.value

        assertEquals("No encontramos una cuenta con ese correo y teléfono", estado.errorGeneral)
        assertNull(estado.mensajeExito)
    }

    @Test
    fun recuperarClave_servidorNoDisponible_muestraErrorDeConexion() {
        coEvery { repository.restablecerClave(any(), any(), any()) } throws ServidorNoDisponibleException()

        val estado = recuperarClaveConDatosValidos().uiState.value

        assertEquals(ERROR_CONEXION, estado.errorGeneral)
        assertFalse(estado.cargando)
    }
}
