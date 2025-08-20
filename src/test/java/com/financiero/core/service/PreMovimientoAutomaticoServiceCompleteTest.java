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
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

/**
 * Tests completos para PreMovimientoAutomaticoService
 * Cobertura de todas las funcionalidades de generación automática
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PreMovimientoAutomaticoService - Tests completos")
class PreMovimientoAutomaticoServiceCompleteTest {

    @Mock private PfinPreMovimientoRepository preMovimientoRepository;
    @Mock private PfinPreMovimientoDetRepository preMovimientoDetRepository;
    @Mock private PfinCatOperacionRepository operacionRepository;
    @Mock private PfinCatConceptoRepository conceptoRepository;
    @Mock private PfinCatOperacionConceptoRepositoryMinimal operacionConceptoRepository;
    @Mock private FormulaCalculoValidator formulaValidator;
    @Mock private PreMovimientoService preMovimientoService;
    @Mock private ParametroService parametroService;
    @Mock private CalendarioService calendarioService;

    @InjectMocks
    private PreMovimientoAutomaticoService service;

    private String cveGpoEmpresa = "001";
    private String cveEmpresa = "001";
    private String cveOperacion = "FACTURA_VENTA";
    private Long idCuenta = 12345L;
    private BigDecimal impTotal = new BigDecimal("11600.00");
    private LocalDate fLiquidacion = LocalDate.of(2024, 3, 20);
    private String usuario = "TEST_USER";

    @BeforeEach
    void setUp() {
        // Configurar mocks básicos para todos los tests (usando lenient para evitar stubbing innecesario)
        lenient().when(parametroService.dameFechaSistema(anyString(), anyString()))
                .thenReturn(LocalDate.of(2024, 3, 15));
    }

    // ============ TESTS DE pGeneraPreMovtoAutomatico ============

    @Test
    @DisplayName("pGeneraPreMovtoAutomatico - Exitoso con configuración de porcentajes")
    void pGeneraPreMovtoAutomatico_ConPorcentajes_Exitoso() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionPorcentajes();
        PfinPreMovimiento preMovimientoCreado = crearPreMovimientoBase();
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);
        when(preMovimientoService.crearPreMovimiento(eq(cveGpoEmpresa), eq(cveEmpresa), any(), eq(false)))
                .thenReturn(preMovimientoCreado);

        // Act
        PfinPreMovimiento resultado = service.pGeneraPreMovtoAutomatico(
                cveGpoEmpresa, cveEmpresa, cveOperacion, idCuenta, 
                impTotal, fLiquidacion, usuario);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getIdPreMovimiento()).isEqualTo(1L);
        verify(preMovimientoDetRepository).saveAll(argThat(conceptos -> {
            List<PfinPreMovimientoDet> lista = (List<PfinPreMovimientoDet>) conceptos;
            return lista.size() == 2 && 
                   lista.stream().anyMatch(c -> c.getCveConcepto().equals("SUBTOTAL")) &&
                   lista.stream().anyMatch(c -> c.getCveConcepto().equals("IVA"));
        }));
    }

    @Test
    @DisplayName("pGeneraPreMovtoAutomatico - Error sin configuración")
    void pGeneraPreMovtoAutomatico_SinConfiguracion_DebeArrojarError() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThatThrownBy(() -> service.pGeneraPreMovtoAutomatico(
                cveGpoEmpresa, cveEmpresa, cveOperacion, idCuenta, 
                impTotal, fLiquidacion, usuario))
                .isInstanceOf(CoreFinancieroException.class)
                .hasMessageContaining("No existe configuración automática");
    }

    @Test
    @DisplayName("pGeneraPreMovtoAutomatico - Con fórmulas complejas")
    void pGeneraPreMovtoAutomatico_ConFormulas_Exitoso() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionConFormulas();
        PfinPreMovimiento preMovimientoCreado = crearPreMovimientoBase();
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);
        when(preMovimientoService.crearPreMovimiento(eq(cveGpoEmpresa), eq(cveEmpresa), any(), eq(false)))
                .thenReturn(preMovimientoCreado);
        when(formulaValidator.evaluarFormula(eq("SUBTOTAL * 0.16"), any()))
                .thenReturn(new BigDecimal("1600.00"));

        // Act
        PfinPreMovimiento resultado = service.pGeneraPreMovtoAutomatico(
                cveGpoEmpresa, cveEmpresa, cveOperacion, idCuenta, 
                impTotal, fLiquidacion, usuario);

        // Assert
        assertThat(resultado).isNotNull();
        verify(formulaValidator).evaluarFormula(eq("SUBTOTAL * 0.16"), any());
        verify(preMovimientoDetRepository).saveAll(any());
    }

    @Test
    @DisplayName("pGeneraPreMovtoAutomatico - Error en fórmula debe usar cálculo básico")
    void pGeneraPreMovtoAutomatico_ErrorFormula_UsaCalculoBasico() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionConFormulas();
        PfinPreMovimiento preMovimientoCreado = crearPreMovimientoBase();
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);
        when(preMovimientoService.crearPreMovimiento(eq(cveGpoEmpresa), eq(cveEmpresa), any(), eq(false)))
                .thenReturn(preMovimientoCreado);
        when(formulaValidator.evaluarFormula(any(), any()))
                .thenThrow(new RuntimeException("Error en fórmula"));

        // Act
        PfinPreMovimiento resultado = service.pGeneraPreMovtoAutomatico(
                cveGpoEmpresa, cveEmpresa, cveOperacion, idCuenta, 
                impTotal, fLiquidacion, usuario);

        // Assert
        assertThat(resultado).isNotNull();
        verify(preMovimientoDetRepository).saveAll(any());
    }

    // ============ TESTS DE generarConceptosAutomaticos ============

    @Test
    @DisplayName("generarConceptosAutomaticos - Debe generar conceptos para pre-movimiento existente")
    void generarConceptosAutomaticos_PreMovimientoExistente_GeneraConceptos() {
        // Arrange
        PfinPreMovimiento preMovimiento = crearPreMovimientoBase();
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionPorcentajes();
        
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        List<PfinPreMovimientoDet> conceptos = service.generarConceptosAutomaticos(preMovimiento);

        // Assert
        assertThat(conceptos).hasSize(2);
        assertThat(conceptos).anyMatch(c -> c.getCveConcepto().equals("SUBTOTAL"));
        assertThat(conceptos).anyMatch(c -> c.getCveConcepto().equals("IVA"));
    }

    // ============ TESTS DE tieneConfiguracionAutomatica ============

    @Test
    @DisplayName("tieneConfiguracionAutomatica - Con configuración válida debe retornar true")
    void tieneConfiguracionAutomatica_ConfiguracionValida_RetornaTrue() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionPorcentajes();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        boolean resultado = service.tieneConfiguracionAutomatica(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("tieneConfiguracionAutomatica - Sin configuración debe retornar false")
    void tieneConfiguracionAutomatica_SinConfiguracion_RetornaFalse() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(Collections.emptyList());

        // Act
        boolean resultado = service.tieneConfiguracionAutomatica(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado).isFalse();
    }

    @Test
    @DisplayName("tieneConfiguracionAutomatica - Sin conceptos obligatorios debe retornar false")
    void tieneConfiguracionAutomatica_SinObligatorios_RetornaFalse() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionSinObligatorios();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        boolean resultado = service.tieneConfiguracionAutomatica(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado).isFalse();
    }

    // ============ TESTS DE obtenerConfiguracionOperacionDTO ============

    @Test
    @DisplayName("obtenerConfiguracionOperacionDTO - Debe retornar DTOs ordenados")
    void obtenerConfiguracionOperacionDTO_DebeRetornarDTOsOrdenados() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionPorcentajes();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        List<PreMovimientoAutomaticoService.ConfiguracionConcepto> resultado = 
                service.obtenerConfiguracionOperacionDTO(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getCveConcepto()).isEqualTo("SUBTOTAL");
        assertThat(resultado.get(1).getCveConcepto()).isEqualTo("IVA");
    }

    @Test
    @DisplayName("obtenerConfiguracionOperacionDTO - Debe filtrar conceptos inactivos")
    void obtenerConfiguracionOperacionDTO_FiltraInactivos() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionConInactivos();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        List<PreMovimientoAutomaticoService.ConfiguracionConcepto> resultado = 
                service.obtenerConfiguracionOperacionDTO(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado).hasSize(1); // Solo el activo
        assertThat(resultado.get(0).getCveConcepto()).isEqualTo("SUBTOTAL");
    }

    // ============ TESTS DE validarConfiguracionOperacion ============

    @Test
    @DisplayName("validarConfiguracionOperacion - Configuración válida")
    void validarConfiguracionOperacion_ConfiguracionValida_RetornaExito() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionPorcentajes();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                service.validarConfiguracionOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado.isEsValido()).isTrue();
        assertThat(resultado.getErrores()).isEmpty();
    }

    @Test
    @DisplayName("validarConfiguracionOperacion - Sin configuración debe reportar error")
    void validarConfiguracionOperacion_SinConfiguracion_ReportaError() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(Collections.emptyList());

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                service.validarConfiguracionOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado.isEsValido()).isFalse();
        assertThat(resultado.getErrores()).hasSize(1);
        assertThat(resultado.getErrores().get(0)).contains("No existe configuración");
    }

    @Test
    @DisplayName("validarConfiguracionOperacion - Fórmula inválida debe reportar error")
    void validarConfiguracionOperacion_FormulaInvalida_ReportaError() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionConFormulaInvalida();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);
        when(formulaValidator.validarSintaxisFormula(anyString())).thenReturn(false);

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                service.validarConfiguracionOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado.isEsValido()).isFalse();
        assertThat(resultado.getErrores()).anyMatch(e -> e.contains("Fórmula inválida"));
    }

    @Test
    @DisplayName("validarConfiguracionOperacion - Porcentajes que no suman 100% debe reportar advertencia")
    void validarConfiguracionOperacion_PorcentajesIncorrectos_ReportaAdvertencia() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionPorcentajesIncorrectos();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                service.validarConfiguracionOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado.isEsValido()).isTrue(); // Es válido, solo advertencia
        assertThat(resultado.getAdvertencias()).anyMatch(a -> a.contains("no suman 100%"));
    }

    @Test
    @DisplayName("validarConfiguracionOperacion - Sin obligatorios debe reportar advertencia")
    void validarConfiguracionOperacion_SinObligatorios_ReportaAdvertencia() {
        // Arrange
        List<PfinCatOperacionConcepto> configuracion = crearConfiguracionSinObligatorios();
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenReturn(configuracion);

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                service.validarConfiguracionOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado.isEsValido()).isTrue();
        assertThat(resultado.getAdvertencias()).anyMatch(a -> a.contains("no tiene conceptos obligatorios"));
    }

    @Test
    @DisplayName("validarConfiguracionOperacion - Error de excepción debe reportar error")
    void validarConfiguracionOperacion_ExcepcionInterna_ReportaError() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion)).thenThrow(new RuntimeException("DB Error"));

        // Act
        PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                service.validarConfiguracionOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        // Assert
        assertThat(resultado.isEsValido()).isFalse();
        assertThat(resultado.getErrores()).anyMatch(e -> e.contains("Error validando configuración"));
    }

    // ============ MÉTODOS DE CREACIÓN DE DATOS DE PRUEBA ============

    private PfinPreMovimiento crearPreMovimientoBase() {
        PfinPreMovimiento preMovimiento = new PfinPreMovimiento();
        preMovimiento.setCveGpoEmpresa(cveGpoEmpresa);
        preMovimiento.setCveEmpresa(cveEmpresa);
        preMovimiento.setIdPreMovimiento(1L);
        preMovimiento.setIdCuenta(idCuenta);
        preMovimiento.setCveOperacion(cveOperacion);
        preMovimiento.setImpNeto(impTotal);
        preMovimiento.setFLiquidacion(fLiquidacion);
        preMovimiento.setCveUsuario(usuario);
        preMovimiento.setFOperacion(LocalDate.of(2024, 3, 15));
        return preMovimiento;
    }

    private List<PfinCatOperacionConcepto> crearConfiguracionPorcentajes() {
        List<PfinCatOperacionConcepto> configuracion = new ArrayList<>();
        
        // SUBTOTAL - 86.21%
        PfinCatOperacionConcepto subtotal = new PfinCatOperacionConcepto();
        subtotal.setCveGpoEmpresa(cveGpoEmpresa);
        subtotal.setCveEmpresa(cveEmpresa);
        subtotal.setCveOperacion(cveOperacion);
        subtotal.setCveConcepto("SUBTOTAL");
        subtotal.setPorcentaje(new BigDecimal("86.21"));
        subtotal.setOrden(1);
        subtotal.setBObligatorio("S");
        subtotal.setBAutomatico("S");
        subtotal.setBActivo("S");
        configuracion.add(subtotal);
        
        // IVA - 13.79%
        PfinCatOperacionConcepto iva = new PfinCatOperacionConcepto();
        iva.setCveGpoEmpresa(cveGpoEmpresa);
        iva.setCveEmpresa(cveEmpresa);
        iva.setCveOperacion(cveOperacion);
        iva.setCveConcepto("IVA");
        iva.setPorcentaje(new BigDecimal("13.79"));
        iva.setOrden(2);
        iva.setBObligatorio("S");
        iva.setBAutomatico("S");
        iva.setBActivo("S");
        configuracion.add(iva);
        
        return configuracion;
    }

    private List<PfinCatOperacionConcepto> crearConfiguracionConFormulas() {
        List<PfinCatOperacionConcepto> configuracion = new ArrayList<>();
        
        // SUBTOTAL - 86.21%
        PfinCatOperacionConcepto subtotal = new PfinCatOperacionConcepto();
        subtotal.setCveGpoEmpresa(cveGpoEmpresa);
        subtotal.setCveEmpresa(cveEmpresa);
        subtotal.setCveOperacion(cveOperacion);
        subtotal.setCveConcepto("SUBTOTAL");
        subtotal.setPorcentaje(new BigDecimal("86.21"));
        subtotal.setOrden(1);
        subtotal.setBObligatorio("S");
        subtotal.setBAutomatico("S");
        subtotal.setBActivo("S");
        configuracion.add(subtotal);
        
        // IVA - Con fórmula
        PfinCatOperacionConcepto iva = new PfinCatOperacionConcepto();
        iva.setCveGpoEmpresa(cveGpoEmpresa);
        iva.setCveEmpresa(cveEmpresa);
        iva.setCveOperacion(cveOperacion);
        iva.setCveConcepto("IVA");
        iva.setFormulaCalculo("SUBTOTAL * 0.16");
        iva.setOrden(2);
        iva.setBObligatorio("S");
        iva.setBAutomatico("S");
        iva.setBActivo("S");
        configuracion.add(iva);
        
        return configuracion;
    }

    private List<PfinCatOperacionConcepto> crearConfiguracionSinObligatorios() {
        List<PfinCatOperacionConcepto> configuracion = new ArrayList<>();
        
        PfinCatOperacionConcepto concepto = new PfinCatOperacionConcepto();
        concepto.setCveGpoEmpresa(cveGpoEmpresa);
        concepto.setCveEmpresa(cveEmpresa);
        concepto.setCveOperacion(cveOperacion);
        concepto.setCveConcepto("OPCIONAL");
        concepto.setPorcentaje(new BigDecimal("100.00"));
        concepto.setOrden(1);
        concepto.setBObligatorio("N"); // No obligatorio
        concepto.setBAutomatico("S");
        concepto.setBActivo("S");
        configuracion.add(concepto);
        
        return configuracion;
    }

    private List<PfinCatOperacionConcepto> crearConfiguracionConInactivos() {
        List<PfinCatOperacionConcepto> configuracion = new ArrayList<>();
        
        // Concepto activo
        PfinCatOperacionConcepto activo = new PfinCatOperacionConcepto();
        activo.setCveGpoEmpresa(cveGpoEmpresa);
        activo.setCveEmpresa(cveEmpresa);
        activo.setCveOperacion(cveOperacion);
        activo.setCveConcepto("SUBTOTAL");
        activo.setPorcentaje(new BigDecimal("100.00"));
        activo.setOrden(1);
        activo.setBObligatorio("S");
        activo.setBAutomatico("S");
        activo.setBActivo("S");
        configuracion.add(activo);
        
        // Concepto inactivo
        PfinCatOperacionConcepto inactivo = new PfinCatOperacionConcepto();
        inactivo.setCveGpoEmpresa(cveGpoEmpresa);
        inactivo.setCveEmpresa(cveEmpresa);
        inactivo.setCveOperacion(cveOperacion);
        inactivo.setCveConcepto("INACTIVO");
        inactivo.setPorcentaje(new BigDecimal("0.00"));
        inactivo.setOrden(2);
        inactivo.setBObligatorio("N");
        inactivo.setBAutomatico("S");
        inactivo.setBActivo("N"); // Inactivo
        configuracion.add(inactivo);
        
        return configuracion;
    }

    private List<PfinCatOperacionConcepto> crearConfiguracionConFormulaInvalida() {
        List<PfinCatOperacionConcepto> configuracion = new ArrayList<>();
        
        PfinCatOperacionConcepto concepto = new PfinCatOperacionConcepto();
        concepto.setCveGpoEmpresa(cveGpoEmpresa);
        concepto.setCveEmpresa(cveEmpresa);
        concepto.setCveOperacion(cveOperacion);
        concepto.setCveConcepto("INVALID");
        concepto.setFormulaCalculo("SINTAXIS_INVALIDA ++ ERROR");
        concepto.setOrden(1);
        concepto.setBObligatorio("S");
        concepto.setBAutomatico("S");
        concepto.setBActivo("S");
        configuracion.add(concepto);
        
        return configuracion;
    }

    private List<PfinCatOperacionConcepto> crearConfiguracionPorcentajesIncorrectos() {
        List<PfinCatOperacionConcepto> configuracion = new ArrayList<>();
        
        // Total suma 95% (no 100%)
        PfinCatOperacionConcepto concepto1 = new PfinCatOperacionConcepto();
        concepto1.setCveGpoEmpresa(cveGpoEmpresa);
        concepto1.setCveEmpresa(cveEmpresa);
        concepto1.setCveOperacion(cveOperacion);
        concepto1.setCveConcepto("CONCEPTO1");
        concepto1.setPorcentaje(new BigDecimal("60.00"));
        concepto1.setOrden(1);
        concepto1.setBObligatorio("S");
        concepto1.setBAutomatico("S");
        concepto1.setBActivo("S");
        configuracion.add(concepto1);
        
        PfinCatOperacionConcepto concepto2 = new PfinCatOperacionConcepto();
        concepto2.setCveGpoEmpresa(cveGpoEmpresa);
        concepto2.setCveEmpresa(cveEmpresa);
        concepto2.setCveOperacion(cveOperacion);
        concepto2.setCveConcepto("CONCEPTO2");
        concepto2.setPorcentaje(new BigDecimal("35.00"));
        concepto2.setOrden(2);
        concepto2.setBObligatorio("S");
        concepto2.setBAutomatico("S");
        concepto2.setBActivo("S");
        configuracion.add(concepto2);
        
        return configuracion;
    }
}