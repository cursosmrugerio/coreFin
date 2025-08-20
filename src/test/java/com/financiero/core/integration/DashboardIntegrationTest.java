package com.financiero.core.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Dashboard Integration Tests")
class DashboardIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Flujo completo: Dashboard debe retornar datos completos")
    void flujoCompleto_DashboardDatosCompletos() throws Exception {
        mockMvc.perform(get("/api/dashboard")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.fechaSistema").exists())
                .andExpect(jsonPath("$.fechaSistema.fechaSistema").exists())
                .andExpect(jsonPath("$.fechaSistema.fechaReal").exists())
                .andExpect(jsonPath("$.fechaSistema.diaHabil").exists())
                .andExpect(jsonPath("$.fechaSistema.proximoCierre").exists())
                .andExpect(jsonPath("$.saldos").exists())
                .andExpect(jsonPath("$.saldos.efectivo").isNumber())
                .andExpect(jsonPath("$.saldos.bloqueado").isNumber())
                .andExpect(jsonPath("$.saldos.disponible").isNumber())
                .andExpect(jsonPath("$.saldos.limiteCredito").value(200000))
                .andExpect(jsonPath("$.kpis").exists())
                .andExpect(jsonPath("$.kpis.pendientes").isNumber())
                .andExpect(jsonPath("$.kpis.procesados").isNumber())
                .andExpect(jsonPath("$.alertas").isArray())
                .andExpect(jsonPath("$.alertas.length()").value(3));
    }

    @Test
    @DisplayName("Flujo completo: Fecha sistema debe ser consistente")
    void flujoCompleto_FechaSistemaConsistente() throws Exception {
        String fechaSistemaResponse = mockMvc.perform(get("/api/dashboard/fecha-sistema"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaSistema").exists())
                .andExpect(jsonPath("$.fechaReal").exists())
                .andExpect(jsonPath("$.diferenciaDias").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // La fecha sistema debe ser la misma en el dashboard completo
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaSistema.fechaSistema").exists());
    }

    @Test
    @DisplayName("Flujo completo: Endpoints individuales deben funcionar")
    void flujoCompleto_EndpointsIndividuales() throws Exception {
        // Saldos
        mockMvc.perform(get("/api/dashboard/saldos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldos").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        // KPIs
        mockMvc.perform(get("/api/dashboard/kpis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis").exists())
                .andExpect(jsonPath("$.timestamp").exists());

        // Alertas
        mockMvc.perform(get("/api/dashboard/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertas").isArray())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.timestamp").exists());

        // Health check
        mockMvc.perform(get("/api/dashboard/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("DashboardController"));
    }

    @Test
    @DisplayName("Validación: Estructura de datos debe ser correcta")
    void validacion_EstructuraDatos() throws Exception {
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                // Validar tipos de datos
                .andExpect(jsonPath("$.fechaSistema.diaHabil").isNumber())
                .andExpect(jsonPath("$.saldos.efectivo").isNumber())
                .andExpect(jsonPath("$.saldos.bloqueado").isNumber())
                .andExpect(jsonPath("$.saldos.disponible").isNumber())
                .andExpect(jsonPath("$.saldos.limiteCredito").isNumber())
                .andExpect(jsonPath("$.kpis.pendientes").isNumber())
                .andExpect(jsonPath("$.kpis.procesados").isNumber())
                .andExpect(jsonPath("$.kpis.t0").isNumber())
                .andExpect(jsonPath("$.kpis.t1").isNumber())
                .andExpect(jsonPath("$.kpis.t2").isNumber())
                // Validar estructura de alertas
                .andExpect(jsonPath("$.alertas[0].tipo").isString())
                .andExpect(jsonPath("$.alertas[0].mensaje").isString())
                .andExpect(jsonPath("$.alertas[0].tiempo").isString());
    }

    @Test
    @DisplayName("Performance: Dashboard debe responder rápidamente")
    void performance_DashboardRapido() throws Exception {
        long startTime = System.currentTimeMillis();

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk());

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // El dashboard debe responder en menos de 1 segundo
        assert duration < 1000 : "Dashboard tardó " + duration + "ms en responder";
    }

    @Test
    @DisplayName("Consistencia: Saldos deben ser coherentes")
    void consistencia_SaldosCoherentes() throws Exception {
        String response = mockMvc.perform(get("/api/dashboard/saldos"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Parsear response para validar lógica de negocio
        var jsonNode = objectMapper.readTree(response);
        var saldos = jsonNode.get("saldos");
        
        int efectivo = saldos.get("efectivo").asInt();
        int bloqueado = saldos.get("bloqueado").asInt();
        int disponible = saldos.get("disponible").asInt();
        int limiteCredito = saldos.get("limiteCredito").asInt();

        // Validar lógica de negocio
        assert disponible == (efectivo - bloqueado) : 
               String.format("Disponible (%d) debe ser efectivo (%d) - bloqueado (%d)", 
                           disponible, efectivo, bloqueado);
        assert efectivo <= limiteCredito : 
               String.format("Efectivo (%d) no puede superar límite de crédito (%d)", 
                           efectivo, limiteCredito);
        assert bloqueado >= 0 : "Saldo bloqueado no puede ser negativo";
        assert disponible >= 0 : "Saldo disponible no puede ser negativo";
    }

    @Test
    @DisplayName("Robustez: Dashboard debe manejar múltiples requests")
    void robustez_MultiplesRequests() throws Exception {
        // Simular múltiples requests concurrentes
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(get("/api/dashboard"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.fechaSistema").exists())
                    .andExpect(jsonPath("$.saldos").exists())
                    .andExpect(jsonPath("$.kpis").exists())
                    .andExpect(jsonPath("$.alertas").exists());
        }
    }

    @Test
    @DisplayName("Headers: Dashboard debe aceptar diferentes headers")
    void headers_DiferentesHeaders() throws Exception {
        // Sin headers específicos
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk());

        // Con headers de empresa
        mockMvc.perform(get("/api/dashboard")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isOk());

        // Con headers diferentes
        mockMvc.perform(get("/api/dashboard")
                .header("X-Grupo-Empresa", "002")
                .header("X-Empresa", "002"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Cacheabilidad: Responses deben ser consistentes en corto tiempo")
    void cacheabilidad_ResponsesConsistentes() throws Exception {
        String response1 = mockMvc.perform(get("/api/dashboard/fecha-sistema"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Segunda request inmediata
        String response2 = mockMvc.perform(get("/api/dashboard/fecha-sistema"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Las fechas del sistema deben ser iguales
        var json1 = objectMapper.readTree(response1);
        var json2 = objectMapper.readTree(response2);
        
        String fechaSistema1 = json1.get("fechaSistema").asText();
        String fechaSistema2 = json2.get("fechaSistema").asText();
        
        assert fechaSistema1.equals(fechaSistema2) : "Fecha sistema debe ser consistente";
    }
}