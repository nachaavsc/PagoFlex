package com.example.pagoflex.data.repository

/**
 * El gateway respondió, pero con un error que no es de credenciales
 * (por ejemplo 503 cuando el microservicio aún no se registra en Eureka).
 */
class ServidorNoDisponibleException : Exception("No pudimos conectar con el servidor")
