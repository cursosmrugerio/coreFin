package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PreMovimientoService - Additional Coverage Tests")
class PreMovimientoServiceAdditionalTest {

    @InjectMocks
    private PreMovimientoService preMovimientoService;

    @Mock private PfinPreMovimientoRepository preMovimientoRepository;
    @Mock private PfinPreMovimientoDetRepository preMovimientoDetRepository;
    @Mock private PfinCatOperacionRepository operacionRepository;
    @Mock private PfinCatConceptoRepository conceptoRepository;
    @Mock private PfinCatOperacionConceptoRepositoryMinimal operacionConceptoRepository;
    @Mock private PfinParametroRepository parametroRepository;
    @Mock private ParametroService parametroService;
    @Mock private CalendarioService calendarioService;

    private String gpoEmpresa = "001";
    private String empresa = "001";
    private String usuario = "TEST_USER";
    private LocalDate fechaTest = LocalDate.of(2024, 8, 15); // Usar fecha fija del pasado

    private PfinPreMovimiento preMovimientoTest;
    private PfinCatOperacion operacionTest;
    private PfinCatOperacionConcepto conceptoOperacionTest;

    @BeforeEach
    void setUp() {
        preMovimientoTest = new PfinPreMovimiento();
        preMovimientoTest.setCveGpoEmpresa(gpoEmpresa);
        preMovimientoTest.setCveEmpresa(empresa);
        preMovimientoTest.setIdPreMovimiento(1L);
        preMovimientoTest.setIdCuenta(100L);
        preMovimientoTest.setCveOperacion("DEPO");
        preMovimientoTest.setImpNeto(new BigDecimal("1000.00"));
        preMovimientoTest.setFOperacion(fechaTest);
        preMovimientoTest.setCveUsuario(usuario);
        preMovimientoTest.setSitPreMovimiento("NP");

        operacionTest = new PfinCatOperacion();
        operacionTest.setCveGpoEmpresa(gpoEmpresa);
        operacionTest.setCveEmpresa(empresa);
        operacionTest.setCveOperacion("DEPO");
        operacionTest.setDescOperacion("Deposito");
        operacionTest.setBActivo("S");

        conceptoOperacionTest = new PfinCatOperacionConcepto();
        conceptoOperacionTest.setCveGpoEmpresa(gpoEmpresa);
        conceptoOperacionTest.setCveEmpresa(empresa);
        conceptoOperacionTest.setCveOperacion("DEPO");
        conceptoOperacionTest.setCveConcepto("MONTO");
        conceptoOperacionTest.setMontoFijo(BigDecimal.ZERO);
        conceptoOperacionTest.setPorcentaje(new BigDecimal("100.00"));
        conceptoOperacionTest.setBActivo("S");
        conceptoOperacionTest.setOrden(1);
        conceptoOperacionTest.setBAutomatico("S");
    }

    @Test
    @DisplayName("crearPreMovimiento - Con datos válidos debe crear exitosamente")
    void crearPreMovimiento_ConDatosValidos_DebeCrearExitosamente() {
        // Arrange
        when(preMovimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(1L);
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Optional.of(operacionTest));
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(LocalDate.of(2024, 8, 20));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Arrays.asList(conceptoOperacionTest));
        when(preMovimientoDetRepository.saveAll(anyList())).thenReturn(Arrays.asList());

        PfinPreMovimiento nuevoPreMovimiento = new PfinPreMovimiento();
        nuevoPreMovimiento.setIdCuenta(100L);
        nuevoPreMovimiento.setCveOperacion("DEPO");
        nuevoPreMovimiento.setImpNeto(new BigDecimal("1000.00"));
        nuevoPreMovimiento.setFOperacion(fechaTest);
        nuevoPreMovimiento.setCveUsuario(usuario);

        // Act
        PfinPreMovimiento resultado = preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, nuevoPreMovimiento);

        // Assert
        assertNotNull(resultado);
        assertEquals(gpoEmpresa, resultado.getCveGpoEmpresa());
        assertEquals(empresa, resultado.getCveEmpresa());
        assertEquals("NP", resultado.getSitPreMovimiento());
        
        verify(preMovimientoRepository).findNextId(gpoEmpresa, empresa);
        verify(operacionRepository).findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO");
        verify(preMovimientoRepository).save(any(PfinPreMovimiento.class));
    }

    @Test
    @DisplayName("crearPreMovimiento - Sin ID debe generar uno nuevo")
    void crearPreMovimiento_SinId_DebeGenerarNuevo() {
        // Arrange
        when(preMovimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(5L);
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Optional.of(operacionTest));
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(LocalDate.of(2024, 8, 20));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Arrays.asList());

        PfinPreMovimiento nuevoPreMovimiento = new PfinPreMovimiento();
        nuevoPreMovimiento.setIdCuenta(100L);
        nuevoPreMovimiento.setCveOperacion("DEPO");
        nuevoPreMovimiento.setImpNeto(new BigDecimal("1000.00"));
        nuevoPreMovimiento.setFOperacion(fechaTest);
        nuevoPreMovimiento.setCveUsuario(usuario);
        // Sin ID para que se genere automáticamente

        // Act
        preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, nuevoPreMovimiento);

        // Assert
        verify(preMovimientoRepository).findNextId(gpoEmpresa, empresa);
        assertEquals(5L, nuevoPreMovimiento.getIdPreMovimiento());
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe validar datos básicos requeridos")
    void crearPreMovimiento_SinIdCuenta_DebeLanzarExcepcion() {
        // Arrange
        PfinPreMovimiento preMovimientoInvalido = new PfinPreMovimiento();
        preMovimientoInvalido.setCveOperacion("DEPO");
        preMovimientoInvalido.setImpNeto(new BigDecimal("1000.00"));
        preMovimientoInvalido.setFOperacion(fechaTest);
        preMovimientoInvalido.setCveUsuario(usuario);
        // Sin ID de cuenta - inválido

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimientoInvalido);
        });
        
        assertEquals("ID de cuenta es requerido", exception.getMessage());
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe validar operación requerida")
    void crearPreMovimiento_SinOperacion_DebeLanzarExcepcion() {
        // Arrange
        PfinPreMovimiento preMovimientoInvalido = new PfinPreMovimiento();
        preMovimientoInvalido.setIdCuenta(100L);
        preMovimientoInvalido.setImpNeto(new BigDecimal("1000.00"));
        preMovimientoInvalido.setFOperacion(fechaTest);
        preMovimientoInvalido.setCveUsuario(usuario);
        // Sin operación - inválido

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimientoInvalido);
        });
        
        assertEquals("Clave de operación es requerida", exception.getMessage());
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe validar importe diferente de cero")
    void crearPreMovimiento_ConImporteCero_DebeLanzarExcepcion() {
        // Arrange
        PfinPreMovimiento preMovimientoInvalido = new PfinPreMovimiento();
        preMovimientoInvalido.setIdCuenta(100L);
        preMovimientoInvalido.setCveOperacion("DEPO");
        preMovimientoInvalido.setImpNeto(BigDecimal.ZERO);
        preMovimientoInvalido.setFOperacion(fechaTest);
        preMovimientoInvalido.setCveUsuario(usuario);

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimientoInvalido);
        });
        
        assertEquals("Importe neto debe ser diferente de cero", exception.getMessage());
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe validar fecha de operación requerida")
    void crearPreMovimiento_SinFechaOperacion_DebeLanzarExcepcion() {
        // Arrange
        PfinPreMovimiento preMovimientoInvalido = new PfinPreMovimiento();
        preMovimientoInvalido.setIdCuenta(100L);
        preMovimientoInvalido.setCveOperacion("DEPO");
        preMovimientoInvalido.setImpNeto(new BigDecimal("1000.00"));
        preMovimientoInvalido.setCveUsuario(usuario);
        // Sin fecha - inválido

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimientoInvalido);
        });
        
        assertEquals("Fecha de operación es requerida", exception.getMessage());
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe validar usuario requerido")
    void crearPreMovimiento_SinUsuario_DebeLanzarExcepcion() {
        // Arrange
        PfinPreMovimiento preMovimientoInvalido = new PfinPreMovimiento();
        preMovimientoInvalido.setIdCuenta(100L);
        preMovimientoInvalido.setCveOperacion("DEPO");
        preMovimientoInvalido.setImpNeto(new BigDecimal("1000.00"));
        preMovimientoInvalido.setFOperacion(fechaTest);
        // Sin usuario - inválido

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimientoInvalido);
        });
        
        assertEquals("Usuario es requerido", exception.getMessage());
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe validar que la operación existe")
    void crearPreMovimiento_ConOperacionInexistente_DebeLanzarExcepcion() {
        // Arrange
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "INVALID"))
                .thenReturn(Optional.empty());

        PfinPreMovimiento preMovimientoInvalido = new PfinPreMovimiento();
        preMovimientoInvalido.setIdCuenta(100L);
        preMovimientoInvalido.setCveOperacion("INVALID");
        preMovimientoInvalido.setImpNeto(new BigDecimal("1000.00"));
        preMovimientoInvalido.setFOperacion(fechaTest);
        preMovimientoInvalido.setCveUsuario(usuario);

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimientoInvalido);
        });
        
        assertEquals("Operación no encontrada o inactiva: INVALID", exception.getMessage());
        verify(operacionRepository).findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "INVALID");
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe calcular fecha liquidación si no está presente")
    void crearPreMovimiento_SinFechaLiquidacion_DebeCalcularla() {
        // Arrange
        LocalDate fechaLiquidacionEsperada = fechaTest.plusDays(1);
        
        when(preMovimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(1L);
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Optional.of(operacionTest));
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(false);
        when(calendarioService.obtenerProximoDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(fechaLiquidacionEsperada);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Arrays.asList());

        PfinPreMovimiento nuevoPreMovimiento = new PfinPreMovimiento();
        nuevoPreMovimiento.setIdCuenta(100L);
        nuevoPreMovimiento.setCveOperacion("DEPO");
        nuevoPreMovimiento.setImpNeto(new BigDecimal("1000.00"));
        nuevoPreMovimiento.setFOperacion(fechaTest);
        nuevoPreMovimiento.setCveUsuario(usuario);
        // Sin fecha de liquidación para que se calcule automáticamente

        // Act
        preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, nuevoPreMovimiento);

        // Assert
        assertEquals(fechaLiquidacionEsperada, nuevoPreMovimiento.getFLiquidacion());
        verify(calendarioService).esDiaHabil(gpoEmpresa, empresa, fechaTest);
        verify(calendarioService).obtenerProximoDiaHabil(gpoEmpresa, empresa, fechaTest);
    }

    @Test
    @DisplayName("crearPreMovimiento - Debe usar fecha operación como liquidación si es día hábil")
    void crearPreMovimiento_EnDiaHabil_DebeUsarMismaFechaLiquidacion() {
        // Arrange
        when(preMovimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(1L);
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Optional.of(operacionTest));
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(LocalDate.of(2024, 8, 20));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Arrays.asList());

        PfinPreMovimiento nuevoPreMovimiento = new PfinPreMovimiento();
        nuevoPreMovimiento.setIdCuenta(100L);
        nuevoPreMovimiento.setCveOperacion("DEPO");
        nuevoPreMovimiento.setImpNeto(new BigDecimal("1000.00"));
        nuevoPreMovimiento.setFOperacion(fechaTest);
        nuevoPreMovimiento.setCveUsuario(usuario);

        // Act
        preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, nuevoPreMovimiento);

        // Assert
        assertEquals(fechaTest, nuevoPreMovimiento.getFLiquidacion());
        verify(calendarioService).esDiaHabil(gpoEmpresa, empresa, fechaTest);
        verify(calendarioService, never()).obtenerProximoDiaHabil(any(), any(), any());
    }

    @Test
    @DisplayName("generarConceptosAutomaticos - Debe generar conceptos basados en configuración")
    void generarConceptosAutomaticos_ConConceptosConfigurados_DebeGenerarlos() {
        // Arrange
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Arrays.asList(conceptoOperacionTest));
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);
        when(preMovimientoDetRepository.saveAll(anyList())).thenReturn(Arrays.asList());
        when(preMovimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(1L);
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Optional.of(operacionTest));
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(LocalDate.of(2024, 8, 20));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaTest)).thenReturn(true);

        PfinPreMovimiento nuevoPreMovimiento = new PfinPreMovimiento();
        nuevoPreMovimiento.setIdCuenta(100L);
        nuevoPreMovimiento.setCveOperacion("DEPO");
        nuevoPreMovimiento.setImpNeto(new BigDecimal("1000.00"));
        nuevoPreMovimiento.setFOperacion(fechaTest);
        nuevoPreMovimiento.setCveUsuario(usuario);

        // Act
        preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, nuevoPreMovimiento);

        // Assert
        verify(operacionConceptoRepository).findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO");
        verify(preMovimientoDetRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("agregarConcepto - Debe agregar concepto a pre-movimiento existente")
    void agregarConcepto_ConDatosValidos_DebeAgregarConcepto() {
        // Arrange
        PfinPreMovimientoDet conceptoGuardado = new PfinPreMovimientoDet();
        conceptoGuardado.setCveGpoEmpresa(gpoEmpresa);
        conceptoGuardado.setCveEmpresa(empresa);
        conceptoGuardado.setIdPreMovimiento(1L);
        conceptoGuardado.setCveConcepto("COMISION");
        conceptoGuardado.setImpConcepto(new BigDecimal("50.00"));
        
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(preMovimientoDetRepository.existsByCveGpoEmpresaAndCveEmpresaAndIdPreMovimientoAndCveConcepto(
                gpoEmpresa, empresa, 1L, "COMISION")).thenReturn(false);
        when(conceptoRepository.existsByCveGpoEmpresaAndCveEmpresaAndCveConcepto(gpoEmpresa, empresa, "COMISION"))
                .thenReturn(true);
        when(preMovimientoDetRepository.save(any(PfinPreMovimientoDet.class))).thenReturn(conceptoGuardado);
        
        PfinPreMovimientoDet nuevoConcepto = new PfinPreMovimientoDet();
        nuevoConcepto.setCveConcepto("COMISION");
        nuevoConcepto.setImpConcepto(new BigDecimal("50.00"));
        nuevoConcepto.setCveUsuarioCreacion(usuario);

        // Act
        PfinPreMovimientoDet resultado = preMovimientoService.agregarConcepto(gpoEmpresa, empresa, 1L, nuevoConcepto);

        // Assert
        assertNotNull(resultado);
        assertEquals(gpoEmpresa, resultado.getCveGpoEmpresa());
        assertEquals(empresa, resultado.getCveEmpresa());
        assertEquals(1L, resultado.getIdPreMovimiento());
        verify(preMovimientoDetRepository).save(any(PfinPreMovimientoDet.class));
    }

    @Test
    @DisplayName("agregarConcepto - Debe fallar con pre-movimiento inexistente")
    void agregarConcepto_ConPreMovimientoInexistente_DebeLanzarExcepcion() {
        // Arrange
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 999L))
                .thenReturn(Optional.empty());

        PfinPreMovimientoDet nuevoConcepto = new PfinPreMovimientoDet();
        nuevoConcepto.setCveConcepto("COMISION");
        nuevoConcepto.setImpConcepto(new BigDecimal("50.00"));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.agregarConcepto(gpoEmpresa, empresa, 999L, nuevoConcepto);
        });
        
        assertTrue(exception.getMessage().contains("Pre-movimiento no encontrado"));
    }

    @Test
    @DisplayName("agregarConcepto - Debe validar que el concepto existe")
    void agregarConcepto_ConConceptoInexistente_DebeLanzarExcepcion() {
        // Arrange
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(conceptoRepository.existsByCveGpoEmpresaAndCveEmpresaAndCveConcepto(gpoEmpresa, empresa, "INVALID"))
                .thenReturn(false);

        PfinPreMovimientoDet nuevoConcepto = new PfinPreMovimientoDet();
        nuevoConcepto.setCveConcepto("INVALID");
        nuevoConcepto.setImpConcepto(new BigDecimal("50.00"));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () -> {
            preMovimientoService.agregarConcepto(gpoEmpresa, empresa, 1L, nuevoConcepto);
        });
        
        assertEquals("Concepto no encontrado o inactivo: INVALID", exception.getMessage());
    }

    @Test
    @DisplayName("crearPreMovimientoConFechaSistema - Debe usar fecha del sistema")
    void crearPreMovimientoConFechaSistema_DebeUsarFechaSistema() {
        // Arrange
        LocalDate fechaSistema = LocalDate.now().minusDays(10);
        
        // Configurar mocks para el flujo completo
        when(preMovimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(1L);
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Optional.of(operacionTest));
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaSistema);
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaSistema)).thenReturn(true);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);
        when(operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(gpoEmpresa, empresa, "DEPO"))
                .thenReturn(Arrays.asList());

        PfinPreMovimiento nuevoPreMovimiento = new PfinPreMovimiento();
        nuevoPreMovimiento.setIdCuenta(100L);
        nuevoPreMovimiento.setCveOperacion("DEPO");
        nuevoPreMovimiento.setImpNeto(new BigDecimal("1000.00"));
        nuevoPreMovimiento.setFOperacion(fechaSistema);
        nuevoPreMovimiento.setCveUsuario(usuario);

        // Act
        PfinPreMovimiento resultado = preMovimientoService.crearPreMovimientoConFechaSistema(gpoEmpresa, empresa, nuevoPreMovimiento);

        // Assert
        assertNotNull(resultado);
        assertEquals(fechaSistema, nuevoPreMovimiento.getFOperacion());
        verify(preMovimientoRepository).save(any(PfinPreMovimiento.class));
    }
}