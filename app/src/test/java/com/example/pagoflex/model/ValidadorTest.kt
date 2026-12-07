package com.example.pagoflex.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadorTest {

    @Test
    fun nombre_conNumerosOSimbolos_esRechazado() {
        assertEquals("El nombre solo puede contener letras", Validador.nombre("Ana2"))
        assertEquals("El nombre solo puede contener letras", Validador.nombre("Juan Pérez 3"))
        assertEquals("El nombre solo puede contener letras", Validador.nombre("Ana@pagoflex"))
        assertEquals("El nombre solo puede contener letras", Validador.nombre("-Ana"))
    }

    @Test
    fun nombre_conTildesEspaciosApostrofoYGuion_esValido() {
        assertNull(Validador.nombre("María José Núñez"))
        assertNull(Validador.nombre("Bernardo O'Higgins"))
        assertNull(Validador.nombre("Pérez-Cotapos"))
        assertNull(Validador.nombre("  Ana  "))
    }

    @Test
    fun nombre_vacioCortoOLargo_mantieneSusMensajes() {
        assertEquals("El nombre es obligatorio", Validador.nombre("  "))
        assertEquals("El nombre debe tener al menos 3 caracteres", Validador.nombre("Al"))
        assertEquals("El nombre no puede superar 60 caracteres", Validador.nombre("A".repeat(61)))
        assertNull(Validador.nombre("A".repeat(60)))
    }

    @Test
    fun largo_validaMinimoYMaximo() {
        assertEquals("El concepto debe tener al menos 3 caracteres", Validador.largo("ab", "El concepto", 3, 60))
        assertEquals("La organización no puede superar 60 caracteres", Validador.largo("x".repeat(61), "La organización", 3, 60))
        assertNull(Validador.largo("Arriendo mensual", "El concepto", 3, 60))
        assertNull(Validador.largo("abc", "El concepto", 3, 60))
        assertNull(Validador.largo("x".repeat(60), "El concepto", 3, 60))
    }

    @Test
    fun direccion_esOpcionalPeroConLargoRazonable() {
        assertNull(Validador.direccion(""))
        assertNull(Validador.direccion("Av. Providencia 1234, Santiago"))
        assertEquals("La dirección debe tener al menos 5 caracteres", Validador.direccion("Av 1"))
        assertEquals("La dirección no puede superar 100 caracteres", Validador.direccion("a".repeat(101)))
    }
}
