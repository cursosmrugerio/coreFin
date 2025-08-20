package com.financiero.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OperacionController.class)
@DisplayName("Operacion Controller Tests")
class OperacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Setup común si es necesario
    }

    @Test
    @DisplayName("GET /api/operaciones - Debe retornar lista completa de operaciones")
    void obtenerOperaciones_DebeRetornarListaCompleta() throws Exception {
        mockMvc.perform(get("/api/operaciones")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.operaciones").exists())
                .andExpect(jsonPath("$.operaciones").isArray())
                .andExpect(jsonPath("$.operaciones.length()").value(6))
                .andExpect(jsonPath("$.total").value(6))
                .andExpect(jsonPath("$.timestamp").exists())
                
                // Verificar estructura de primera operación
                .andExpect(jsonPath("$.operaciones[0].cveOperacion").value("FACTURA_VENTA"))
                .andExpect(jsonPath("$.operaciones[0].descripcion").value("Facturación de Venta"))
                .andExpect(jsonPath("$.operaciones[0].cveAfectaSaldo").value("D"))
                .andExpect(jsonPath("$.operaciones[0].descripcionAfectacion").value("Débito - Disminuye el saldo"))
                
                // Verificar algunas operaciones específicas
                .andExpect(jsonPath("$.operaciones[1].cveOperacion").value("PAGO_PRESTAMO"))
                .andExpect(jsonPath("$.operaciones[1].cveAfectaSaldo").value("I"))
                .andExpect(jsonPath("$.operaciones[2].cveOperacion").value("CARGO_MORA"));
    }

    @Test
    @DisplayName("GET /api/operaciones/{cveOperacion} - Debe retornar operación específica FACTURA_VENTA")
    void obtenerOperacion_FacturaVenta_DebeRetornarDetalles() throws Exception {
        mockMvc.perform(get("/api/operaciones/FACTURA_VENTA")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cveOperacion").value("FACTURA_VENTA"))
                .andExpect(jsonPath("$.descripcion").value("Facturación de Venta"))
                .andExpect(jsonPath("$.cveAfectaSaldo").value("D"))
                .andExpect(jsonPath("$.cveMercado").value("NORMAL"))
                .andExpect(jsonPath("$.bAutomatico").value(true))
                .andExpect(jsonPath("$.descripcionCompleta").exists())
                .andExpect(jsonPath("$.descripcionCompleta").value("Registro de ventas de productos o servicios con generación automática de IVA"));
    }

    @Test
    @DisplayName("GET /api/operaciones/{cveOperacion} - Debe retornar operación específica PAGO_PRESTAMO")
    void obtenerOperacion_PagoPrestamo_DebeRetornarDetalles() throws Exception {
        mockMvc.perform(get("/api/operaciones/PAGO_PRESTAMO")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cveOperacion").value("PAGO_PRESTAMO"))
                .andExpect(jsonPath("$.descripcion").value("Pago de Préstamo"))
                .andExpect(jsonPath("$.cveAfectaSaldo").value("I"))
                .andExpect(jsonPath("$.cveMercado").value("PRESTAMO"))
                .andExpect(jsonPath("$.bAutomatico").value(true))
                .andExpect(jsonPath("$.descripcionCompleta").value("Registro de pagos de préstamos con cálculo automático de capital, intereses y comisiones"));
    }

    @Test
    @DisplayName("GET /api/operaciones/{cveOperacion} - Debe retornar 404 para operación inexistente")
    void obtenerOperacion_Inexistente_DebeRetornar404() throws Exception {
        mockMvc.perform(get("/api/operaciones/OPERACION_INEXISTENTE")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/operaciones/{cveOperacion}/validar - Debe validar operación existente como válida")
    void validarOperacion_Existente_DebeRetornarValida() throws Exception {
        mockMvc.perform(get("/api/operaciones/FACTURA_VENTA/validar")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cveOperacion").value("FACTURA_VENTA"))
                .andExpect(jsonPath("$.esValida").value(true))
                .andExpect(jsonPath("$.mensaje").value("Operación válida y disponible"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/operaciones/{cveOperacion}/validar - Debe validar operación inexistente como inválida")
    void validarOperacion_Inexistente_DebeRetornarInvalida() throws Exception {
        mockMvc.perform(get("/api/operaciones/OPERACION_FALSA/validar")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cveOperacion").value("OPERACION_FALSA"))
                .andExpect(jsonPath("$.esValida").value(false))
                .andExpect(jsonPath("$.mensaje").value("Operación no encontrada o no disponible"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/operaciones/health - Debe retornar estado de salud UP")
    void healthCheck_DebeRetornarStatusUP() throws Exception {
        mockMvc.perform(get("/api/operaciones/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("OperacionController"))
                .andExpect(jsonPath("$.operacionesDisponibles").value(6))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Verificar que todas las operaciones principales están incluidas")
    void verificarOperacionesPrincipalesIncluidas() throws Exception {
        mockMvc.perform(get("/api/operaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'FACTURA_VENTA')]").exists())
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'PAGO_PRESTAMO')]").exists())
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'CARGO_MORA')]").exists())
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'ABONO_INTERES')]").exists())
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'COMISION_SERVICIO')]").exists())
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'DEPOSITO_GARANTIA')]").exists());
    }

    @Test
    @DisplayName("Verificar estructura de respuesta - Todos los campos requeridos presentes")
    void verificarEstructuraRespuestaCompleta() throws Exception {
        mockMvc.perform(get("/api/operaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operaciones[0].cveOperacion").isString())
                .andExpect(jsonPath("$.operaciones[0].descripcion").isString())
                .andExpect(jsonPath("$.operaciones[0].cveAfectaSaldo").isString())
                .andExpect(jsonPath("$.operaciones[0].descripcionAfectacion").isString());
    }

    @Test
    @DisplayName("Verificar tipos de afectación de saldo - D e I")
    void verificarTiposAfectacionSaldo() throws Exception {
        mockMvc.perform(get("/api/operaciones"))
                .andExpect(status().isOk())
                // Verificar que FACTURA_VENTA es débito (D)
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'FACTURA_VENTA')].cveAfectaSaldo").value("D"))
                // Verificar que PAGO_PRESTAMO es incremento (I)
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'PAGO_PRESTAMO')].cveAfectaSaldo").value("I"))
                // Verificar que CARGO_MORA es débito (D)
                .andExpect(jsonPath("$.operaciones[?(@.cveOperacion == 'CARGO_MORA')].cveAfectaSaldo").value("D"));
    }

    @Test
    @DisplayName("Verificar validación de múltiples operaciones válidas")
    void verificarValidacionOperacionesValidas() throws Exception {
        String[] operacionesValidas = {
                "FACTURA_VENTA", "PAGO_PRESTAMO", "CARGO_MORA", 
                "ABONO_INTERES", "COMISION_SERVICIO", "DEPOSITO_GARANTIA"
        };

        for (String operacion : operacionesValidas) {
            mockMvc.perform(get("/api/operaciones/" + operacion + "/validar"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.esValida").value(true));
        }
    }

    @Test
    @DisplayName("GET /api/operaciones/CARGO_MORA - Debe retornar detalles específicos de CARGO_MORA")
    void obtenerOperacion_CargoMora_DebeRetornarDetalles() throws Exception {
        mockMvc.perform(get("/api/operaciones/CARGO_MORA")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cveOperacion").value("CARGO_MORA"))
                .andExpect(jsonPath("$.descripcion").value("Cargo por Mora"))
                .andExpect(jsonPath("$.cveAfectaSaldo").value("D"))
                .andExpect(jsonPath("$.cveMercado").value("NORMAL"))
                .andExpect(jsonPath("$.bAutomatico").value(true))
                .andExpect(jsonPath("$.descripcionCompleta").value("Aplicación automática de cargos por pagos tardíos o vencidos"));
    }
}