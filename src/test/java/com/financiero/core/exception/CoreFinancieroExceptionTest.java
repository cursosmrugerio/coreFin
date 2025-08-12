package com.financiero.core.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoreFinancieroExceptionTest {

    @Test
    void constructor_ConMensaje_DebeCrearExcepcionCorrectamente() {
        // Arrange
        String mensaje = "Error de prueba";

        // Act
        CoreFinancieroException exception = new CoreFinancieroException(mensaje);

        // Assert
        assertEquals(mensaje, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void constructor_ConMensajeYCausa_DebeCrearExcepcionCorrectamente() {
        // Arrange
        String mensaje = "Error de prueba";
        RuntimeException causa = new RuntimeException("Causa del error");

        // Act
        CoreFinancieroException exception = new CoreFinancieroException(mensaje, causa);

        // Assert
        assertEquals(mensaje, exception.getMessage());
        assertEquals(causa, exception.getCause());
    }

    @Test
    void constructor_ConCodigoYMensaje_DebeCrearExcepcionCorrectamente() {
        // Arrange
        String codigo = "TEST_ERROR";
        String mensaje = "Error de prueba";

        // Act
        CoreFinancieroException exception = new CoreFinancieroException(codigo, mensaje);

        // Assert
        assertEquals(mensaje, exception.getMessage());
        assertEquals(codigo, exception.getCodigoError());
        assertNull(exception.getCause());
    }
}