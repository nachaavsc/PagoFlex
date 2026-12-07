package com.example.pagoflex.model

import com.example.pagoflex.data.local.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermisosTest {

    private val roles = listOf(RolUsuario.CLIENTE, RolUsuario.AGENTE, RolUsuario.EJECUTIVO)

    private fun permitidos(ruta: String) = roles.filter { Permisos.puedeAcceder(it, ruta) }

    @Test
    fun nuevoCompromiso_soloAgente() {
        assertEquals(listOf(RolUsuario.AGENTE), permitidos("nuevoCompromiso"))
    }

    @Test
    fun usuarios_soloEjecutivo() {
        assertEquals(listOf(RolUsuario.EJECUTIVO), permitidos("usuarios"))
    }

    @Test
    fun pagarHistorialYFormulario_soloCliente() {
        assertEquals(listOf(RolUsuario.CLIENTE), permitidos("confirmarPago/{compromisoId}"))
        assertEquals(listOf(RolUsuario.CLIENTE), permitidos("confirmarPago/7"))
        assertEquals(listOf(RolUsuario.CLIENTE), permitidos("historial"))
        assertEquals(listOf(RolUsuario.CLIENTE), permitidos("formulario"))
    }

    @Test
    fun rutasComunes_todosLosRoles() {
        listOf("home", "perfil", "editarPerfil", "cambiarClave", "compromisos", "incidencias").forEach { ruta ->
            assertEquals(ruta, roles, permitidos(ruta))
        }
    }

    @Test
    fun sinRolOGestorAntiguo_noAccedeARutasRestringidas() {
        assertFalse(Permisos.puedeAcceder(null, "home"))
        assertFalse(Permisos.puedeAcceder("GESTOR", "nuevoCompromiso"))
        assertFalse(Permisos.puedeAcceder("GESTOR", "usuarios"))
        assertTrue(Permisos.puedeAcceder("GESTOR", "home"))
    }

    @Test
    fun rolUsuario_etiquetasYPersonal() {
        assertEquals("Cliente", RolUsuario.etiqueta(RolUsuario.CLIENTE))
        assertEquals("Agente de cobranza", RolUsuario.etiqueta(RolUsuario.AGENTE))
        assertEquals("Ejecutivo de cuentas", RolUsuario.etiqueta(RolUsuario.EJECUTIVO))
        assertFalse(RolUsuario.esPersonal(RolUsuario.CLIENTE))
        assertTrue(RolUsuario.esPersonal(RolUsuario.AGENTE))
        assertTrue(RolUsuario.esPersonal(RolUsuario.EJECUTIVO))
        assertFalse(RolUsuario.esPersonal(null))
    }
}
