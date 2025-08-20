package com.financiero.core.controller;

import com.financiero.core.service.ParametroService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DashboardController.class)
@DisplayName("Dashboard Controller Tests")
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParametroService parametroService;

    @Autowired
    private ObjectMapper objectMapper;

    private LocalDate fechaSistemaTest;

    @BeforeEach
    void setUp() {
        fechaSistemaTest = LocalDate.of(2024, 8, 15);
        when(parametroService.dameFechaSistema(anyString(), anyString()))
                .thenReturn(fechaSistemaTest);
    }

    @Test
    @DisplayName("GET /api/dashboard - Debe retornar datos completos del dashboard")
    void getDashboardData_DebeRetornarDatosCompletos() throws Exception {
        mockMvc.perform(get("/api/dashboard")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.fechaSistema").exists())
                .andExpect(jsonPath("$.fechaSistema.fechaSistema").value("2024-08-15"))
                .andExpect(jsonPath("$.fechaSistema.fechaReal").exists())
                .andExpect(jsonPath("$.fechaSistema.diaHabil").exists())
                .andExpect(jsonPath("$.saldos").exists())
                .andExpect(jsonPath("$.saldos.efectivo").exists())
                .andExpect(jsonPath("$.saldos.bloqueado").exists())
                .andExpect(jsonPath("$.saldos.disponible").exists())
                .andExpect(jsonPath("$.saldos.limiteCredito").value(200000))
                .andExpect(jsonPath("$.kpis").exists())
                .andExpect(jsonPath("$.kpis.pendientes").exists())
                .andExpect(jsonPath("$.kpis.procesados").exists())
                .andExpect(jsonPath("$.kpis.t0").exists())
                .andExpect(jsonPath("$.kpis.t1").exists())
                .andExpect(jsonPath("$.kpis.t2").exists())
                .andExpect(jsonPath("$.alertas").exists())
                .andExpect(jsonPath("$.alertas").isArray())
                .andExpect(jsonPath("$.alertas.length()").value(3));
    }

    @Test
    @DisplayName("GET /api/dashboard/fecha-sistema - Debe retornar información de fecha")
    void getFechaSistema_DebeRetornarInformacionFecha() throws Exception {
        mockMvc.perform(get("/api/dashboard/fecha-sistema")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.fechaSistema").value("2024-08-15"))
                .andExpect(jsonPath("$.fechaReal").exists())
                .andExpect(jsonPath("$.diaHabil").exists())
                .andExpect(jsonPath("$.proximoCierre").value("2024-08-31"))
                .andExpect(jsonPath("$.finMesAnterior").value("2024-07-31"))
                .andExpect(jsonPath("$.finMesSiguiente").value("2024-09-30"))
                .andExpect(jsonPath("$.diferenciaDias").exists());
    }

    @Test
    @DisplayName("GET /api/dashboard/saldos - Debe retornar saldos consolidados")
    void getSaldos_DebeRetornarSaldosConsolidados() throws Exception {
        mockMvc.perform(get("/api/dashboard/saldos")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.saldos").exists())
                .andExpect(jsonPath("$.saldos.efectivo").exists())
                .andExpect(jsonPath("$.saldos.bloqueado").exists())
                .andExpect(jsonPath("$.saldos.disponible").exists())
                .andExpect(jsonPath("$.saldos.limiteCredito").value(200000))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/dashboard/kpis - Debe retornar KPIs del sistema")
    void getKPIs_DebeRetornarKPIs() throws Exception {
        mockMvc.perform(get("/api/dashboard/kpis")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.kpis").exists())
                .andExpect(jsonPath("$.kpis.pendientes").exists())
                .andExpect(jsonPath("$.kpis.procesados").exists())
                .andExpect(jsonPath("$.kpis.t0").exists())
                .andExpect(jsonPath("$.kpis.t1").exists())
                .andExpect(jsonPath("$.kpis.t2").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/dashboard/alertas - Debe retornar alertas del sistema")
    void getAlertas_DebeRetornarAlertas() throws Exception {
        mockMvc.perform(get("/api/dashboard/alertas")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.alertas").exists())
                .andExpect(jsonPath("$.alertas").isArray())
                .andExpect(jsonPath("$.alertas.length()").value(3))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.alertas[0].tipo").exists())
                .andExpect(jsonPath("$.alertas[0].mensaje").exists())
                .andExpect(jsonPath("$.alertas[0].tiempo").exists());
    }

    @Test
    @DisplayName("GET /api/dashboard/health - Debe retornar estado de salud UP")
    void healthCheck_DebeRetornarStatusUP() throws Exception {
        mockMvc.perform(get("/api/dashboard/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("DashboardController"))
                .andExpect(jsonPath("$.fechaSistema").value("2024-08-15"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/dashboard/health - Debe manejar error y retornar DOWN")
    void healthCheck_ConError_DebeRetornarStatusDOWN() throws Exception {
        // Arrange - Simular error en parametroService
        when(parametroService.dameFechaSistema(anyString(), anyString()))
                .thenThrow(new RuntimeException("Error simulado"));

        // Act & Assert
        mockMvc.perform(get("/api/dashboard/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.service").value("DashboardController"))
                .andExpect(jsonPath("$.error").value("Error simulado"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/dashboard - Debe manejar error interno y retornar 500")
    void getDashboardData_ConError_DebeRetornarError500() throws Exception {
        // Arrange - Simular error en parametroService
        when(parametroService.dameFechaSistema(anyString(), anyString()))
                .thenThrow(new RuntimeException("Error simulado"));

        // Act & Assert
        mockMvc.perform(get("/api/dashboard")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("GET /api/dashboard/fecha-sistema - Debe manejar error interno y retornar 500")
    void getFechaSistema_ConError_DebeRetornarError500() throws Exception {
        // Arrange - Simular error en parametroService
        when(parametroService.dameFechaSistema(anyString(), anyString()))
                .thenThrow(new RuntimeException("Error simulado"));

        // Act & Assert
        mockMvc.perform(get("/api/dashboard/fecha-sistema")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Verificar estructura de respuesta - Saldos debe incluir campos requeridos")
    void verificarEstructuraSaldos() throws Exception {
        mockMvc.perform(get("/api/dashboard/saldos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldos.efectivo").isNumber())
                .andExpect(jsonPath("$.saldos.bloqueado").isNumber())
                .andExpect(jsonPath("$.saldos.disponible").isNumber())
                .andExpect(jsonPath("$.saldos.limiteCredito").isNumber());
    }

    @Test
    @DisplayName("Verificar estructura de respuesta - KPIs debe incluir todos los campos")
    void verificarEstructuraKPIs() throws Exception {
        mockMvc.perform(get("/api/dashboard/kpis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.pendientes").isNumber())
                .andExpect(jsonPath("$.kpis.procesados").isNumber())
                .andExpect(jsonPath("$.kpis.t0").isNumber())
                .andExpect(jsonPath("$.kpis.t1").isNumber())
                .andExpect(jsonPath("$.kpis.t2").isNumber());
    }

    @Test
    @DisplayName("Verificar estructura de respuesta - Alertas debe tener formato correcto")
    void verificarEstructuraAlertas() throws Exception {
        mockMvc.perform(get("/api/dashboard/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertas[0].tipo").isString())
                .andExpect(jsonPath("$.alertas[0].mensaje").isString())
                .andExpect(jsonPath("$.alertas[0].tiempo").isString())
                .andExpect(jsonPath("$.alertas[1].tipo").isString())
                .andExpect(jsonPath("$.alertas[2].tipo").isString());
    }
}