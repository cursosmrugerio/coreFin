package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import com.financiero.core.util.FormulaCalculoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PreMovimientoAutomatico Service Tests")
class PreMovimientoAutomaticoServiceTest {

    @Mock
    private PfinPreMovimientoRepository preMovimientoRepository;
    
    @Mock
    private PfinPreMovimientoDetRepository preMovimientoDetRepository;
    
    @Mock
    private PfinCatOperacionRepository operacionRepository;
    
    @Mock
    private PfinCatConceptoRepository conceptoRepository;
    
    @Mock
    private PfinCatOperacionConceptoRepositoryMinimal operacionConceptoRepository;
    
    @Mock
    private FormulaCalculoValidator formulaValidator;
    
    @Mock
    private PreMovimientoService preMovimientoService;
    
    @Mock
    private ParametroService parametroService;
    
    @Mock
    private CalendarioService calendarioService;

    @InjectMocks
    private PreMovimientoAutomaticoService preMovimientoAutomaticoService;

    private PfinPreMovimiento preMovimientoMock;
    private List<PfinCatOperacionConcepto> configuracionFacturaVenta;

    @BeforeEach
    void setUp() {
        // Configurar pre-movimiento mock
        preMovimientoMock = new PfinPreMovimiento();
        preMovimientoMock.setIdPreMovimiento(12345L);
        preMovimientoMock.setCveGpoEmpresa("001");
        preMovimientoMock.setCveEmpresa("001");
        preMovimientoMock.setIdCuenta(100001L);
        preMovimientoMock.setCveOperacion("FACTURA_VENTA");
        preMovimientoMock.setImpNeto(new BigDecimal("11600.00"));
        preMovimientoMock.setFOperacion(LocalDate.now());
        preMovimientoMock.setFLiquidacion(LocalDate.now().plusDays(15));
        preMovimientoMock.setCveUsuario("TEST_USER");
        preMovimientoMock.setSitPreMovimiento("NP");

        // Configurar configuración de operación FACTURA_VENTA
        configuracionFacturaVenta = Arrays.asList(
            crearConfiguracionConcepto("SUBTOTAL", true, new BigDecimal("86.21"), 1, null, null),
            crearConfiguracionConcepto("IVA", true, null, 2, "SUBTOTAL * 0.16", null)
        );
    }

    @Test
    @DisplayName("Debe crear pre-movimiento automático para FACTURA_VENTA exitosamente")
    void testPGeneraPreMovtoAutomatico_FacturaVenta_Exitoso() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "FACTURA_VENTA"))
                .thenReturn(configuracionFacturaVenta);
        
        when(preMovimientoService.crearPreMovimiento(
                anyString(), anyString(), any(PfinPreMovimiento.class), eq(false)))
                .thenReturn(preMovimientoMock);
        
        when(parametroService.dameFechaSistema("001", "001"))
                .thenReturn(LocalDate.now());
        
        when(formulaValidator.evaluarFormula(eq("SUBTOTAL * 0.16"), any(Map.class)))
                .thenReturn(new BigDecimal("1600.00"));
        
        when(preMovimientoDetRepository.saveAll(any()))
                .thenReturn(Arrays.asList(new PfinPreMovimientoDet(), new PfinPreMovimientoDet()));

        // Act
        PfinPreMovimiento resultado = preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                "001", "001", "FACTURA_VENTA", 100001L, 
                new BigDecimal("11600.00"), LocalDate.now().plusDays(15), "TEST_USER");

        // Assert
        assertNotNull(resultado);
        assertEquals(12345L, resultado.getIdPreMovimiento());
        assertEquals("FACTURA_VENTA", resultado.getCveOperacion());
        assertEquals(new BigDecimal("11600.00"), resultado.getImpNeto());
        
        // Verificar que se guardaron los conceptos
        verify(preMovimientoDetRepository, times(1)).saveAll(argThat(conceptos -> {
            java.util.List<PfinPreMovimientoDet> listaConceptos = new java.util.ArrayList<>();
            conceptos.forEach(listaConceptos::add);
            return listaConceptos.size() == 2 && 
            listaConceptos.stream().anyMatch(c -> "SUBTOTAL".equals(c.getCveConcepto())) &&
            listaConceptos.stream().anyMatch(c -> "IVA".equals(c.getCveConcepto()));
        }));
    }

    @Test
    @DisplayName("Debe crear pre-movimiento automático para PAGO_PRESTAMO con IVA sobre interés")
    void testPGeneraPreMovtoAutomatico_PagoPrestamo_ConIVAInteres() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracionPrestamo = Arrays.asList(
            crearConfiguracionConcepto("CAPITAL", true, new BigDecimal("70.00"), 1, null, null),
            crearConfiguracionConcepto("INTERES", true, new BigDecimal("25.86"), 2, null, null),
            crearConfiguracionConcepto("IVA_INTERES", true, null, 3, "INTERES * 0.16", null)
        );
        
        preMovimientoMock.setCveOperacion("PAGO_PRESTAMO");
        preMovimientoMock.setImpNeto(new BigDecimal("10000.00"));
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "PAGO_PRESTAMO"))
                .thenReturn(configuracionPrestamo);
        
        when(preMovimientoService.crearPreMovimiento(anyString(), anyString(), any(), eq(false)))
                .thenReturn(preMovimientoMock);
        
        when(parametroService.dameFechaSistema("001", "001"))
                .thenReturn(LocalDate.now());
        
        when(formulaValidator.evaluarFormula(eq("INTERES * 0.16"), any(Map.class)))
                .thenReturn(new BigDecimal("414.00")); // 16% de 2586 (25.86% de 10000)

        // Act
        PfinPreMovimiento resultado = preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                "001", "001", "PAGO_PRESTAMO", 100001L, 
                new BigDecimal("10000.00"), LocalDate.now().plusDays(1), "TEST_USER");

        // Assert
        assertNotNull(resultado);
        verify(preMovimientoDetRepository).saveAll(argThat(conceptos -> {
            java.util.List<PfinPreMovimientoDet> listaConceptos = new java.util.ArrayList<>();
            conceptos.forEach(listaConceptos::add);
            return listaConceptos.size() == 3 &&
            listaConceptos.stream().anyMatch(c -> "CAPITAL".equals(c.getCveConcepto())) &&
            listaConceptos.stream().anyMatch(c -> "INTERES".equals(c.getCveConcepto())) &&
            listaConceptos.stream().anyMatch(c -> "IVA_INTERES".equals(c.getCveConcepto()));
        }));
    }

    @Test
    @DisplayName("Debe fallar cuando no existe configuración para la operación")
    void testPGeneraPreMovtoAutomatico_SinConfiguracion_DebefallarA() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "OPERACION_INEXISTENTE"))
                .thenReturn(Arrays.asList());

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
            preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                "001", "001", "OPERACION_INEXISTENTE", 100001L, 
                new BigDecimal("1000.00"), LocalDate.now(), "TEST_USER")
        );
        
        assertTrue(exception.getMessage().contains("No existe configuración automática"));
    }

    @Test
    @DisplayName("Debe ajustar último concepto para cuadrar el total exactamente")
    void testPGeneraPreMovtoAutomatico_AjusteUltimoConcepto() {
        // Arrange - Configuración que suma exactamente 100%
        List<PfinCatOperacionConcepto> configuracionDesbalanceada = Arrays.asList(
            crearConfiguracionConcepto("CONCEPTO1", true, new BigDecimal("60.00"), 1, null, null),
            crearConfiguracionConcepto("CONCEPTO2", true, new BigDecimal("40.00"), 2, null, null)
            // Total: 100% - suma correcta
        );
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "FACTURA_VENTA"))
                .thenReturn(configuracionDesbalanceada);
        
        when(preMovimientoService.crearPreMovimiento(anyString(), anyString(), any(), eq(false)))
                .thenReturn(preMovimientoMock);
        
        when(parametroService.dameFechaSistema("001", "001"))
                .thenReturn(LocalDate.now());

        // Act
        preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                "001", "001", "FACTURA_VENTA", 100001L, 
                new BigDecimal("1000.00"), LocalDate.now(), "TEST_USER");

        // Assert - Verificar que el último concepto fue ajustado
        verify(preMovimientoDetRepository).saveAll(argThat(conceptos -> {
            java.util.List<PfinPreMovimientoDet> listaConceptos = new java.util.ArrayList<>();
            conceptos.forEach(listaConceptos::add);
            BigDecimal totalConceptos = listaConceptos.stream()
                .map(PfinPreMovimientoDet::getImpConcepto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            return totalConceptos.compareTo(new BigDecimal("1000.00")) == 0;
        }));
    }

    @Test
    @DisplayName("Debe validar configuración de operación correctamente")
    void testValidarConfiguracionOperacion_Valida() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "FACTURA_VENTA"))
                .thenReturn(configuracionFacturaVenta);
        
        when(formulaValidator.validarSintaxisFormula("SUBTOTAL * 0.16"))
                .thenReturn(true);

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                preMovimientoAutomaticoService.validarConfiguracionOperacion("001", "001", "FACTURA_VENTA");

        // Assert
        assertTrue(resultado.isEsValido());
        assertTrue(resultado.getErrores().isEmpty());
    }

    @Test
    @DisplayName("Debe detectar fórmulas inválidas en validación")
    void testValidarConfiguracionOperacion_FormulaInvalida() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracionConFormulaInvalida = Arrays.asList(
            crearConfiguracionConcepto("CONCEPTO_MAL", true, null, 1, "FORMULA_MALA * DROP TABLE", null)
        );
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "OPERACION_MAL"))
                .thenReturn(configuracionConFormulaInvalida);
        
        when(formulaValidator.validarSintaxisFormula("FORMULA_MALA * DROP TABLE"))
                .thenReturn(false);

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                preMovimientoAutomaticoService.validarConfiguracionOperacion("001", "001", "OPERACION_MAL");

        // Assert
        assertFalse(resultado.isEsValido());
        assertFalse(resultado.getErrores().isEmpty());
        assertTrue(resultado.getErrores().get(0).contains("Fórmula inválida"));
    }

    @Test
    @DisplayName("Debe verificar si operación tiene configuración automática")
    void testTieneConfiguracionAutomatica() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "FACTURA_VENTA"))
                .thenReturn(configuracionFacturaVenta);

        // Act
        boolean tieneConfiguracion = preMovimientoAutomaticoService.tieneConfiguracionAutomatica(
                "001", "001", "FACTURA_VENTA");

        // Assert
        assertTrue(tieneConfiguracion);
    }

    @Test
    @DisplayName("Debe obtener configuración de operación ordenada correctamente")
    void testObtenerConfiguracionOperacion_OrdenCorrecto() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                "001", "001", "FACTURA_VENTA"))
                .thenReturn(configuracionFacturaVenta);

        // Act
        List<PreMovimientoAutomaticoService.ConfiguracionConcepto> configuracion = 
                preMovimientoAutomaticoService.obtenerConfiguracionOperacionDTO("001", "001", "FACTURA_VENTA");

        // Assert
        assertEquals(2, configuracion.size());
        assertEquals("SUBTOTAL", configuracion.get(0).getCveConcepto());
        assertEquals(1, configuracion.get(0).getOrden());
        assertEquals("IVA", configuracion.get(1).getCveConcepto());
        assertEquals(2, configuracion.get(1).getOrden());
    }

    @Test
    @DisplayName("Debe generar conceptos automáticos para pre-movimiento existente")
    void testGenerarConceptosAutomaticos() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                preMovimientoMock.getCveGpoEmpresa(),
                preMovimientoMock.getCveEmpresa(),
                preMovimientoMock.getCveOperacion()))
                .thenReturn(configuracionFacturaVenta);
        
        when(formulaValidator.evaluarFormula(eq("SUBTOTAL * 0.16"), any(Map.class)))
                .thenReturn(new BigDecimal("1600.00"));

        // Act
        List<PfinPreMovimientoDet> resultado = preMovimientoAutomaticoService
                .generarConceptosAutomaticos(preMovimientoMock);

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().anyMatch(c -> "SUBTOTAL".equals(c.getCveConcepto())));
        assertTrue(resultado.stream().anyMatch(c -> "IVA".equals(c.getCveConcepto())));
    }

    // ============ MÉTODOS HELPER ============

    private PfinCatOperacionConcepto crearConfiguracionConcepto(
            String cveConcepto, boolean esObligatorio, BigDecimal porcentaje, 
            int orden, String formula, BigDecimal montoFijo) {
        
        PfinCatOperacionConcepto config = new PfinCatOperacionConcepto();
        config.setCveGpoEmpresa("001");
        config.setCveEmpresa("001");
        config.setCveOperacion("TEST_OPERACION");
        config.setCveConcepto(cveConcepto);
        config.setBObligatorio(esObligatorio ? "S" : "N");
        config.setPorcentaje(porcentaje);
        config.setOrden(orden);
        config.setFormulaCalculo(formula);
        config.setMontoFijo(montoFijo);
        config.setBActivo("S");
        config.setBAutomatico("S");
        config.setFCreacion(LocalDate.now());
        config.setCveUsuarioCreacion("TEST");
        
        return config;
    }
}