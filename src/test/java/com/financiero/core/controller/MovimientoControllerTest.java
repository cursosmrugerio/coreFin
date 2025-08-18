package com.financiero.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financiero.core.entity.PfinMovimiento;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.MovimientoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para MovimientoController
 * Valida el comportamiento de los endpoints de procesamiento de movimientos
 */
@WebMvcTest(MovimientoController.class)
@DisplayName("MovimientoController - Pruebas unitarias")
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovimientoService movimientoService;

    @Autowired
    private ObjectMapper objectMapper;

    private PfinMovimiento movimiento;

    @BeforeEach
    void setUp() {
        // Movimiento de prueba
        movimiento = new PfinMovimiento();
        movimiento.setCveGpoEmpresa("001");
        movimiento.setCveEmpresa("001");
        movimiento.setIdMovimiento(100L);
        movimiento.setIdPreMovimiento(1L);
        movimiento.setIdCuenta(1001L);
        movimiento.setCveOperacion("DEPOSITO");
        movimiento.setCveDivisa("MXN");
        movimiento.setImpNeto(new BigDecimal("5000.00"));
        movimiento.setFOperacion(LocalDate.now().minusDays(1));
        movimiento.setFLiquidacion(LocalDate.now());
        movimiento.setSitMovimiento("PV");
        movimiento.setCveUsuario("TEST_USER");
        movimiento.setTxReferencia("REF-001");
        movimiento.setFhRegistro(LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /api/movimientos/{gpoEmpresa}/{empresa}/procesar/{id} - Debe procesar pre-movimiento")
    void procesarPreMovimiento_ConUsuarioValido_DebeRetornar201() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "TEST_USER");
        
        when(movimientoService.procesarPreMovimiento("001", "001", 1L, "TEST_USER"))
                .thenReturn(movimiento);

        // Act & Assert
        mockMvc.perform(post("/api/movimientos/001/001/procesar/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idMovimiento").value(100))
                .andExpect(jsonPath("$.idPreMovimiento").value(1))
                .andExpect(jsonPath("$.sitMovimiento").value("PV"))
                .andExpect(jsonPath("$.impNeto").value(5000.00));

        verify(movimientoService).procesarPreMovimiento("001", "001", 1L, "TEST_USER");
    }

    @Test
    @DisplayName("POST /api/movimientos/{gpoEmpresa}/{empresa}/procesar/{id} - Debe validar usuario requerido")
    void procesarPreMovimiento_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of(); // Sin usuario

        // Act & Assert
        mockMvc.perform(post("/api/movimientos/001/001/procesar/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));

        verify(movimientoService, never()).procesarPreMovimiento(any(), any(), any(), any());
    }

    @Test
    @DisplayName("POST /api/movimientos/{gpoEmpresa}/{empresa}/procesar/{id} - Debe manejar error de negocio")
    void procesarPreMovimiento_ConErrorNegocio_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "TEST_USER");
        
        when(movimientoService.procesarPreMovimiento("001", "001", 1L, "TEST_USER"))
                .thenThrow(new CoreFinancieroException("Pre-movimiento no válido para procesamiento"));

        // Act & Assert
        mockMvc.perform(post("/api/movimientos/001/001/procesar/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Pre-movimiento no válido para procesamiento"));
    }

    @Test
    @DisplayName("PUT /api/movimientos/{gpoEmpresa}/{empresa}/{id}/confirmar - Debe confirmar movimiento")
    void confirmarMovimiento_ConUsuarioValido_DebeRetornar200() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "ADMIN_USER");
        movimiento.setSitMovimiento("PR");
        
        when(movimientoService.confirmarMovimiento("001", "001", 100L, "ADMIN_USER"))
                .thenReturn(movimiento);

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/confirmar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sitMovimiento").value("PR"));

        verify(movimientoService).confirmarMovimiento("001", "001", 100L, "ADMIN_USER");
    }

    @Test
    @DisplayName("PUT /api/movimientos/{gpoEmpresa}/{empresa}/{id}/confirmar - Debe validar usuario requerido")
    void confirmarMovimiento_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of(); // Sin usuario

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/confirmar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("PUT /api/movimientos/{gpoEmpresa}/{empresa}/{id}/reversar - Debe reversar movimiento")
    void reversarMovimiento_ConDatosValidos_DebeRetornar200() throws Exception {
        // Arrange
        Map<String, String> request = Map.of(
                "usuario", "ADMIN_USER",
                "motivo", "Error en procesamiento"
        );
        movimiento.setSitMovimiento("CA");
        
        when(movimientoService.reversarMovimiento("001", "001", 100L, "ADMIN_USER", "Error en procesamiento"))
                .thenReturn(movimiento);

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/reversar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sitMovimiento").value("CA"));
    }

    @Test
    @DisplayName("PUT /api/movimientos/{gpoEmpresa}/{empresa}/{id}/reversar - Debe validar usuario requerido")
    void reversarMovimiento_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("motivo", "Error");

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/reversar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("PUT /api/movimientos/{gpoEmpresa}/{empresa}/{id}/cancelar - Debe cancelar movimiento real")
    void cancelarMovimientoReal_ConDatosValidos_DebeRetornar200() throws Exception {
        // Arrange
        Map<String, String> request = Map.of(
                "usuario", "ADMIN_USER",
                "motivo", "Cancelación por solicitud"
        );
        
        PfinMovimiento movimientoReversa = new PfinMovimiento();
        movimientoReversa.setIdMovimiento(200L);
        movimientoReversa.setSitMovimiento("PR");
        
        when(movimientoService.cancelarMovimientoReal("001", "001", 100L, "ADMIN_USER", "Cancelación por solicitud"))
                .thenReturn(movimientoReversa);

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/cancelar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientoOriginal").value(100))
                .andExpect(jsonPath("$.movimientoReversa.idMovimiento").value(200))
                .andExpect(jsonPath("$.mensaje").value("Movimiento cancelado exitosamente"));
    }

    @Test
    @DisplayName("PUT /api/movimientos/{gpoEmpresa}/{empresa}/{id}/cancelar - Debe validar usuario requerido")
    void cancelarMovimientoReal_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("motivo", "Cancelación");

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/cancelar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa}/{id} - Debe obtener movimiento por ID")
    void obtenerMovimiento_CuandoExiste_DebeRetornar200() throws Exception {
        // Arrange
        when(movimientoService.obtenerMovimientoPorId("001", "001", 100L))
                .thenReturn(Optional.of(movimiento));

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMovimiento").value(100))
                .andExpect(jsonPath("$.impNeto").value(5000.00));
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa}/{id} - Debe retornar 404 si no existe")
    void obtenerMovimiento_CuandoNoExiste_DebeRetornar404() throws Exception {
        // Arrange
        when(movimientoService.obtenerMovimientoPorId("001", "001", 999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa}/{id}/conceptos - Debe obtener movimiento con conceptos")
    void obtenerMovimientoConConceptos_CuandoExiste_DebeRetornar200() throws Exception {
        // Arrange
        when(movimientoService.obtenerMovimientoConConceptos("001", "001", 100L))
                .thenReturn(Optional.of(movimiento));

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/100/conceptos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idMovimiento").value(100));
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa} - Debe listar movimientos con filtros")
    void listarMovimientos_ConFiltros_DebeRetornarPaginado() throws Exception {
        // Arrange
        List<PfinMovimiento> movimientos = Arrays.asList(movimiento);
        Page<PfinMovimiento> page = new PageImpl<>(movimientos, PageRequest.of(0, 10), 1);
        
        when(movimientoService.listarMovimientos(
                eq("001"), eq("001"), eq("PV"), eq(1001L), 
                any(LocalDate.class), any(LocalDate.class), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001")
                .param("estado", "PV")
                .param("idCuenta", "1001")
                .param("fechaInicio", "2025-01-10")
                .param("fechaFin", "2025-01-10")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idMovimiento").value(100))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa}/cuenta/{id} - Debe obtener movimientos por cuenta")
    void obtenerMovimientosPorCuenta_ConIdCuentaValida_DebeRetornarMovimientos() throws Exception {
        // Arrange
        List<PfinMovimiento> movimientos = Arrays.asList(movimiento);
        when(movimientoService.obtenerMovimientosPorCuenta("001", "001", 1001L))
                .thenReturn(movimientos);

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/cuenta/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientos").isArray())
                .andExpect(jsonPath("$.movimientos[0].idMovimiento").value(100))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.idCuenta").value(1001));
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa}/estadisticas - Debe obtener estadísticas")
    void obtenerEstadisticas_ConParametrosValidos_DebeRetornarEstadisticas() throws Exception {
        // Arrange
        Object[] estadisticas = {
                Map.of("fecha", "2025-01-10", "cantidad", 5),
                15L,  // totalProcesadosVirtuales
                8L,   // totalProcesadosReales
                new BigDecimal("75000.00") // importeProcesadoReal
        };
        
        when(movimientoService.obtenerEstadisticasPorFecha(
                eq("001"), eq("001"), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(estadisticas);

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/estadisticas")
                .param("fechaInicio", "2025-01-10")
                .param("fechaFin", "2025-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProcesadosVirtuales").value(15))
                .andExpect(jsonPath("$.totalProcesadosReales").value(8));
    }

    @Test
    @DisplayName("GET /api/movimientos/{gpoEmpresa}/{empresa}/resumen-estados - Debe obtener resumen de estados")
    void obtenerResumenEstados_DebeRetornarResumen() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/resumen-estados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Endpoint para resumen de estados implementado"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    @Test
    @DisplayName("GET /api/movimientos/health - Debe retornar estado de salud")
    void healthCheck_DebeRetornarEstadoOK() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movimientos/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("MovimientoController"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    @Test
    @DisplayName("Debe manejar excepciones de negocio con error 400")
    void cuandoExcepcionNegocio_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "TEST_USER");
        
        when(movimientoService.confirmarMovimiento("001", "001", 100L, "TEST_USER"))
                .thenThrow(new CoreFinancieroException("Movimiento no puede ser confirmado"));

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/confirmar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Movimiento no puede ser confirmado"));
    }

    @Test
    @DisplayName("Debe manejar excepciones internas con error 500")
    void cuandoExcepcionInterna_DebeRetornar500() throws Exception {
        // Arrange
        when(movimientoService.obtenerMovimientoPorId("001", "001", 100L))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(get("/api/movimientos/001/001/100"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Debe validar formato JSON inválido")
    void cuandoJSONInvalido_DebeRetornar400() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/movimientos/001/001/procesar/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debe permitir motivo opcional en reversión")
    void reversarMovimiento_ConMotivoOpcional_DebePermitirNulo() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "ADMIN_USER");
        movimiento.setSitMovimiento("CA");
        
        when(movimientoService.reversarMovimiento("001", "001", 100L, "ADMIN_USER", null))
                .thenReturn(movimiento);

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/reversar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(movimientoService).reversarMovimiento("001", "001", 100L, "ADMIN_USER", null);
    }

    @Test
    @DisplayName("Debe permitir motivo opcional en cancelación")
    void cancelarMovimientoReal_ConMotivoOpcional_DebePermitirNulo() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "ADMIN_USER");
        
        PfinMovimiento movimientoReversa = new PfinMovimiento();
        movimientoReversa.setIdMovimiento(200L);
        
        when(movimientoService.cancelarMovimientoReal("001", "001", 100L, "ADMIN_USER", null))
                .thenReturn(movimientoReversa);

        // Act & Assert
        mockMvc.perform(put("/api/movimientos/001/001/100/cancelar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientoReversa.idMovimiento").value(200));
    }
}