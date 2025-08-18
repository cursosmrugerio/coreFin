package com.financiero.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financiero.core.entity.PfinSaldo;
import com.financiero.core.entity.PfinSaldoHistorico;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.SaldoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas unitarias para SaldoController
 * Valida el comportamiento de los endpoints de gestión de saldos
 */
@WebMvcTest(SaldoController.class)
@DisplayName("SaldoController - Pruebas unitarias")
class SaldoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SaldoService saldoService;

    @Autowired
    private ObjectMapper objectMapper;

    private PfinSaldo saldo;
    private PfinSaldoHistorico saldoHistorico;

    @BeforeEach
    void setUp() {
        // Saldo de prueba
        saldo = new PfinSaldo();
        saldo.setCveGpoEmpresa("001");
        saldo.setCveEmpresa("001");
        saldo.setIdCuenta(1001L);
        saldo.setCveDivisa("MXN");
        saldo.setCveConcepto("CAPITAL");
        saldo.setSaldoActual(new BigDecimal("10000.00"));
        saldo.setSaldoBloqueado(new BigDecimal("1000.00"));
        saldo.setSaldoDisponible(new BigDecimal("9000.00"));
        // saldo.setFCorte(LocalDate.now()); // Método no existe en la entidad
        // saldo.setNumMovimientos(5); // Método no existe en la entidad
        saldo.setFhActualizacion(LocalDateTime.now());

        // Saldo histórico de prueba
        saldoHistorico = new PfinSaldoHistorico();
        saldoHistorico.setCveGpoEmpresa("001");
        saldoHistorico.setCveEmpresa("001");
        saldoHistorico.setIdCuenta(1001L);
        saldoHistorico.setCveDivisa("MXN");
        saldoHistorico.setCveConcepto("CAPITAL");
        saldoHistorico.setSaldoPosterior(new BigDecimal("9500.00"));
        saldoHistorico.setSaldoAnterior(new BigDecimal("10000.00"));
        saldoHistorico.setImporteMovimiento(new BigDecimal("-500.00"));
        saldoHistorico.setTipoOperacion("C");
        saldoHistorico.setCveUsuario("SYSTEM");
        saldoHistorico.setNumSecuencia(1);
        saldoHistorico.setIdMovimiento(1L);
        saldoHistorico.setFAplicacion(LocalDate.now().minusDays(1));
        saldoHistorico.setFhAplicacion(LocalDateTime.now());
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/{id}/{divisa}/{concepto}/actual - Debe obtener saldo actual")
    void obtenerSaldoActual_ConParametrosValidos_DebeRetornar200() throws Exception {
        // Arrange
        when(saldoService.obtenerSaldoActual("001", "001", 1001L, "MXN", "CAPITAL"))
                .thenReturn(new BigDecimal("10000.00"));

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001/MXN/CAPITAL/actual"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCuenta").value(1001))
                .andExpect(jsonPath("$.divisa").value("MXN"))
                .andExpect(jsonPath("$.concepto").value("CAPITAL"))
                .andExpect(jsonPath("$.saldoActual").value(10000.00))
                .andExpect(jsonPath("$.timestamp").isNumber());

        verify(saldoService).obtenerSaldoActual("001", "001", 1001L, "MXN", "CAPITAL");
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/{id}/{divisa}/{concepto}/disponible - Debe obtener saldo disponible")
    void obtenerSaldoDisponible_ConParametrosValidos_DebeRetornar200() throws Exception {
        // Arrange
        when(saldoService.obtenerSaldoDisponible("001", "001", 1001L, "MXN", "CAPITAL"))
                .thenReturn(new BigDecimal("9000.00"));

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001/MXN/CAPITAL/disponible"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoDisponible").value(9000.00));
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/{id} - Debe obtener todos los saldos de cuenta")
    void obtenerSaldosCuenta_ConIdCuentaValida_DebeRetornarSaldos() throws Exception {
        // Arrange
        List<PfinSaldo> saldos = Arrays.asList(saldo);
        when(saldoService.obtenerSaldosCuenta("001", "001", 1001L))
                .thenReturn(saldos);

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCuenta").value(1001))
                .andExpect(jsonPath("$.saldos").isArray())
                .andExpect(jsonPath("$.saldos[0].saldoActual").value(10000.00))
                .andExpect(jsonPath("$.totalConceptos").value(1));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/verificar-fondos - Debe verificar fondos suficientes")
    void verificarFondosSuficientes_ConFondosSuficientes_DebeRetornarTrue() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", 1001L,
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "5000.00"
        );

        when(saldoService.verificarFondosSuficientes("001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("5000.00")))
                .thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/verificar-fondos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneFondosSuficientes").value(true))
                .andExpect(jsonPath("$.mensaje").value("Fondos suficientes"))
                .andExpect(jsonPath("$.montoSolicitado").value(5000.00));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/verificar-fondos - Debe verificar fondos insuficientes")
    void verificarFondosSuficientes_ConFondosInsuficientes_DebeRetornarFalse() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", 1001L,
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "15000.00"
        );

        when(saldoService.verificarFondosSuficientes("001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("15000.00")))
                .thenReturn(false);

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/verificar-fondos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tieneFondosSuficientes").value(false))
                .andExpect(jsonPath("$.mensaje").value("Fondos insuficientes"));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/bloquear - Debe bloquear saldo exitosamente")
    void bloquearSaldo_ConFondosSuficientes_DebeRetornar200() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", 1001L,
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "2000.00",
                "usuario", "TEST_USER"
        );

        when(saldoService.bloquearSaldo("001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("2000.00"), "TEST_USER"))
                .thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/bloquear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Saldo bloqueado exitosamente"))
                .andExpect(jsonPath("$.montoBloqueado").value(2000.00));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/bloquear - Debe fallar con fondos insuficientes")
    void bloquearSaldo_ConFondosInsuficientes_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", 1001L,
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "15000.00",
                "usuario", "TEST_USER"
        );

        when(saldoService.bloquearSaldo("001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("15000.00"), "TEST_USER"))
                .thenReturn(false);

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/bloquear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("No se pudo bloquear el saldo - fondos insuficientes"));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/desbloquear - Debe desbloquear saldo exitosamente")
    void desbloquearSaldo_ConParametrosValidos_DebeRetornar200() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", 1001L,
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "500.00",
                "usuario", "TEST_USER"
        );

        doNothing().when(saldoService).desbloquearSaldo(
                "001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("500.00"), "TEST_USER");

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/desbloquear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Saldo desbloqueado exitosamente"))
                .andExpect(jsonPath("$.montoDesbloqueado").value(500.00));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/desbloquear - Debe manejar excepción de negocio")
    void desbloquearSaldo_ConExcepcionNegocio_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", 1001L,
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "2000.00",
                "usuario", "TEST_USER"
        );

        doThrow(new CoreFinancieroException("No se puede desbloquear más de lo bloqueado"))
                .when(saldoService).desbloquearSaldo(
                        "001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("2000.00"), "TEST_USER");

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/desbloquear")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parámetros inválidos o error interno"));
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/{id}/{divisa}/{concepto}/historico - Debe obtener histórico")
    void obtenerHistoricoSaldo_ConParametrosValidos_DebeRetornarHistorico() throws Exception {
        // Arrange
        List<PfinSaldoHistorico> historico = Arrays.asList(saldoHistorico);
        when(saldoService.obtenerHistoricoSaldo("001", "001", 1001L, "MXN", "CAPITAL"))
                .thenReturn(historico);

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001/MXN/CAPITAL/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.historico").isArray())
                .andExpect(jsonPath("$.historico[0].saldoPosterior").value(9500.00))
                .andExpect(jsonPath("$.totalRegistros").value(1));
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/{id}/{divisa}/{concepto}/fecha/{fecha} - Debe obtener saldo en fecha")
    void obtenerSaldoEnFecha_ConFechaValida_DebeRetornarSaldo() throws Exception {
        // Arrange
        LocalDate fecha = LocalDate.of(2025, 1, 9);
        when(saldoService.obtenerSaldoEnFecha("001", "001", 1001L, "MXN", "CAPITAL", fecha))
                .thenReturn(new BigDecimal("9500.00"));

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001/MXN/CAPITAL/fecha/2025-01-09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fecha").value("2025-01-09"))
                .andExpect(jsonPath("$.saldoEnFecha").value(9500.00));
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/{id}/consolidado - Debe calcular saldo consolidado")
    void calcularSaldoConsolidado_ConIdCuentaValida_DebeRetornarSaldoTotal() throws Exception {
        // Arrange
        when(saldoService.calcularSaldoConsolidado("001", "001", 1001L))
                .thenReturn(new BigDecimal("125000.50"));

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001/consolidado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCuenta").value(1001))
                .andExpect(jsonPath("$.saldoConsolidado").value(125000.50))
                .andExpect(jsonPath("$.descripcion").value("Suma de todos los conceptos de la cuenta"));
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/resumen - Debe obtener resumen de saldos")
    void obtenerResumenSaldos_DebeRetornarResumenPorCuenta() throws Exception {
        // Arrange
        List<Object[]> resumen = new ArrayList<>();
        resumen.add(new Object[]{1001L, "MXN", new BigDecimal("125000.50"), 3});
        when(saldoService.obtenerResumenSaldosPorCuenta("001", "001"))
                .thenReturn(resumen);

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumenSaldos").isArray())
                .andExpect(jsonPath("$.totalCuentas").value(1));
    }

    @Test
    @DisplayName("GET /api/saldos/{gpoEmpresa}/{empresa}/alertas - Debe obtener saldos con alerta")
    void obtenerSaldosConAlerta_DebeRetornarSaldosProblematicos() throws Exception {
        // Arrange
        PfinSaldo saldoNegativo = new PfinSaldo();
        saldoNegativo.setSaldoActual(new BigDecimal("-500.00"));
        List<PfinSaldo> saldosConAlerta = Arrays.asList(saldoNegativo);
        
        when(saldoService.obtenerSaldosConAlerta("001", "001"))
                .thenReturn(saldosConAlerta);

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldosConAlerta").isArray())
                .andExpect(jsonPath("$.totalAlertas").value(1))
                .andExpect(jsonPath("$.descripcion").value("Saldos negativos, límites excedidos o inconsistencias"));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/{id}/recalcular - Debe recalcular saldos")
    void recalcularSaldosCuenta_ConUsuarioValido_DebeRetornar200() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "ADMIN_USER");
        
        doNothing().when(saldoService).recalcularSaldosCuenta("001", "001", 1001L, "ADMIN_USER");

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/1001/recalcular")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Saldos recalculados exitosamente"))
                .andExpect(jsonPath("$.idCuenta").value(1001));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/{id}/recalcular - Debe validar usuario requerido")
    void recalcularSaldosCuenta_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of(); // Sin usuario

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/1001/recalcular")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("POST /api/saldos/{gpoEmpresa}/{empresa}/{id}/recalcular - Debe manejar excepción de negocio")
    void recalcularSaldosCuenta_ConExcepcionNegocio_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", "ADMIN_USER");
        
        doThrow(new CoreFinancieroException("Error en recálculo"))
                .when(saldoService).recalcularSaldosCuenta("001", "001", 1001L, "ADMIN_USER");

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/1001/recalcular")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Error en recálculo"));
    }

    @Test
    @DisplayName("GET /api/saldos/health - Debe retornar estado de salud")
    void healthCheck_DebeRetornarEstadoOK() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/saldos/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("SaldoController"))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    @Test
    @DisplayName("Debe manejar parámetros inválidos en verificación de fondos")
    void verificarFondosSuficientes_ConParametrosInvalidos_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of(
                "idCuenta", "INVALID",  // ID no numérico
                "divisa", "MXN",
                "concepto", "CAPITAL",
                "monto", "5000.00"
        );

        // Act & Assert
        mockMvc.perform(post("/api/saldos/001/001/verificar-fondos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parámetros inválidos o error interno"));
    }

    @Test
    @DisplayName("Debe manejar excepciones internas con error 500")
    void cuandoExcepcionInterna_DebeRetornar500() throws Exception {
        // Arrange
        when(saldoService.obtenerSaldoActual("001", "001", 1001L, "MXN", "CAPITAL"))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(get("/api/saldos/001/001/1001/MXN/CAPITAL/actual"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }
}