package com.example.pagoflex.model

import com.example.pagoflex.data.local.RolUsuario

object Permisos {

    private val soloCliente = setOf("confirmarPago", "historial", "formulario")
    private val soloAgente = setOf("nuevoCompromiso")
    private val soloEjecutivo = setOf("usuarios")

    fun puedeAcceder(rol: String?, ruta: String): Boolean {
        if (rol == null) return false
        return when (ruta.substringBefore("/")) {
            in soloCliente -> rol == RolUsuario.CLIENTE
            in soloAgente -> rol == RolUsuario.AGENTE
            in soloEjecutivo -> rol == RolUsuario.EJECUTIVO
            else -> true
        }
    }
}
