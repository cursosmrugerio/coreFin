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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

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
@DisplayName("MovimientoService - Comprehensive Tests")
class MovimientoServiceComprehensiveTest {

    @InjectMocks
    private MovimientoService movimientoService;

    @Mock private PfinMovimientoRepository movimientoRepository;
    @Mock private PfinMovimientoDetRepository movimientoDetRepository;
    @Mock private PfinPreMovimientoRepository preMovimientoRepository;
    @Mock private PfinPreMovimientoDetRepository preMovimientoDetRepository;
    @Mock private PreMovimientoService preMovimientoService;
    @Mock private SaldoService saldoService;
    @Mock private CalendarioService calendarioService;

    private String gpoEmpresa = "01";
    private String empresa = "001";
    private String usuario = "TEST_USER";
    private LocalDate fechaTest = LocalDate.of(2024, 1, 15);
    
    private PfinPreMovimiento preMovimientoTest;
    private PfinMovimiento movimientoTest;
    private PfinPreMovimientoDet preMovimientoDetTest;
    private PfinMovimientoDet movimientoDetTest;

    @BeforeEach
    void setUp() {
        // PreMovimiento con conceptos para testing
        preMovimientoTest = new PfinPreMovimiento();
        preMovimientoTest.setCveGpoEmpresa(gpoEmpresa);
        preMovimientoTest.setCveEmpresa(empresa);
        preMovimientoTest.setIdPreMovimiento(1L);
        preMovimientoTest.setIdCuenta(1000L);
        preMovimientoTest.setCveOperacion("DEPOSITO");
        preMovimientoTest.setCveDivisa("MXN");
        preMovimientoTest.setImpNeto(BigDecimal.valueOf(1000));
        preMovimientoTest.setFOperacion(fechaTest);
        preMovimientoTest.setFLiquidacion(fechaTest);
        preMovimientoTest.setSitPreMovimiento("NP");
        preMovimientoTest.setCveUsuario(usuario);

        // Concepto del pre-movimiento
        preMovimientoDetTest = new PfinPreMovimientoDet();
        preMovimientoDetTest.setCveGpoEmpresa(gpoEmpresa);
        preMovimientoDetTest.setCveEmpresa(empresa);
        preMovimientoDetTest.setIdPreMovimiento(1L);
        preMovimientoDetTest.setCveConcepto("CAPITAL");
        preMovimientoDetTest.setImpConcepto(BigDecimal.valueOf(1000));
        preMovimientoTest.setConceptos(Arrays.asList(preMovimientoDetTest));

        // Movimiento para testing
        movimientoTest = new PfinMovimiento();
        movimientoTest.setCveGpoEmpresa(gpoEmpresa);
        movimientoTest.setCveEmpresa(empresa);
        movimientoTest.setIdMovimiento(100L);
        movimientoTest.setIdPreMovimiento(1L);
        movimientoTest.setIdCuenta(1000L);
        movimientoTest.setCveDivisa("MXN");
        movimientoTest.setCveOperacion("DEPOSITO");
        movimientoTest.setImpNeto(BigDecimal.valueOf(1000));
        movimientoTest.setFOperacion(fechaTest);
        movimientoTest.setFLiquidacion(fechaTest);
        movimientoTest.setSitMovimiento("PV");
        movimientoTest.setCveUsuario(usuario);

        // Concepto del movimiento
        movimientoDetTest = new PfinMovimientoDet();
        movimientoDetTest.setCveGpoEmpresa(gpoEmpresa);
        movimientoDetTest.setCveEmpresa(empresa);
        movimientoDetTest.setIdMovimiento(100L);
        movimientoDetTest.setCveConcepto("CAPITAL");
        movimientoDetTest.setImpConcepto(BigDecimal.valueOf(1000));
        movimientoDetTest.setIdCuentaAfectada(1000L);
    }

    @Test
    @DisplayName("Debe procesar pre-movimiento exitosamente")
    void procesarPreMovimiento_ConPreMovimientoValido_DebeCrearMovimiento() {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(preMovimientoService.cambiarEstado(gpoEmpresa, empresa, 1L, "PV", usuario))
                .thenReturn(preMovimientoTest);
        when(movimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(100L);
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals(100L, resultado.getIdMovimiento());
        assertEquals("PV", resultado.getSitMovimiento());
        verify(preMovimientoService).cambiarEstado(gpoEmpresa, empresa, 1L, "PV", usuario);
        verify(movimientoRepository).save(any(PfinMovimiento.class));
        verify(movimientoDetRepository).saveAll(anyList());
        verify(preMovimientoRepository).save(any(PfinPreMovimiento.class));
    }

    @Test
    @DisplayName("Debe fallar al procesar pre-movimiento no encontrado")
    void procesarPreMovimiento_PreMovimientoNoEncontrado_DebeFallar() {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario));
        
        assertEquals("Pre-movimiento no encontrado: 1", exception.getMessage());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe fallar al procesar pre-movimiento sin conceptos")
    void procesarPreMovimiento_SinConceptos_DebeFallar() {
        // Arrange
        preMovimientoTest.setConceptos(Arrays.asList());
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario));
        
        assertEquals("El pre-movimiento debe tener conceptos para procesarse", exception.getMessage());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe fallar al procesar pre-movimiento en estado incorrecto")
    void procesarPreMovimiento_EstadoIncorrecto_DebeFallar() {
        // Arrange
        preMovimientoTest.setSitPreMovimiento("PR"); // Ya procesado
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario));
        
        assertEquals("El pre-movimiento debe estar en estado NP para procesarse", exception.getMessage());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe confirmar movimiento exitosamente")
    void confirmarMovimiento_ConMovimientoValido_DebeConfirmarExitosamente() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Arrays.asList(movimientoDetTest));
        when(saldoService.obtenerSaldoActual(anyString(), anyString(), anyLong(), anyString(), anyString()))
                .thenReturn(BigDecimal.valueOf(5000));
        when(preMovimientoService.cambiarEstado(gpoEmpresa, empresa, 1L, "PR", usuario))
                .thenReturn(preMovimientoTest);
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 100L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals("PR", resultado.getSitMovimiento());
        assertNotNull(resultado.getFAplicacion());
        assertNotNull(resultado.getFhActivacion());
        verify(saldoService).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), anyString(), 
                any(BigDecimal.class), eq(100L), eq(usuario));
        verify(preMovimientoService).cambiarEstado(gpoEmpresa, empresa, 1L, "PR", usuario);
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Debe fallar al confirmar movimiento no encontrado")
    void confirmarMovimiento_MovimientoNoEncontrado_DebeFallar() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.empty());

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 100L, usuario));
        
        assertEquals("Movimiento no encontrado: 100", exception.getMessage());
        verify(saldoService, never()).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), 
                anyString(), any(BigDecimal.class), anyLong(), anyString());
    }

    @Test
    @DisplayName("Debe fallar al confirmar movimiento en estado incorrecto")
    void confirmarMovimiento_EstadoIncorrecto_DebeFallar() {
        // Arrange
        movimientoTest.setSitMovimiento("CA"); // Cancelado, no se puede confirmar
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 100L, usuario));
        
        assertTrue(exception.getMessage().contains("No se puede confirmar el movimiento en estado"));
        verify(saldoService, never()).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), 
                anyString(), any(BigDecimal.class), anyLong(), anyString());
    }

    @Test
    @DisplayName("Debe fallar al confirmar movimiento con fecha de liquidación no hábil")
    void confirmarMovimiento_FechaNoHabil_DebeFallar() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(false);

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 100L, usuario));
        
        assertTrue(exception.getMessage().contains("La fecha de liquidación debe ser un día hábil"));
        verify(saldoService, never()).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), 
                anyString(), any(BigDecimal.class), anyLong(), anyString());
    }

    @Test
    @DisplayName("Debe reversar movimiento exitosamente")
    void reversarMovimiento_ConMovimientoValido_DebeReversarExitosamente() {
        // Arrange
        String motivo = "Error en la operación";
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(preMovimientoService.cancelarPreMovimiento(gpoEmpresa, empresa, 1L, usuario, motivo))
                .thenReturn(preMovimientoTest);
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 100L, usuario, motivo);

        // Assert
        assertNotNull(resultado);
        assertEquals("CA", resultado.getSitMovimiento());
        assertEquals(usuario, resultado.getCveUsuarioCancela());
        assertTrue(resultado.getTxNota().contains(motivo));
        verify(preMovimientoService).cancelarPreMovimiento(gpoEmpresa, empresa, 1L, usuario, motivo);
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Debe fallar al reversar movimiento que no es procesado virtual")
    void reversarMovimiento_MovimientoNoVirtual_DebeFallar() {
        // Arrange
        movimientoTest.setSitMovimiento("PR"); // Procesado real, no se puede reversar
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.reversarMovimiento(gpoEmpresa, empresa, 100L, usuario, "Motivo"));
        
        assertEquals("Solo se pueden reversar movimientos procesados virtuales", exception.getMessage());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe cancelar movimiento real exitosamente")
    void cancelarMovimientoReal_ConMovimientoValido_DebeCancelarConReversa() {
        // Arrange
        String motivo = "Cancelación por cliente";
        movimientoTest.setSitMovimiento("PR"); // Procesado real
        
        PfinMovimiento movimientoReversa = new PfinMovimiento();
        movimientoReversa.setIdMovimiento(200L);
        movimientoReversa.setImpNeto(BigDecimal.valueOf(-1000)); // Importe negativo
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(movimientoRepository.findNextId(gpoEmpresa, empresa)).thenReturn(200L);
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimientoReversa, movimientoTest);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Arrays.asList(movimientoDetTest));
        when(saldoService.obtenerSaldoActual(anyString(), anyString(), anyLong(), anyString(), anyString()))
                .thenReturn(BigDecimal.valueOf(5000));

        // Act
        PfinMovimiento resultado = movimientoService.cancelarMovimientoReal(gpoEmpresa, empresa, 100L, usuario, motivo);

        // Assert
        assertNotNull(resultado);
        assertEquals(200L, resultado.getIdMovimiento());
        assertEquals(BigDecimal.valueOf(-1000), resultado.getImpNeto());
        verify(movimientoDetRepository).saveAll(anyList());
        verify(saldoService).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), anyString(), 
                any(BigDecimal.class), eq(200L), eq(usuario));
        verify(movimientoRepository, times(2)).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Debe fallar al cancelar movimiento que no es procesado real")
    void cancelarMovimientoReal_MovimientoNoReal_DebeFallar() {
        // Arrange
        movimientoTest.setSitMovimiento("PV"); // Procesado virtual, no real
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.cancelarMovimientoReal(gpoEmpresa, empresa, 100L, usuario, "Motivo"));
        
        assertEquals("Solo se pueden cancelar movimientos procesados reales", exception.getMessage());
    }

    @Test
    @DisplayName("Debe obtener movimiento por ID exitosamente")
    void obtenerMovimientoPorId_Existente_DebeRetornar() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));

        // Act
        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoPorId(gpoEmpresa, empresa, 100L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(movimientoTest, resultado.get());
        verify(movimientoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L);
    }

    @Test
    @DisplayName("Debe obtener movimiento con conceptos exitosamente")
    void obtenerMovimientoConConceptos_Existente_DebeRetornar() {
        // Arrange
        when(movimientoRepository.findWithConceptos(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));

        // Act
        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoConConceptos(gpoEmpresa, empresa, 100L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(movimientoTest, resultado.get());
        verify(movimientoRepository).findWithConceptos(gpoEmpresa, empresa, 100L);
    }

    @Test
    @DisplayName("Debe listar movimientos con filtros exitosamente")
    void listarMovimientos_ConFiltros_DebeRetornarPagina() {
        // Arrange
        List<PfinMovimiento> movimientos = Arrays.asList(movimientoTest);
        Page<PfinMovimiento> page = new PageImpl<>(movimientos);
        var pageable = PageRequest.of(0, 10);
        
        when(movimientoRepository.findWithFilters(gpoEmpresa, empresa, "PV", 1000L, 
                fechaTest, fechaTest.plusDays(7), pageable)).thenReturn(page);

        // Act
        Page<PfinMovimiento> resultado = movimientoService.listarMovimientos(
                gpoEmpresa, empresa, "PV", 1000L, fechaTest, fechaTest.plusDays(7), pageable);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
        assertEquals(movimientoTest, resultado.getContent().get(0));
        verify(movimientoRepository).findWithFilters(gpoEmpresa, empresa, "PV", 1000L, 
                fechaTest, fechaTest.plusDays(7), pageable);
    }

    @Test
    @DisplayName("Debe obtener movimientos por cuenta exitosamente")
    void obtenerMovimientosPorCuenta_ConCuentaValida_DebeRetornarLista() {
        // Arrange
        List<PfinMovimiento> movimientos = Arrays.asList(movimientoTest);
        when(movimientoRepository.findByCuenta(gpoEmpresa, empresa, 1000L)).thenReturn(movimientos);

        // Act
        List<PfinMovimiento> resultado = movimientoService.obtenerMovimientosPorCuenta(gpoEmpresa, empresa, 1000L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(movimientoTest, resultado.get(0));
        verify(movimientoRepository).findByCuenta(gpoEmpresa, empresa, 1000L);
    }

    @Test
    @DisplayName("Debe obtener estadísticas por fecha exitosamente")
    void obtenerEstadisticasPorFecha_ConFechas_DebeRetornarEstadisticas() {
        // Arrange
        LocalDate fechaInicio = fechaTest;
        LocalDate fechaFin = fechaTest.plusDays(7);
        Object[] estadisticasBase = {BigDecimal.valueOf(75000), 20L, BigDecimal.valueOf(30000)};
        
        when(movimientoRepository.getEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin))
                .thenReturn(estadisticasBase);
        when(movimientoRepository.countByEstado(gpoEmpresa, empresa, "PV")).thenReturn(8L);
        when(movimientoRepository.countByEstado(gpoEmpresa, empresa, "PR")).thenReturn(12L);
        when(movimientoRepository.sumImportesByEstado(gpoEmpresa, empresa, "PR"))
                .thenReturn(BigDecimal.valueOf(45000));

        // Act
        Object[] resultado = movimientoService.obtenerEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin);

        // Assert
        assertNotNull(resultado);
        assertEquals(4, resultado.length);
        assertEquals(estadisticasBase, resultado[0]);
        assertEquals(8L, resultado[1]);
        assertEquals(12L, resultado[2]);
        assertEquals(BigDecimal.valueOf(45000), resultado[3]);
        
        verify(movimientoRepository).getEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin);
        verify(movimientoRepository).countByEstado(gpoEmpresa, empresa, "PV");
        verify(movimientoRepository).countByEstado(gpoEmpresa, empresa, "PR");
        verify(movimientoRepository).sumImportesByEstado(gpoEmpresa, empresa, "PR");
    }

    @Test
    @DisplayName("Debe aplicar impacto en saldos correctamente")
    void confirmarMovimiento_ConConceptos_DebeAplicarImpactoEnSaldos() {
        // Arrange
        PfinMovimientoDet concepto1 = new PfinMovimientoDet();
        concepto1.setCveGpoEmpresa(gpoEmpresa);
        concepto1.setCveEmpresa(empresa);
        concepto1.setIdMovimiento(100L);
        concepto1.setCveConcepto("CAPITAL");
        concepto1.setImpConcepto(BigDecimal.valueOf(800));
        concepto1.setIdCuentaAfectada(1000L);

        PfinMovimientoDet concepto2 = new PfinMovimientoDet();
        concepto2.setCveGpoEmpresa(gpoEmpresa);
        concepto2.setCveEmpresa(empresa);
        concepto2.setIdMovimiento(100L);
        concepto2.setCveConcepto("COMISION");
        concepto2.setImpConcepto(BigDecimal.valueOf(200));
        concepto2.setIdCuentaAfectada(1000L);

        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Arrays.asList(concepto1, concepto2));
        when(saldoService.obtenerSaldoActual(anyString(), anyString(), anyLong(), anyString(), anyString()))
                .thenReturn(BigDecimal.valueOf(5000), BigDecimal.valueOf(3000));
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 100L, usuario);

        // Assert
        assertNotNull(resultado);
        verify(saldoService, times(2)).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), 
                anyString(), any(BigDecimal.class), eq(100L), eq(usuario));
        verify(movimientoDetRepository, times(2)).save(any(PfinMovimientoDet.class));
    }

    @Test
    @DisplayName("Debe confirmar movimiento sin pre-movimiento relacionado")
    void confirmarMovimiento_SinPreMovimientoRelacionado_DebeConfirmarSinActualizarPre() {
        // Arrange
        movimientoTest.setIdPreMovimiento(null); // Sin pre-movimiento relacionado
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Arrays.asList(movimientoDetTest));
        // when(saldoService.obtenerSaldoActual(anyString(), anyString(), anyLong(), anyString(), anyString()))
        //         .thenReturn(BigDecimal.valueOf(5000)); // Mock innecesario
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 100L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals("PR", resultado.getSitMovimiento());
        verify(preMovimientoService, never()).cambiarEstado(anyString(), anyString(), anyLong(), anyString(), anyString());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Debe reversar movimiento sin pre-movimiento relacionado")
    void reversarMovimiento_SinPreMovimientoRelacionado_DebeReversarSinActualizarPre() {
        // Arrange
        movimientoTest.setIdPreMovimiento(null); // Sin pre-movimiento relacionado
        String motivo = "Error en la operación";
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 100L, usuario, motivo);

        // Assert
        assertNotNull(resultado);
        assertEquals("CA", resultado.getSitMovimiento());
        verify(preMovimientoService, never()).cancelarPreMovimiento(anyString(), anyString(), anyLong(), anyString(), anyString());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Debe reversar movimiento sin motivo")
    void reversarMovimiento_SinMotivo_DebeReversarSinAgregarMotivo() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 100L))
                .thenReturn(Optional.of(movimientoTest));
        when(preMovimientoService.cancelarPreMovimiento(gpoEmpresa, empresa, 1L, usuario, null))
                .thenReturn(preMovimientoTest);
        when(movimientoRepository.save(any(PfinMovimiento.class))).thenReturn(movimientoTest);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 100L, usuario, null);

        // Assert
        assertNotNull(resultado);
        assertEquals("CA", resultado.getSitMovimiento());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }
}