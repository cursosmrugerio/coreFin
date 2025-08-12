package com.financiero.core.controller;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.exception.CoreFinancieroException;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.mockito.Mockito;

@WebMvcTest(ParametroController.class)
@DisplayName("ParametroController Integration Tests")
class ParametroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ParametroService parametroService;

    @Autowired
    private ObjectMapper objectMapper;

    private String gpoEmpresa = "001";
    private String empresa = "001";
    private String usuario = "TEST_USER";
    private LocalDate fechaTest = LocalDate.of(2024, 1, 15);
    private PfinParametro parametroTest;

    @BeforeEach
    void setUp() {
        parametroTest = new PfinParametro();
        parametroTest.setCveGpoEmpresa(gpoEmpresa);
        parametroTest.setCveEmpresa(empresa);
        parametroTest.setCveMedio("FECHA_SIS");
        parametroTest.setFMedio(fechaTest);
        parametroTest.setBActivo("S");
        parametroTest.setCveUsuarioActualizacion(usuario);
    }

    @Test
    @DisplayName("GET /fecha-sistema - Debe obtener fecha del sistema exitosamente")
    void obtenerFechaSistema_DebeRetornarFechaExitosamente() throws Exception {
        // Arrange
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/fecha-sistema", gpoEmpresa, empresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaSistema").value(fechaTest.toString()))
                .andExpect(jsonPath("$.fechaReal").exists())
                .andExpect(jsonPath("$.diferenciaDias").exists())
                .andExpect(jsonPath("$.mensaje").value("Fecha del sistema obtenida exitosamente"));

        verify(parametroService).dameFechaSistema(gpoEmpresa, empresa);
    }

    @Test
    @DisplayName("GET /fecha-sistema - Debe manejar error interno")
    void obtenerFechaSistema_ConError_DebeRetornar500() throws Exception {
        // Arrange
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/fecha-sistema", gpoEmpresa, empresa))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error obteniendo fecha del sistema"));

        verify(parametroService).dameFechaSistema(gpoEmpresa, empresa);
    }

    @Test
    @DisplayName("PUT /recorrer-fecha - Debe avanzar fecha exitosamente")
    void recorreFecha_ConDatosValidos_DebeAvanzarFecha() throws Exception {
        // Arrange
        LocalDate fechaNueva = fechaTest.plusDays(1);
        Map<String, Object> request = Map.of("usuario", usuario, "dias", 1);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(parametroService.recorreFecha(gpoEmpresa, empresa, 1, usuario)).thenReturn(fechaNueva);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/recorrer-fecha", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaAnterior").value(fechaTest.toString()))
                .andExpect(jsonPath("$.fechaNueva").value(fechaNueva.toString()))
                .andExpect(jsonPath("$.diasAvanzados").value(1))
                .andExpect(jsonPath("$.usuario").value(usuario))
                .andExpect(jsonPath("$.mensaje").value("Fecha del sistema avanzada exitosamente"));

        verify(parametroService).dameFechaSistema(gpoEmpresa, empresa);
        verify(parametroService).recorreFecha(gpoEmpresa, empresa, 1, usuario);
    }

    @Test
    @DisplayName("PUT /recorrer-fecha - Debe usar días por defecto")
    void recorreFecha_SinDias_DebeUsarUno() throws Exception {
        // Arrange
        LocalDate fechaNueva = fechaTest.plusDays(1);
        Map<String, Object> request = Map.of("usuario", usuario);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(parametroService.recorreFecha(gpoEmpresa, empresa, 1, usuario)).thenReturn(fechaNueva);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/recorrer-fecha", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diasAvanzados").value(1));

        verify(parametroService).recorreFecha(gpoEmpresa, empresa, 1, usuario);
    }

    @Test
    @DisplayName("PUT /recorrer-fecha - Debe fallar sin usuario")
    void recorreFecha_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of("dias", 1);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/recorrer-fecha", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));

        verify(parametroService, never()).recorreFecha(anyString(), anyString(), anyInt(), anyString());
    }

    @Test
    @DisplayName("PUT /recorrer-fecha - Debe manejar excepción de negocio")
    void recorreFecha_ConExcepcionNegocio_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of("usuario", usuario, "dias", 1);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(parametroService.recorreFecha(gpoEmpresa, empresa, 1, usuario))
                .thenThrow(new CoreFinancieroException("No se puede avanzar fecha"));

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/recorrer-fecha", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("No se puede avanzar fecha"));
    }

    @Test
    @DisplayName("PUT /recorrer-fecha - Debe manejar error interno")
    void recorreFecha_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of("usuario", usuario, "dias", 1);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/recorrer-fecha", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("PUT /establecer-fecha-sistema - Debe establecer fecha exitosamente")
    void establecerFechaSistema_ConDatosValidos_DebeEstablecer() throws Exception {
        // Arrange
        LocalDate nuevaFecha = LocalDate.of(2024, 2, 1);
        Map<String, String> request = Map.of("fecha", nuevaFecha.toString(), "usuario", usuario);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/establecer-fecha-sistema", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaAnterior").value(fechaTest.toString()))
                .andExpect(jsonPath("$.fechaNueva").value(nuevaFecha.toString()))
                .andExpect(jsonPath("$.usuario").value(usuario))
                .andExpect(jsonPath("$.mensaje").value("Fecha del sistema establecida exitosamente"));

        verify(parametroService).establecerFechaSistema(gpoEmpresa, empresa, nuevaFecha, usuario);
    }

    @Test
    @DisplayName("PUT /establecer-fecha-sistema - Debe fallar sin fecha")
    void establecerFechaSistema_SinFecha_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", usuario);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/establecer-fecha-sistema", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Fecha y usuario son requeridos"));
    }

    @Test
    @DisplayName("PUT /establecer-fecha-sistema - Debe manejar excepción de negocio")
    void establecerFechaSistema_ConExcepcionNegocio_DebeRetornar400() throws Exception {
        // Arrange
        LocalDate nuevaFecha = LocalDate.of(2024, 2, 1);
        Map<String, String> request = Map.of("fecha", nuevaFecha.toString(), "usuario", usuario);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        doThrow(new CoreFinancieroException("Fecha inválida"))
                .when(parametroService).establecerFechaSistema(gpoEmpresa, empresa, nuevaFecha, usuario);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/establecer-fecha-sistema", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Fecha inválida"));
    }

    @Test
    @DisplayName("PUT /reiniciar-fecha-sistema - Debe reiniciar fecha exitosamente")
    void reiniciarFechaSistema_ConUsuario_DebeReiniciar() throws Exception {
        // Arrange
        LocalDate fechaActual = LocalDate.now();
        Map<String, String> request = Map.of("usuario", usuario);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(parametroService.reiniciarFechaSistema(gpoEmpresa, empresa, usuario)).thenReturn(fechaActual);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/reiniciar-fecha-sistema", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaAnterior").value(fechaTest.toString()))
                .andExpect(jsonPath("$.fechaActual").value(fechaActual.toString()))
                .andExpect(jsonPath("$.usuario").value(usuario))
                .andExpect(jsonPath("$.mensaje").value("Fecha del sistema reiniciada a fecha actual"));

        verify(parametroService).reiniciarFechaSistema(gpoEmpresa, empresa, usuario);
    }

    @Test
    @DisplayName("PUT /reiniciar-fecha-sistema - Debe fallar sin usuario")
    void reiniciarFechaSistema_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of();

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/reiniciar-fecha-sistema", gpoEmpresa, empresa)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("GET /estado-sistema - Debe obtener estado completo")
    void obtenerEstadoSistema_DebeRetornarEstadoCompleto() throws Exception {
        // Arrange
        ParametroService.EstadoSistema estado = ParametroService.EstadoSistema.builder()
                .fechaSistema(fechaTest)
                .fechaReal(LocalDate.now())
                .diferenciaDias(-5)
                .puedeOperar(true)
                .modoOperacion("NORMAL")
                .build();
        
        when(parametroService.obtenerEstadoSistema(gpoEmpresa, empresa)).thenReturn(estado);

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/estado-sistema", gpoEmpresa, empresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaSistema").value(fechaTest.toString()))
                .andExpect(jsonPath("$.fechaReal").exists())
                .andExpect(jsonPath("$.diferenciaDias").value(-5))
                .andExpect(jsonPath("$.puedeOperar").value(true))
                .andExpect(jsonPath("$.modoOperacion").value("NORMAL"))
                .andExpect(jsonPath("$.estado").value("OPERATIVO"));

        verify(parametroService).obtenerEstadoSistema(gpoEmpresa, empresa);
    }

    @Test
    @DisplayName("GET /estado-sistema - Debe mostrar mantenimiento cuando no puede operar")
    void obtenerEstadoSistema_SinOperacion_DebeRetornarMantenimiento() throws Exception {
        // Arrange
        ParametroService.EstadoSistema estado = ParametroService.EstadoSistema.builder()
                .fechaSistema(fechaTest)
                .fechaReal(LocalDate.now())
                .diferenciaDias(0)
                .puedeOperar(false)
                .modoOperacion("MANTENIMIENTO")
                .build();
        
        when(parametroService.obtenerEstadoSistema(gpoEmpresa, empresa)).thenReturn(estado);

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/estado-sistema", gpoEmpresa, empresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puedeOperar").value(false))
                .andExpect(jsonPath("$.estado").value("MANTENIMIENTO"));
    }

    @Test
    @DisplayName("GET / - Debe listar parámetros exitosamente")
    void listarParametros_DebeRetornarLista() throws Exception {
        // Arrange
        List<PfinParametro> parametros = Arrays.asList(parametroTest);
        when(parametroService.listarParametros(gpoEmpresa, empresa)).thenReturn(parametros);

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}", gpoEmpresa, empresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parametros").isArray())
                .andExpect(jsonPath("$.parametros", hasSize(1)))
                .andExpect(jsonPath("$.total").value(1));

        verify(parametroService).listarParametros(gpoEmpresa, empresa);
    }

    @Test
    @DisplayName("GET /{cveMedio} - Debe obtener parámetro específico")
    void obtenerParametro_Existente_DebeRetornarParametro() throws Exception {
        // Arrange
        when(parametroService.obtenerParametro(gpoEmpresa, empresa, "FECHA_SIS"))
                .thenReturn(Optional.of(parametroTest));

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "FECHA_SIS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cveMedio").value("FECHA_SIS"));

        verify(parametroService).obtenerParametro(gpoEmpresa, empresa, "FECHA_SIS");
    }

    @Test
    @DisplayName("GET /{cveMedio} - Debe retornar 404 si no existe")
    void obtenerParametro_NoExiste_DebeRetornar404() throws Exception {
        // Arrange
        when(parametroService.obtenerParametro(gpoEmpresa, empresa, "NO_EXISTE"))
                .thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "NO_EXISTE"))
                .andExpect(status().isNotFound());

        verify(parametroService).obtenerParametro(gpoEmpresa, empresa, "NO_EXISTE");
    }

    @Test
    @DisplayName("PUT /{cveMedio}/texto - Debe establecer parámetro de texto")
    void establecerParametroTexto_ConDatosValidos_DebeEstablecer() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("valor", "VALOR_TEXTO", "usuario", usuario);
        
        when(parametroService.establecerParametroTexto(gpoEmpresa, empresa, "PARAM_TEXTO", "VALOR_TEXTO", usuario))
                .thenReturn(parametroTest);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/texto", gpoEmpresa, empresa, "PARAM_TEXTO")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cveMedio").value("FECHA_SIS"));

        verify(parametroService).establecerParametroTexto(gpoEmpresa, empresa, "PARAM_TEXTO", "VALOR_TEXTO", usuario);
    }

    @Test
    @DisplayName("PUT /{cveMedio}/texto - Debe fallar sin valor")
    void establecerParametroTexto_SinValor_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", usuario);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/texto", gpoEmpresa, empresa, "PARAM_TEXTO")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Valor y usuario son requeridos"));
    }

    @Test
    @DisplayName("PUT /{cveMedio}/numero - Debe establecer parámetro numérico")
    void establecerParametroNumerico_ConDatosValidos_DebeEstablecer() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of("valor", "100.50", "usuario", usuario);
        
        when(parametroService.establecerParametroNumerico(eq(gpoEmpresa), eq(empresa), eq("PARAM_NUM"), 
                eq(new BigDecimal("100.50")), eq(usuario)))
                .thenReturn(parametroTest);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/numero", gpoEmpresa, empresa, "PARAM_NUM")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cveMedio").value("FECHA_SIS"));

        verify(parametroService).establecerParametroNumerico(eq(gpoEmpresa), eq(empresa), eq("PARAM_NUM"), 
                eq(new BigDecimal("100.50")), eq(usuario));
    }

    @Test
    @DisplayName("PUT /{cveMedio}/numero - Debe fallar sin usuario")
    void establecerParametroNumerico_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of("valor", "100.50");

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/numero", gpoEmpresa, empresa, "PARAM_NUM")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("PUT /{cveMedio}/fecha - Debe establecer parámetro de fecha")
    void establecerParametroFecha_ConDatosValidos_DebeEstablecer() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("valor", fechaTest.toString(), "usuario", usuario);
        
        when(parametroService.establecerParametroFecha(gpoEmpresa, empresa, "PARAM_FECHA", fechaTest, usuario))
                .thenReturn(parametroTest);

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/fecha", gpoEmpresa, empresa, "PARAM_FECHA")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cveMedio").value("FECHA_SIS"));

        verify(parametroService).establecerParametroFecha(gpoEmpresa, empresa, "PARAM_FECHA", fechaTest, usuario);
    }

    @Test
    @DisplayName("DELETE /{cveMedio} - Debe desactivar parámetro exitosamente")
    void desactivarParametro_ConUsuario_DebeDesactivar() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", usuario);

        // Act & Assert
        mockMvc.perform(delete("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Parámetro desactivado exitosamente"))
                .andExpect(jsonPath("$.parametro").value("PARAM_TEST"))
                .andExpect(jsonPath("$.usuario").value(usuario));

        verify(parametroService).desactivarParametro(gpoEmpresa, empresa, "PARAM_TEST", usuario);
    }

    @Test
    @DisplayName("DELETE /{cveMedio} - Debe fallar sin usuario")
    void desactivarParametro_SinUsuario_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of();

        // Act & Assert
        mockMvc.perform(delete("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Usuario es requerido"));
    }

    @Test
    @DisplayName("DELETE /{cveMedio} - Debe manejar excepción de negocio")
    void desactivarParametro_ConExcepcionNegocio_DebeRetornar400() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", usuario);
        
        doThrow(new CoreFinancieroException("Parámetro no puede desactivarse"))
                .when(parametroService).desactivarParametro(gpoEmpresa, empresa, "PARAM_TEST", usuario);

        // Act & Assert
        mockMvc.perform(delete("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Parámetro no puede desactivarse"));
    }

    @Test
    @DisplayName("GET /health - Debe retornar health check")
    void healthCheck_DebeRetornarStatusUp() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/parametros/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("ParametroController"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.funciones").exists())
                .andExpect(jsonPath("$.funciones.dameFechaSistema").exists())
                .andExpect(jsonPath("$.funciones.recorreFecha").exists())
                .andExpect(jsonPath("$.funciones.establecerFecha").exists());
    }

    @Test
    @DisplayName("Manejo de errores internos en listar parámetros")
    void listarParametros_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        when(parametroService.listarParametros(gpoEmpresa, empresa))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}", gpoEmpresa, empresa))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Manejo de errores internos en obtener parámetro")
    void obtenerParametro_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        when(parametroService.obtenerParametro(gpoEmpresa, empresa, "PARAM_TEST"))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(get("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "PARAM_TEST"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Manejo de errores internos en establecer parámetro texto")
    void establecerParametroTexto_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("valor", "VALOR", "usuario", usuario);
        
        when(parametroService.establecerParametroTexto(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/texto", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Manejo de errores internos en establecer parámetro numérico")  
    void establecerParametroNumerico_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        Map<String, Object> request = Map.of("valor", "100", "usuario", usuario);
        
        when(parametroService.establecerParametroNumerico(anyString(), anyString(), anyString(), Mockito.any(BigDecimal.class), anyString()))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/numero", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Manejo de errores internos en establecer parámetro fecha")
    void establecerParametroFecha_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("valor", fechaTest.toString(), "usuario", usuario);
        
        when(parametroService.establecerParametroFecha(anyString(), anyString(), anyString(), Mockito.any(LocalDate.class), anyString()))
                .thenThrow(new RuntimeException("Error interno"));

        // Act & Assert
        mockMvc.perform(put("/api/parametros/{gpo}/{emp}/{cveMedio}/fecha", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }

    @Test
    @DisplayName("Manejo de errores internos en desactivar parámetro")
    void desactivarParametro_ConErrorInterno_DebeRetornar500() throws Exception {
        // Arrange
        Map<String, String> request = Map.of("usuario", usuario);
        
        doThrow(new RuntimeException("Error interno"))
                .when(parametroService).desactivarParametro(anyString(), anyString(), anyString(), anyString());

        // Act & Assert
        mockMvc.perform(delete("/api/parametros/{gpo}/{emp}/{cveMedio}", gpoEmpresa, empresa, "PARAM_TEST")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error interno del servidor"));
    }
}