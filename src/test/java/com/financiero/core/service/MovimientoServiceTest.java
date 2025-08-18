package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimientoService - Pruebas unitarias completas")
class MovimientoServiceTest {

    @Mock
    private PfinMovimientoRepository movimientoRepository;

    @Mock
    private PfinMovimientoDetRepository movimientoDetRepository;

    @Mock
    private PfinPreMovimientoRepository preMovimientoRepository;

    @Mock
    private PfinPreMovimientoDetRepository preMovimientoDetRepository;

    @Mock
    private PreMovimientoService preMovimientoService;

    @Mock
    private SaldoService saldoService;

    @Mock
    private CalendarioService calendarioService;

    @InjectMocks
    private MovimientoService movimientoService;

    private PfinPreMovimiento preMovimiento;
    private PfinMovimiento movimiento;
    private String gpoEmpresa;
    private String empresa;
    private String usuario;

    @BeforeEach
    void setUp() {
        gpoEmpresa = "001";
        empresa = "001";
        usuario = "testUser";

        // Configurar mocks comunes con lenient
        lenient().when(movimientoRepository.findNextId(anyString(), anyString())).thenReturn(100L);

        preMovimiento = crearPreMovimientoCompleto();
        movimiento = crearMovimientoCompleto();
    }

    // ============ TESTS DE PROCESAMIENTO ============

    @Test
    @DisplayName("Procesar pre-movimiento - Exitoso con todos los pasos")
    void procesarPreMovimiento_ExitosoCompleto() {
        // Arrange
        PfinPreMovimientoDet concepto = crearPreMovimientoDetalle();
        preMovimiento.setConceptos(Arrays.asList(concepto));
        
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenAnswer(invocation -> {
                    PfinMovimiento mov = invocation.getArgument(0);
                    mov.setIdMovimiento(100L);
                    return mov;
                });

        // Act
        PfinMovimiento resultado = movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals(100L, resultado.getIdMovimiento());
        assertEquals("PV", resultado.getSitMovimiento());
        assertEquals(usuario, resultado.getCveUsuario());
        assertNotNull(resultado.getFhRegistro());
        assertNotNull(resultado.getFhActivacion());
        
        // Verificar secuencia completa
        verify(preMovimientoService).cambiarEstado(gpoEmpresa, empresa, 1L, "PV", usuario);
        verify(movimientoRepository).save(any(PfinMovimiento.class));
        verify(movimientoDetRepository).saveAll(anyList());
        verify(preMovimientoRepository).save(preMovimiento);
        assertEquals(100L, preMovimiento.getIdMovimiento());
    }

    @Test
    @DisplayName("Procesar pre-movimiento - Conceptos no cuadran")
    void procesarPreMovimiento_ConceptosNoCuadran() {
        // Arrange
        preMovimiento.setConceptos(Arrays.asList(crearPreMovimientoDetalle()));
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimiento));
        
        // Simular que no cuadra
        preMovimiento.setImpNeto(BigDecimal.valueOf(2000)); // Diferente del concepto

        // Act & Assert
        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario));
        
        assertTrue(exception.getMessage().contains("conceptos no cuadran"));
    }

    @Test
    void procesarPreMovimiento_ConPreMovimientoValido_DebeCrearMovimiento() {
        // Arrange
        preMovimiento.setConceptos(Arrays.asList(crearPreMovimientoDetalle())); // Agregar conceptos necesarios
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimiento));
        when(preMovimientoService.cambiarEstado(anyString(), anyString(), anyLong(), eq("PV"), anyString()))
                .thenReturn(preMovimiento);
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);
        when(movimientoDetRepository.saveAll(anyList()))
                .thenReturn(new ArrayList<>());
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class)))
                .thenReturn(preMovimiento);

        // Act
        PfinMovimiento resultado = movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario);

        // Assert
        assertNotNull(resultado);
        verify(preMovimientoService).cambiarEstado(gpoEmpresa, empresa, 1L, "PV", usuario);
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    void procesarPreMovimiento_ConPreMovimientoNoEncontrado_DebeLanzarExcepcion() {
        // Arrange
        when(preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CoreFinancieroException.class, () -> 
                movimientoService.procesarPreMovimiento(gpoEmpresa, empresa, 1L, usuario));
    }

    @Test
    void confirmarMovimiento_ConMovimientoValido_DebeActualizarSaldos() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, movimiento.getFLiquidacion()))
                .thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(new ArrayList<>());
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);
        when(preMovimientoService.cambiarEstado(anyString(), anyString(), anyLong(), eq("PR"), anyString()))
                .thenReturn(preMovimiento);

        // Act
        PfinMovimiento resultado = movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 1L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals("PR", resultado.getSitMovimiento());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    void confirmarMovimiento_ConMovimientoEnEstadoInvalido_DebeLanzarExcepcion() {
        // Arrange
        movimiento.setSitMovimiento("PR"); // Ya está confirmado
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));

        // Act & Assert
        assertThrows(CoreFinancieroException.class, () -> 
                movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 1L, usuario));
    }

    @Test
    void reversarMovimiento_ConMovimientoPV_DebeReversar() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);
        when(preMovimientoService.cancelarPreMovimiento(anyString(), anyString(), anyLong(), anyString(), anyString()))
                .thenReturn(preMovimiento);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 1L, usuario, "Test");

        // Assert
        assertNotNull(resultado);
        assertEquals("CA", resultado.getSitMovimiento());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    void reversarMovimiento_ConMovimientoPR_DebeLanzarExcepcion() {
        // Arrange
        movimiento.setSitMovimiento("PR");
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));

        // Act & Assert
        assertThrows(CoreFinancieroException.class, () -> 
                movimientoService.reversarMovimiento(gpoEmpresa, empresa, 1L, usuario, "Test"));
    }

    @Test
    void cancelarMovimientoReal_ConMovimientoPR_DebeCrearReversa() {
        // Arrange
        movimiento.setSitMovimiento("PR");
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(new ArrayList<>());
        when(movimientoDetRepository.saveAll(anyList()))
                .thenReturn(new ArrayList<>());

        // Act
        PfinMovimiento resultado = movimientoService.cancelarMovimientoReal(gpoEmpresa, empresa, 1L, usuario, "Test");

        // Assert
        assertNotNull(resultado);
        assertEquals("PR", resultado.getSitMovimiento());
        assertTrue(resultado.getImpNeto().compareTo(BigDecimal.ZERO) < 0); // Reversa tiene signo opuesto
        verify(movimientoRepository, times(2)).save(any(PfinMovimiento.class));
    }

    @Test
    void obtenerMovimientoPorId_ConIdExistente_DebeRetornarMovimiento() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));

        // Act
        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoPorId(gpoEmpresa, empresa, 1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(movimiento, resultado.get());
    }

    @Test
    void obtenerMovimientoPorId_ConIdNoExistente_DebeRetornarEmpty() {
        // Arrange
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 999L))
                .thenReturn(Optional.empty());

        // Act
        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoPorId(gpoEmpresa, empresa, 999L);

        // Assert
        assertFalse(resultado.isPresent());
    }

    @Test
    void obtenerMovimientoConConceptos_DebeRetornarMovimientoConConceptos() {
        // Arrange
        when(movimientoRepository.findWithConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));

        // Act
        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoConConceptos(gpoEmpresa, empresa, 1L);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(movimiento, resultado.get());
    }

    // ============ TESTS DE CONFIRMACIÓN EXPANDIDOS ============

    @Test
    @DisplayName("Confirmar movimiento - Impacto completo en saldos")
    void confirmarMovimiento_ImpactoCompletoEnSaldos() {
        // Arrange
        movimiento.setSitMovimiento("PV");
        PfinMovimientoDet concepto = crearMovimientoDetalle();
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, movimiento.getFLiquidacion()))
                .thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Arrays.asList(concepto));
        when(saldoService.obtenerSaldoActual(anyString(), anyString(), anyLong(), anyString(), anyString()))
                .thenReturn(BigDecimal.valueOf(1000));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        // Act
        PfinMovimiento resultado = movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 1L, usuario);

        // Assert
        assertEquals("PR", resultado.getSitMovimiento());
        assertNotNull(resultado.getFAplicacion());
        assertNotNull(resultado.getFhActivacion());
        
        // Verificar aplicación de saldos
        verify(saldoService).aplicarMovimiento(anyString(), anyString(), anyLong(), anyString(), anyString(), 
                                             any(BigDecimal.class), eq(1L), eq(usuario));
        verify(movimientoDetRepository).save(concepto);
        verify(preMovimientoService).cambiarEstado(gpoEmpresa, empresa, movimiento.getIdPreMovimiento(), "PR", usuario);
    }

    @Test
    @DisplayName("Confirmar movimiento - Sin pre-movimiento relacionado")
    void confirmarMovimiento_SinPreMovimiento() {
        // Arrange
        movimiento.setSitMovimiento("PV");
        movimiento.setIdPreMovimiento(null);
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, movimiento.getFLiquidacion()))
                .thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(new ArrayList<>());
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        // Act
        PfinMovimiento resultado = movimientoService.confirmarMovimiento(gpoEmpresa, empresa, 1L, usuario);

        // Assert
        assertEquals("PR", resultado.getSitMovimiento());
        
        // Verificar que NO se llama al pre-movimiento service
        verify(preMovimientoService, never()).cambiarEstado(anyString(), anyString(), anyLong(), anyString(), anyString());
    }

    // ============ TESTS DE REVERSA EXPANDIDOS ============

    @Test
    @DisplayName("Reversar movimiento - Con motivo y nota existente")
    void reversarMovimiento_ConMotivoYNotaExistente() {
        // Arrange
        String motivo = "Error de captura";
        movimiento.setSitMovimiento("PV");
        movimiento.setTxNota("Nota original");
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 1L, usuario, motivo);

        // Assert
        assertEquals("CA", resultado.getSitMovimiento());
        assertEquals(usuario, resultado.getCveUsuarioCancela());
        assertTrue(resultado.getTxNota().contains("Nota original"));
        assertTrue(resultado.getTxNota().contains("[REVERSADO: " + motivo + "]"));
    }

    @Test
    @DisplayName("Reversar movimiento - Sin motivo")
    void reversarMovimiento_SinMotivo() {
        // Arrange
        movimiento.setSitMovimiento("PV");
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 1L, usuario, null);

        // Assert
        assertEquals("CA", resultado.getSitMovimiento());
        assertEquals(usuario, resultado.getCveUsuarioCancela());
        // Sin motivo, la nota no debe cambiar mucho
    }

    @Test
    @DisplayName("Reversar movimiento - Sin pre-movimiento relacionado")
    void reversarMovimiento_SinPreMovimiento() {
        // Arrange
        movimiento.setSitMovimiento("PV");
        movimiento.setIdPreMovimiento(null);
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        // Act
        PfinMovimiento resultado = movimientoService.reversarMovimiento(gpoEmpresa, empresa, 1L, usuario, "motivo");

        // Assert
        assertEquals("CA", resultado.getSitMovimiento());
        
        // Verificar que NO se llama al pre-movimiento service
        verify(preMovimientoService, never()).cancelarPreMovimiento(anyString(), anyString(), anyLong(), anyString(), anyString());
    }

    // ============ TESTS DE CANCELACIÓN REAL EXPANDIDOS ============

    @Test
    @DisplayName("Cancelar movimiento real - Proceso completo con múltiples conceptos")
    void cancelarMovimientoReal_ProcesoCompleto() {
        // Arrange
        String motivo = "Solicitud de cliente";
        movimiento.setSitMovimiento("PR");
        
        PfinMovimientoDet concepto1 = crearMovimientoDetalle();
        concepto1.setCveConcepto("PRINC");
        concepto1.setImpConcepto(BigDecimal.valueOf(1000));
        
        PfinMovimientoDet concepto2 = crearMovimientoDetalle();
        concepto2.setCveConcepto("INTE");  
        concepto2.setImpConcepto(BigDecimal.valueOf(50));
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenAnswer(invocation -> {
                    PfinMovimiento mov = invocation.getArgument(0);
                    if (mov.getIdMovimiento() == null) mov.setIdMovimiento(101L);
                    return mov;
                });
        when(movimientoDetRepository.findByMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Arrays.asList(concepto1, concepto2));

        // Act
        PfinMovimiento resultado = movimientoService.cancelarMovimientoReal(gpoEmpresa, empresa, 1L, usuario, motivo);

        // Assert
        assertNotNull(resultado);
        assertEquals(101L, resultado.getIdMovimiento());
        assertEquals("PR", resultado.getSitMovimiento());
        assertTrue(resultado.getImpNeto().compareTo(BigDecimal.ZERO) < 0); // Negativo
        assertTrue(resultado.getTxNota().contains("REVERSA DE MOV 1"));
        assertTrue(resultado.getTxNota().contains(motivo));
        assertEquals("REV-1", resultado.getTxReferencia());
        
        // Verificar que se crearon conceptos de reversa
        ArgumentCaptor<List<PfinMovimientoDet>> conceptosCaptor = ArgumentCaptor.forClass(List.class);
        verify(movimientoDetRepository).saveAll(conceptosCaptor.capture());
        
        List<PfinMovimientoDet> conceptosReversa = conceptosCaptor.getValue();
        assertEquals(2, conceptosReversa.size());
        
        // Verificar signos opuestos
        assertTrue(conceptosReversa.get(0).getImpConcepto().compareTo(BigDecimal.ZERO) < 0);
        assertTrue(conceptosReversa.get(1).getImpConcepto().compareTo(BigDecimal.ZERO) < 0);
        
        // Verificar que original fue marcado como cancelado
        assertEquals("CA", movimiento.getSitMovimiento());
        assertEquals(usuario, movimiento.getCveUsuarioCancela());
    }

    // ============ TESTS DE CONSULTAS ============

    @Test
    @DisplayName("Listar movimientos - Con todos los filtros")
    void listarMovimientos_ConTodosFiltros() {
        // Arrange
        String estado = "PR";
        Long idCuenta = 123L;
        LocalDate fechaInicio = LocalDate.now().minusDays(30);
        LocalDate fechaFin = LocalDate.now();
        Pageable pageable = PageRequest.of(0, 10);
        
        List<PfinMovimiento> movimientos = Arrays.asList(movimiento, crearMovimientoCompleto());
        Page<PfinMovimiento> page = new PageImpl<>(movimientos, pageable, 2);
        
        when(movimientoRepository.findWithFilters(gpoEmpresa, empresa, estado, idCuenta, 
                                                 fechaInicio, fechaFin, pageable))
                .thenReturn(page);

        // Act
        Page<PfinMovimiento> resultado = movimientoService.listarMovimientos(gpoEmpresa, empresa, estado, 
                                                                           idCuenta, fechaInicio, fechaFin, pageable);

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.getContent().size());
        assertEquals(2, resultado.getTotalElements());
        assertEquals(0, resultado.getNumber());
        assertEquals(10, resultado.getSize());
    }

    @Test
    @DisplayName("Obtener movimientos por cuenta - Lista múltiple")
    void obtenerMovimientosPorCuenta_ListaMultiple() {
        // Arrange
        Long idCuenta = 123L;
        PfinMovimiento mov1 = crearMovimientoCompleto();
        mov1.setIdMovimiento(1L);
        PfinMovimiento mov2 = crearMovimientoCompleto();
        mov2.setIdMovimiento(2L);
        PfinMovimiento mov3 = crearMovimientoCompleto();
        mov3.setIdMovimiento(3L);
        
        List<PfinMovimiento> movimientos = Arrays.asList(mov1, mov2, mov3);
        
        when(movimientoRepository.findByCuenta(gpoEmpresa, empresa, idCuenta))
                .thenReturn(movimientos);

        // Act
        List<PfinMovimiento> resultado = movimientoService.obtenerMovimientosPorCuenta(gpoEmpresa, empresa, idCuenta);

        // Assert
        assertNotNull(resultado);
        assertEquals(3, resultado.size());
        assertEquals(1L, resultado.get(0).getIdMovimiento());
        assertEquals(2L, resultado.get(1).getIdMovimiento());
        assertEquals(3L, resultado.get(2).getIdMovimiento());
    }

    @Test
    @DisplayName("Obtener estadísticas por fecha - Datos completos")
    void obtenerEstadisticasPorFecha_DatosCompletos() {
        // Arrange
        LocalDate fechaInicio = LocalDate.now().minusDays(30);
        LocalDate fechaFin = LocalDate.now();
        
        Object[] estadisticasGenerales = {15, BigDecimal.valueOf(75000)};
        
        when(movimientoRepository.getEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin))
                .thenReturn(estadisticasGenerales);
        when(movimientoRepository.countByEstado(gpoEmpresa, empresa, "PV"))
                .thenReturn(5L);
        when(movimientoRepository.countByEstado(gpoEmpresa, empresa, "PR"))
                .thenReturn(10L);
        when(movimientoRepository.sumImportesByEstado(gpoEmpresa, empresa, "PR"))
                .thenReturn(BigDecimal.valueOf(60000));

        // Act
        Object[] resultado = movimientoService.obtenerEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin);

        // Assert
        assertNotNull(resultado);
        assertEquals(4, resultado.length);
        assertEquals(estadisticasGenerales, resultado[0]);
        assertEquals(5L, resultado[1]);
        assertEquals(10L, resultado[2]);
        assertEquals(BigDecimal.valueOf(60000), resultado[3]);
        
        // Verificar todas las consultas
        verify(movimientoRepository).getEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin);
        verify(movimientoRepository).countByEstado(gpoEmpresa, empresa, "PV");
        verify(movimientoRepository).countByEstado(gpoEmpresa, empresa, "PR");
        verify(movimientoRepository).sumImportesByEstado(gpoEmpresa, empresa, "PR");
    }

    // ============ MÉTODOS AUXILIARES EXPANDIDOS ============

    private PfinPreMovimiento crearPreMovimientoCompleto() {
        PfinPreMovimiento pre = new PfinPreMovimiento();
        pre.setCveGpoEmpresa(gpoEmpresa);
        pre.setCveEmpresa(empresa);
        pre.setIdPreMovimiento(1L);
        pre.setSitPreMovimiento("NP");
        pre.setIdCuenta(12345L);
        pre.setIdPrestamo(67890L);
        pre.setCveDivisa("USD");
        pre.setCveOperacion("DEPO");
        pre.setCveMercado("LOC");
        pre.setCveMedio("EFE");
        pre.setImpNeto(BigDecimal.valueOf(1000));
        pre.setFOperacion(LocalDate.now().minusDays(1));
        pre.setFLiquidacion(LocalDate.now());
        pre.setFAplicacion(LocalDate.now().minusDays(1));
        pre.setPrecOperacion(BigDecimal.valueOf(100));
        pre.setTipoCambio(BigDecimal.ONE);
        pre.setIdReferencia(1001L);
        pre.setTxNota("Pre-movimiento de prueba");
        pre.setTxReferencia("TEST-001");
        pre.setIdGrupo(1L);
        pre.setNumPagoAmortizacion(1);
        pre.setConceptos(new ArrayList<>());
        return pre;
    }

    private PfinMovimiento crearMovimientoCompleto() {
        PfinMovimiento mov = new PfinMovimiento();
        mov.setCveGpoEmpresa(gpoEmpresa);
        mov.setCveEmpresa(empresa);
        mov.setIdMovimiento(1L);
        mov.setIdPreMovimiento(1L);
        mov.setIdCuenta(12345L);
        mov.setIdPrestamo(67890L);
        mov.setCveDivisa("USD");
        mov.setCveOperacion("DEPO");
        mov.setCveMercado("LOC");
        mov.setCveMedio("EFE");
        mov.setImpNeto(BigDecimal.valueOf(1000));
        mov.setFOperacion(LocalDate.now().minusDays(1));
        mov.setFLiquidacion(LocalDate.now());
        mov.setFAplicacion(LocalDate.now().minusDays(1));
        mov.setPrecOperacion(BigDecimal.valueOf(100));
        mov.setTipoCambio(BigDecimal.ONE);
        mov.setIdReferencia(1001L);
        mov.setTxNota("Movimiento de prueba");
        mov.setTxReferencia("TEST-001");
        mov.setIdGrupo(1L);
        mov.setSitMovimiento("PV");
        mov.setCveUsuario(usuario);
        mov.setNumPagoAmortizacion(1);
        mov.setFhRegistro(LocalDateTime.now());
        mov.setFhActivacion(LocalDateTime.now());
        return mov;
    }

    private PfinPreMovimientoDet crearPreMovimientoDetalle() {
        PfinPreMovimientoDet detalle = new PfinPreMovimientoDet();
        detalle.setCveGpoEmpresa(gpoEmpresa);
        detalle.setCveEmpresa(empresa);
        detalle.setIdPreMovimiento(1L);
        detalle.setCveConcepto("PRINC");
        detalle.setImpConcepto(BigDecimal.valueOf(1000));
        detalle.setTxNota("Concepto principal");
        detalle.setPorcentaje(BigDecimal.valueOf(100));
        detalle.setImpBaseCalculo(BigDecimal.valueOf(1000));
        return detalle;
    }

    private PfinMovimientoDet crearMovimientoDetalle() {
        PfinMovimientoDet detalle = new PfinMovimientoDet();
        detalle.setCveGpoEmpresa(gpoEmpresa);
        detalle.setCveEmpresa(empresa);
        detalle.setIdMovimiento(1L);
        detalle.setCveConcepto("PRINC");
        detalle.setImpConcepto(BigDecimal.valueOf(1000));
        detalle.setIdCuentaAfectada(12345L);
        detalle.setTxNota("Concepto principal");
        detalle.setPorcentaje(BigDecimal.valueOf(100));
        detalle.setImpBaseCalculo(BigDecimal.valueOf(1000));
        detalle.setCveUsuarioAplicacion(usuario);
        detalle.setFAplicacion(LocalDate.now());
        detalle.setSaldoAnterior(BigDecimal.valueOf(5000));
        detalle.setSaldoNuevo(BigDecimal.valueOf(6000));
        return detalle;
    }
}