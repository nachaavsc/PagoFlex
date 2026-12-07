package com.example.pagoflex.viewmodel

sealed interface EventoUI {
    val mensaje: String

    data class Exito(override val mensaje: String) : EventoUI

    data class Error(override val mensaje: String) : EventoUI
}

/** Mensaje cuando el servidor no responde (distinto de un error de datos del usuario). */
const val ERROR_CONEXION = "No pudimos conectar con el servidor. Intenta nuevamente."
