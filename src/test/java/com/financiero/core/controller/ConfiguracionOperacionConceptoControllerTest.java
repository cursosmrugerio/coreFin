package com.financiero.core.controller;

import com.financiero.core.entity.PfinPreMovimiento;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.PreMovimientoAutomaticoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConfiguracionOperacionConceptoController.class)
@DisplayName("ConfiguracionOperacionConcepto Controller Tests")
class ConfiguracionOperacionConceptoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PreMovimientoAutomaticoService preMovimientoAutomaticoService;

    private ObjectMapper objectMapper;
    private PfinPreMovimiento preMovimientoMock;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Setup mock pre-movimiento
        preMovimientoMock = new PfinPreMovimiento();
        preMovimientoMock.setIdPreMovimiento(12345L);
        preMovimientoMock.setCveOperacion("FACTURA_VENTA");
        preMovimientoMock.setIdCuenta(100001L);
        preMovimientoMock.setImpNeto(new BigDecimal("11600.00"));
        preMovimientoMock.setFOperacion(LocalDate.of(2025, 8, 12));
        preMovimientoMock.setFLiquidacion(LocalDate.of(2025, 8, 15));
        preMovimientoMock.setSitPreMovimiento("NP");
    }

    @Test
    @DisplayName("POST /api/v1/configuracion-automatica/pre-movimiento - Debe crear pre-movimiento exitosamente")
    void crearPreMovimientoAutomatico_Exitoso() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                anyString(), anyString(), anyString(), anyLong(), 
                any(BigDecimal.class), any(LocalDate.class), anyString()))
                .thenReturn(preMovimientoMock);

        ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest request = 
                new ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest();
        request.setCveOperacion("FACTURA_VENTA");
        request.setIdCuenta(100001L);
        request.setImpTotal(new BigDecimal("11600.00"));
        request.setFLiquidacion(LocalDate.of(2025, 8, 15));
        request.setCveUsuario("TEST_USER");

        // Act & Assert
        mockMvc.perform(post("/api/v1/configuracion-automatica/pre-movimiento")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idPreMovimiento").value(12345L))
                .andExpect(jsonPath("$.cveOperacion").value("FACTURA_VENTA"))
                .andExpect(jsonPath("$.idCuenta").value(100001L))
                .andExpect(jsonPath("$.impTotal").value(11600.00))
                .andExpect(jsonPath("$.estado").value("NP"))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    @DisplayName("POST /api/v1/configuracion-automatica/pre-movimiento - Debe manejar error de negocio")
    void crearPreMovimientoAutomatico_ErrorNegocio() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                anyString(), anyString(), anyString(), anyLong(), 
                any(BigDecimal.class), any(LocalDate.class), anyString()))
                .thenThrow(new CoreFinancieroException("No existe configuración automática para operación"));

        ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest request = 
                new ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest();
        request.setCveOperacion("OPERACION_INEXISTENTE");
        request.setIdCuenta(100001L);
        request.setImpTotal(new BigDecimal("1000.00"));
        request.setFLiquidacion(LocalDate.of(2025, 8, 15));
        request.setCveUsuario("TEST_USER");

        // Act & Assert
        mockMvc.perform(post("/api/v1/configuracion-automatica/pre-movimiento")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").value("NEGOCIO_ERROR"))
                .andExpect(jsonPath("$.error").value("No existe configuración automática para operación"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("POST /api/v1/configuracion-automatica/pre-movimiento - Debe validar campos requeridos")
    void crearPreMovimientoAutomatico_ValidarCampos() throws Exception {
        // Arrange - Request con campos faltantes
        ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest request = 
                new ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest();
        // No se setean campos requeridos

        // Act & Assert
        mockMvc.perform(post("/api/v1/configuracion-automatica/pre-movimiento")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/configuracion-automatica/operacion/{op}/conceptos - Debe retornar configuración")
    void obtenerConfiguracionOperacion_Exitoso() throws Exception {
        // Arrange
        List<PreMovimientoAutomaticoService.ConfiguracionConcepto> configuracion = Arrays.asList(
                PreMovimientoAutomaticoService.ConfiguracionConcepto.builder()
                        .cveConcepto("SUBTOTAL")
                        .esObligatorio(true)
                        .porcentaje(new BigDecimal("86.21"))
                        .orden(1)
                        .esAutomatico(true)
                        .build(),
                PreMovimientoAutomaticoService.ConfiguracionConcepto.builder()
                        .cveConcepto("IVA")
                        .esObligatorio(true)
                        .formulaCalculo("SUBTOTAL * 0.16")
                        .orden(2)
                        .esAutomatico(true)
                        .build()
        );

        when(preMovimientoAutomaticoService.obtenerConfiguracionOperacionDTO(
                anyString(), anyString(), eq("FACTURA_VENTA")))
                .thenReturn(configuracion);

        // Act & Assert
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/FACTURA_VENTA/conceptos")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].cveConcepto").value("SUBTOTAL"))
                .andExpect(jsonPath("$[0].esObligatorio").value(true))
                .andExpect(jsonPath("$[0].porcentaje").value(86.21))
                .andExpect(jsonPath("$[1].cveConcepto").value("IVA"))
                .andExpect(jsonPath("$[1].formulaCalculo").value("SUBTOTAL * 0.16"));
    }

    @Test
    @DisplayName("GET /api/v1/configuracion-automatica/operacion/{op}/conceptos - Debe manejar configuración no encontrada")
    void obtenerConfiguracionOperacion_NoEncontrada() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.obtenerConfiguracionOperacionDTO(
                anyString(), anyString(), eq("OPERACION_INEXISTENTE")))
                .thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/OPERACION_INEXISTENTE/conceptos")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").value("CONFIG_NOT_FOUND"))
                .andExpect(jsonPath("$.error").value("No existe configuración automática para la operación: OPERACION_INEXISTENTE"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/v1/configuracion-automatica/operacion/{op}/validar - Debe validar configuración válida")
    void validarConfiguracionOperacion_Valida() throws Exception {
        // Arrange
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                new PreMovimientoAutomaticoService.ResultadoValidacion(
                        true, Collections.emptyList(), Collections.emptyList());

        when(preMovimientoAutomaticoService.validarConfiguracionOperacion(
                anyString(), anyString(), eq("FACTURA_VENTA")))
                .thenReturn(resultado);

        // Act & Assert
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/FACTURA_VENTA/validar")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.esValido").value(true))
                .andExpect(jsonPath("$.errores").isEmpty())
                .andExpect(jsonPath("$.advertencias").isEmpty());
    }

    @Test
    @DisplayName("GET /api/v1/configuracion-automatica/operacion/{op}/validar - Debe manejar configuración inválida")
    void validarConfiguracionOperacion_Invalida() throws Exception {
        // Arrange
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                new PreMovimientoAutomaticoService.ResultadoValidacion(
                        false, 
                        Arrays.asList("Fórmula inválida en concepto IVA"),
                        Arrays.asList("Los porcentajes no suman 100%"));

        when(preMovimientoAutomaticoService.validarConfiguracionOperacion(
                anyString(), anyString(), eq("OPERACION_MAL")))
                .thenReturn(resultado);

        // Act & Assert
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/OPERACION_MAL/validar")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.esValido").value(false))
                .andExpect(jsonPath("$.errores").isArray())
                .andExpect(jsonPath("$.errores.length()").value(1))
                .andExpect(jsonPath("$.errores[0]").value("Fórmula inválida en concepto IVA"))
                .andExpect(jsonPath("$.advertencias").isArray())
                .andExpect(jsonPath("$.advertencias.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/v1/configuracion-automatica/operacion/{op}/tiene-configuracion - Debe retornar true")
    void tieneConfiguracionAutomatica_True() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.tieneConfiguracionAutomatica(
                anyString(), anyString(), eq("FACTURA_VENTA")))
                .thenReturn(true);

        // Act & Assert
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/FACTURA_VENTA/tiene-configuracion")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));
    }

    @Test
    @DisplayName("GET /api/v1/configuracion-automatica/operacion/{op}/tiene-configuracion - Debe retornar false")
    void tieneConfiguracionAutomatica_False() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.tieneConfiguracionAutomatica(
                anyString(), anyString(), eq("OPERACION_SIN_CONFIG")))
                .thenReturn(false);

        // Act & Assert
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/OPERACION_SIN_CONFIG/tiene-configuracion")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("false"));
    }

    @Test
    @DisplayName("POST /api/v1/configuracion-automatica/pre-movimiento - Debe manejar error interno")
    void crearPreMovimientoAutomatico_ErrorInterno() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                anyString(), anyString(), anyString(), anyLong(), 
                any(BigDecimal.class), any(LocalDate.class), anyString()))
                .thenThrow(new RuntimeException("Error inesperado"));

        ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest request = 
                new ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest();
        request.setCveOperacion("FACTURA_VENTA");
        request.setIdCuenta(100001L);
        request.setImpTotal(new BigDecimal("11600.00"));
        request.setFLiquidacion(LocalDate.of(2025, 8, 15));
        request.setCveUsuario("TEST_USER");

        // Act & Assert
        mockMvc.perform(post("/api/v1/configuracion-automatica/pre-movimiento")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.error").value("Error interno del servidor"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Verificar headers por defecto cuando no se proporcionan")
    void verificarHeadersPorDefecto() throws Exception {
        // Arrange
        when(preMovimientoAutomaticoService.tieneConfiguracionAutomatica(
                eq("001"), eq("001"), anyString()))
                .thenReturn(true);

        // Act & Assert - Sin headers explícitos, deben usar valores por defecto
        mockMvc.perform(get("/api/v1/configuracion-automatica/operacion/TEST/tiene-configuracion"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @DisplayName("Verificar validación de importe mínimo")
    void verificarValidacionImporteMinimo() throws Exception {
        // Arrange - Request con importe cero
        ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest request = 
                new ConfiguracionOperacionConceptoController.PreMovimientoAutomaticoRequest();
        request.setCveOperacion("FACTURA_VENTA");
        request.setIdCuenta(100001L);
        request.setImpTotal(new BigDecimal("0.00")); // Importe inválido
        request.setFLiquidacion(LocalDate.of(2025, 8, 15));
        request.setCveUsuario("TEST_USER");

        // Act & Assert
        mockMvc.perform(post("/api/v1/configuracion-automatica/pre-movimiento")
                .header("X-Grupo-Empresa", "001")
                .header("X-Empresa", "001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}