package com.example.pagoflex.model

import com.example.pagoflex.data.local.RolUsuario

/**
 * Qué pantallas puede abrir cada rol. AppNavigation lo usa para devolver al inicio
 * a quien intente entrar a una ruta que no le corresponde.
 */
object Permisos {

    private val soloCliente = setOf("confirmarPago", "historial", "formulario")
    private val soloAgente = setOf("nuevoCompromiso")
    private val soloEjecutivo = setOf("usuarios")

    fun puedeAcceder(rol: String?, ruta: String): Boolean {
        if (rol == null) return false
        // "confirmarPago/{compromisoId}" se revisa como "confirmarPago"
        return when (ruta.substringBefore("/")) {
            in soloCliente -> rol == RolUsuario.CLIENTE
            in soloAgente -> rol == RolUsuario.AGENTE
            in soloEjecutivo -> rol == RolUsuario.EJECUTIVO
            else -> true
        }
    }
}
