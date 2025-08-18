package com.financiero.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financiero.core.entity.PfinPreMovimiento;
import com.financiero.core.entity.PfinPreMovimientoDet;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.PreMovimientoService;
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
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para PreMovimientoController
 * Valida el comportamiento de la capa de control HTTP
 */
@WebMvcTest(PreMovimientoController.class)
@DisplayName("PreMovimientoController - Pruebas unitarias")
class PreMovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PreMovimientoService preMovimientoService;

    @Autowired
    private ObjectMapper objectMapper;

    private PfinPreMovimiento preMovimiento;
    private PfinPreMovimientoDet concepto;

    @BeforeEach
    void setUp() {
        // Pre-movimiento de prueba
        preMovimiento = new PfinPreMovimiento();
        preMovimiento.setCveGpoEmpresa("001");
        preMovimiento.setCveEmpresa("001");
        preMovimiento.setIdPreMovimiento(1L);
        preMovimiento.setIdCuenta(1001L);
        preMovimiento.setCveOperacion("DEPOSITO");
        preMovimiento.setCveDivisa("MXN");
        preMovimiento.setImpNeto(new BigDecimal("5000.00"));
        preMovimiento.setFOperacion(LocalDate.now().minusDays(1));
        preMovimiento.setFLiquidacion(LocalDate.now());
        preMovimiento.setSitPreMovimiento("NP");
        preMovimiento.setCveUsuario("TEST_USER");
        preMovimiento.setTxReferencia("REF-001");
        preMovimiento.setFhRegistro(LocalDateTime.now());

        // Concepto de prueba
        concepto = new PfinPreMovimientoDet();
        concepto.setCveGpoEmpresa("001");
        concepto.setCveEmpresa("001");
        concepto.setIdPreMovimiento(1L);
        concepto.setCveConcepto("CAPITAL");
        concepto.setImpConcepto(new BigDecimal("5000.00"));
        concepto.setCveUsuarioCreacion("TEST_USER");
    }

    @Test
    @DisplayName("POST /api/pre-movimientos/{gpoEmpresa}/{empresa} - Debe crear pre-movimiento exitosamente")
    void crearPreMovimiento_ConDatosValidos_DebeRetornar201() throws Exception {
        // Arrange
        when(preMovimientoService.crearPreMovimiento(eq("001"), eq("001"), any(PfinPreMovimiento.class)))
                .thenReturn(preMovimiento);

        // Act & Assert
        mockMvc.perform(post("/api/pre-movimientos/001/001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(preMovimiento)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPreMovimiento").value(1))
                .andExpect(jsonPath("$.sitPreMovimiento").value("NP"))
                .andExpect(jsonPath("$.impNeto").value(5000.00));

        verify(preMovimientoService).crearPreMovimiento(eq("001"), eq("001"), any(PfinPreMovimiento.class));
    }

    @Test
    @DisplayName("POST /api/pre-movimientos/{gpoEmpresa}/{empresa} - Debe retornar 400 con error de negocio")
    void crearPreMovimiento_ConErrorNegocio_DebeRetornar400() throws Exception {
        // Arrange
        when(preMovimientoService.crearPreMovimiento(eq("001"), eq("001"), any(PfinPreMovimiento.class)))
                .thenThrow(new CoreFinancieroException("Operación no válida"));

        // Act & Assert
        mockMvc.perform(post("/api/pre-movimientos/001/001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(preMovimiento)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Operación no válida"));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id} - Debe obtener pre-movimiento")
    void obtenerPreMovimiento_CuandoExiste_DebeRetornar200() throws Exception {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoPorId("001", "001", 1L))
                .thenReturn(Optional.of(preMovimiento));

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPreMovimiento").value(1))
                .andExpect(jsonPath("$.impNeto").value(5000.00));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id} - Debe retornar 404 si no existe")
    void obtenerPreMovimiento_CuandoNoExiste_DebeRetornar404() throws Exception {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoPorId("001", "001", 999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa} - Debe listar pre-movimientos con filtros")
    void listarPreMovimientos_ConFiltros_DebeRetornarPaginado() throws Exception {
        // Arrange
        List<PfinPreMovimiento> preMovimientos = Arrays.asList(preMovimiento);
        Page<PfinPreMovimiento> page = new PageImpl<>(preMovimientos, PageRequest.of(0, 10), 1);
        
        when(preMovimientoService.listarPreMovimientos(
                eq("001"), eq("001"), eq("NP"), eq(1001L), 
                any(LocalDate.class), any(LocalDate.class), any(Pageable.class)))
                .thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001")
                .param("estado", "NP")
                .param("idCuenta", "1001")
                .param("fechaInicio", "2025-01-10")
                .param("fechaFin", "2025-01-10")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].idPreMovimiento").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("PUT /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id} - Debe actualizar pre-movimiento")
    void actualizarPreMovimiento_ConDatosValidos_DebeRetornar200() throws Exception {
        // Arrange
        PfinPreMovimiento actualizado = new PfinPreMovimiento();
        actualizado.setTxNota("Nota actualizada");
        
        when(preMovimientoService.actualizarPreMovimiento(eq("001"), eq("001"), eq(1L), any(PfinPreMovimiento.class)))
                .thenReturn(preMovimiento);

        // Act & Assert
        mockMvc.perform(put("/api/pre-movimientos/001/001/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPreMovimiento").value(1));

        verify(preMovimientoService).actualizarPreMovimiento(eq("001"), eq("001"), eq(1L), any(PfinPreMovimiento.class));
    }

    @Test
    @DisplayName("POST /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/conceptos - Debe agregar concepto")
    void agregarConcepto_ConDatosValidos_DebeRetornar201() throws Exception {
        // Arrange
        when(preMovimientoService.agregarConcepto(eq("001"), eq("001"), eq(1L), any(PfinPreMovimientoDet.class)))
                .thenReturn(concepto);

        // Act & Assert
        mockMvc.perform(post("/api/pre-movimientos/001/001/1/conceptos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(concepto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cveConcepto").value("CAPITAL"))
                .andExpect(jsonPath("$.impConcepto").value(5000.00));
    }

    @Test
    @DisplayName("PUT /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/estado - Debe cambiar estado")
    void cambiarEstado_ConDatosValidos_DebeRetornar200() throws Exception {
        // Arrange
        preMovimiento.setSitPreMovimiento("PV");
        when(preMovimientoService.cambiarEstado("001", "001", 1L, "PV", "ADMIN_USER"))
                .thenReturn(preMovimiento);

        Map<String, String> request = Map.of(
                "estado", "PV",
                "usuario", "ADMIN_USER"
        );

        // Act & Assert
        mockMvc.perform(put("/api/pre-movimientos/001/001/1/estado")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sitPreMovimiento").value("PV"));
    }

    @Test
    @DisplayName("PUT /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/estado - Debe validar parámetros requeridos")
    void cambiarEstado_SinParametrosRequeridos_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("estado", "PV"); // Falta usuario

        // Act & Assert
        mockMvc.perform(put("/api/pre-movimientos/001/001/1/estado")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Estado y usuario son requeridos"));
    }

    @Test
    @DisplayName("PUT /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/cancelar - Debe cancelar pre-movimiento")
    void cancelarPreMovimiento_ConDatosValidos_DebeRetornar200() throws Exception {
        // Arrange
        preMovimiento.setSitPreMovimiento("CA");
        when(preMovimientoService.cancelarPreMovimiento("001", "001", 1L, "ADMIN_USER", "Cancelación por solicitud"))
                .thenReturn(preMovimiento);

        Map<String, String> request = Map.of(
                "usuario", "ADMIN_USER",
                "motivo", "Cancelación por solicitud"
        );

        // Act & Assert
        mockMvc.perform(put("/api/pre-movimientos/001/001/1/cancelar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sitPreMovimiento").value("CA"));
    }

    @Test
    @DisplayName("PUT /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/cancelar - Debe validar usuario requerido")
    void cancelarPreMovimiento_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("motivo", "Cancelación"); // Falta usuario

        // Act & Assert
        mockMvc.perform(put("/api/pre-movimientos/001/001/1/cancelar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/pendientes - Debe obtener pendientes")
    void obtenerPendientes_DebeRetornarListaConContador() throws Exception {
        // Arrange
        List<PfinPreMovimiento> pendientes = Arrays.asList(preMovimiento);
        when(preMovimientoService.obtenerPendientesDeProcesamientos("001", "001"))
                .thenReturn(pendientes);

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/pendientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendientes").isArray())
                .andExpect(jsonPath("$.pendientes[0].idPreMovimiento").value(1))
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/validar-conceptos - Debe validar consistencia")
    void validarConsistenciaConceptos_CuandoEsConsistente_DebeRetornarTrue() throws Exception {
        // Arrange
        when(preMovimientoService.validarConsistenciaConceptos("001", "001", 1L))
                .thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/1/validar-conceptos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.esConsistente").value(true))
                .andExpect(jsonPath("$.mensaje").value("Conceptos cuadran correctamente"));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/validar-conceptos - Debe validar inconsistencia")
    void validarConsistenciaConceptos_CuandoEsInconsistente_DebeRetornarFalse() throws Exception {
        // Arrange
        when(preMovimientoService.validarConsistenciaConceptos("001", "001", 1L))
                .thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/1/validar-conceptos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.esConsistente").value(false))
                .andExpect(jsonPath("$.mensaje").value("Conceptos no cuadran"));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/estadisticas - Debe obtener estadísticas")
    void obtenerEstadisticas_ConParametrosValidos_DebeRetornarEstadisticas() throws Exception {
        // Arrange
        Object[] estadisticas = {
                Map.of("fecha", "2025-01-10", "cantidad", 5),
                10L,  // totalNoProcesados
                3L,   // totalProcesadosVirtuales
                new BigDecimal("25000.00") // importeNoProcesados
        };
        
        when(preMovimientoService.obtenerEstadisticasPorFecha(
                eq("001"), eq("001"), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(estadisticas);

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/estadisticas")
                .param("fechaInicio", "2025-01-10")
                .param("fechaFin", "2025-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalNoProcesados").value(10))
                .andExpect(jsonPath("$.totalProcesadosVirtuales").value(3));
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/health - Debe retornar estado de salud")
    void healthCheck_DebeRetornarEstadoOK() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("PreMovimientoController"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    @Test
    @DisplayName("GET /api/pre-movimientos/{gpoEmpresa}/{empresa}/{id}/conceptos - Debe obtener con conceptos")
    void obtenerPreMovimientoConConceptos_CuandoExiste_DebeRetornar200() throws Exception {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoConConceptos("001", "001", 1L))
                .thenReturn(Optional.of(preMovimiento));

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/1/conceptos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPreMovimiento").value(1));
    }

    @Test
    @DisplayName("Debe manejar excepciones internas con error 500")
    void cuandoExcepcionInterna_DebeRetornar500() throws Exception {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoPorId("001", "001", 1L))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(get("/api/pre-movimientos/001/001/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Debe validar formato JSON inválido")
    void cuandoJSONInvalido_DebeRetornar400() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/pre-movimientos/001/001")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }
}