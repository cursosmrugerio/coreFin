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

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimientoService - Pruebas de cobertura completas")
class MovimientoServiceSimpleTest {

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

    private String cveGpoEmpresa = "001";
    private String cveEmpresa = "001";
    private String usuario = "testUser";

    @BeforeEach
    void setUp() {
        // Configurar mocks básicos
        lenient().when(movimientoRepository.findNextId(anyString(), anyString())).thenReturn(100L);
    }

    // ============ TESTS BÁSICOS DE PROCESAMIENTO ============

    @Test
    @DisplayName("Procesar pre-movimiento exitoso")
    void procesarPreMovimiento_Exitoso() {
        // Arrange
        PfinPreMovimiento preMovimiento = crearPreMovimiento();
        PfinPreMovimientoDet concepto = crearPreMovimientoDetalle();
        preMovimiento.setConceptos(Arrays.asList(concepto));
        
        when(preMovimientoService.obtenerPreMovimientoConConceptos(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(preMovimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenAnswer(invocation -> {
                    PfinMovimiento mov = invocation.getArgument(0);
                    mov.setIdMovimiento(100L);
                    return mov;
                });

        // Act
        PfinMovimiento resultado = movimientoService.procesarPreMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario);

        // Assert
        assertNotNull(resultado);
        assertEquals(100L, resultado.getIdMovimiento());
        assertEquals("PV", resultado.getSitMovimiento());
        
        verify(preMovimientoService).cambiarEstado(cveGpoEmpresa, cveEmpresa, 1L, "PV", usuario);
        verify(movimientoRepository).save(any(PfinMovimiento.class));
        verify(movimientoDetRepository).saveAll(anyList());
        verify(preMovimientoRepository).save(preMovimiento);
    }

    @Test
    @DisplayName("Procesar pre-movimiento no encontrado")
    void procesarPreMovimiento_NoEncontrado() {
        when(preMovimientoService.obtenerPreMovimientoConConceptos(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.empty());

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario));
    }

    @Test
    @DisplayName("Procesar pre-movimiento con estado incorrecto")
    void procesarPreMovimiento_EstadoIncorrecto() {
        PfinPreMovimiento preMovimiento = crearPreMovimiento();
        preMovimiento.setSitPreMovimiento("PV"); // Estado incorrecto
        preMovimiento.setConceptos(Arrays.asList(crearPreMovimientoDetalle()));
        
        when(preMovimientoService.obtenerPreMovimientoConConceptos(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(preMovimiento));

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario));
    }

    @Test
    @DisplayName("Procesar pre-movimiento sin conceptos")
    void procesarPreMovimiento_SinConceptos() {
        PfinPreMovimiento preMovimiento = crearPreMovimiento();
        preMovimiento.setConceptos(null);
        
        when(preMovimientoService.obtenerPreMovimientoConConceptos(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(preMovimiento));

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.procesarPreMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario));
    }

    // ============ TESTS DE CONFIRMACIÓN ============

    @Test
    @DisplayName("Confirmar movimiento exitoso")
    void confirmarMovimiento_Exitoso() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PV");
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(calendarioService.esDiaHabil(eq(cveGpoEmpresa), eq(cveEmpresa), any(LocalDate.class)))
                .thenReturn(true);
        when(movimientoDetRepository.findByMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(new ArrayList<>());
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        PfinMovimiento resultado = movimientoService.confirmarMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario);

        assertNotNull(resultado);
        assertEquals("PR", resultado.getSitMovimiento());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Confirmar movimiento no encontrado")
    void confirmarMovimiento_NoEncontrado() {
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.empty());

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.confirmarMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario));
    }

    @Test
    @DisplayName("Confirmar movimiento con estado incorrecto")
    void confirmarMovimiento_EstadoIncorrecto() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PR"); // Ya está confirmado
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.confirmarMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario));
    }

    @Test
    @DisplayName("Confirmar movimiento en día no hábil")
    void confirmarMovimiento_DiaNoHabil() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PV");
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(calendarioService.esDiaHabil(eq(cveGpoEmpresa), eq(cveEmpresa), any(LocalDate.class)))
                .thenReturn(false);

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.confirmarMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario));
    }

    // ============ TESTS DE REVERSA ============

    @Test
    @DisplayName("Reversar movimiento exitoso")
    void reversarMovimiento_Exitoso() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PV");
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenReturn(movimiento);

        PfinMovimiento resultado = movimientoService.reversarMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario, "Motivo test");

        assertNotNull(resultado);
        assertEquals("CA", resultado.getSitMovimiento());
        assertEquals(usuario, resultado.getCveUsuarioCancela());
        verify(movimientoRepository).save(any(PfinMovimiento.class));
    }

    @Test
    @DisplayName("Reversar movimiento con estado incorrecto")
    void reversarMovimiento_EstadoIncorrecto() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PR"); // Estado incorrecto para reversa
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.reversarMovimiento(cveGpoEmpresa, cveEmpresa, 1L, usuario, "motivo"));
    }

    // ============ TESTS DE CANCELACIÓN ============

    @Test
    @DisplayName("Cancelar movimiento real exitoso")
    void cancelarMovimientoReal_Exitoso() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PR");
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));
        when(movimientoRepository.save(any(PfinMovimiento.class)))
                .thenAnswer(invocation -> {
                    PfinMovimiento mov = invocation.getArgument(0);
                    if (mov.getIdMovimiento() == null) mov.setIdMovimiento(101L);
                    return mov;
                });
        when(movimientoDetRepository.findByMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(new ArrayList<>());

        PfinMovimiento resultado = movimientoService.cancelarMovimientoReal(cveGpoEmpresa, cveEmpresa, 1L, usuario, "Motivo test");

        assertNotNull(resultado);
        assertEquals(100L, resultado.getIdMovimiento()); // findNextId retorna 100L
        verify(movimientoRepository, times(2)).save(any(PfinMovimiento.class)); // Reversa + original
    }

    @Test
    @DisplayName("Cancelar movimiento con estado incorrecto")
    void cancelarMovimientoReal_EstadoIncorrecto() {
        PfinMovimiento movimiento = crearMovimiento();
        movimiento.setSitMovimiento("PV"); // Estado incorrecto
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));

        assertThrows(CoreFinancieroException.class, () ->
                movimientoService.cancelarMovimientoReal(cveGpoEmpresa, cveEmpresa, 1L, usuario, "motivo"));
    }

    // ============ TESTS DE CONSULTA ============

    @Test
    @DisplayName("Obtener movimiento por ID existente")
    void obtenerMovimientoPorId_Existente() {
        PfinMovimiento movimiento = crearMovimiento();
        
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));

        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoPorId(cveGpoEmpresa, cveEmpresa, 1L);

        assertTrue(resultado.isPresent());
        assertEquals(movimiento.getIdMovimiento(), resultado.get().getIdMovimiento());
    }

    @Test
    @DisplayName("Obtener movimiento por ID no encontrado")
    void obtenerMovimientoPorId_NoEncontrado() {
        when(movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.empty());

        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoPorId(cveGpoEmpresa, cveEmpresa, 1L);

        assertFalse(resultado.isPresent());
    }

    @Test
    @DisplayName("Obtener movimiento con conceptos")
    void obtenerMovimientoConConceptos() {
        PfinMovimiento movimiento = crearMovimiento();
        
        when(movimientoRepository.findWithConceptos(cveGpoEmpresa, cveEmpresa, 1L))
                .thenReturn(Optional.of(movimiento));

        Optional<PfinMovimiento> resultado = movimientoService.obtenerMovimientoConConceptos(cveGpoEmpresa, cveEmpresa, 1L);

        assertTrue(resultado.isPresent());
        assertEquals(movimiento.getIdMovimiento(), resultado.get().getIdMovimiento());
    }

    @Test
    @DisplayName("Listar movimientos con filtros")
    void listarMovimientos() {
        List<PfinMovimiento> movimientos = Arrays.asList(crearMovimiento());
        Page<PfinMovimiento> page = new PageImpl<>(movimientos);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(movimientoRepository.findWithFilters(eq(cveGpoEmpresa), eq(cveEmpresa), 
                anyString(), anyLong(), any(LocalDate.class), any(LocalDate.class), eq(pageable)))
                .thenReturn(page);

        Page<PfinMovimiento> resultado = movimientoService.listarMovimientos(cveGpoEmpresa, cveEmpresa, "PR", 
                123L, LocalDate.now().minusDays(30), LocalDate.now(), pageable);

        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
    }

    @Test
    @DisplayName("Obtener movimientos por cuenta")
    void obtenerMovimientosPorCuenta() {
        List<PfinMovimiento> movimientos = Arrays.asList(crearMovimiento());
        
        when(movimientoRepository.findByCuenta(cveGpoEmpresa, cveEmpresa, 123L))
                .thenReturn(movimientos);

        List<PfinMovimiento> resultado = movimientoService.obtenerMovimientosPorCuenta(cveGpoEmpresa, cveEmpresa, 123L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("Obtener estadísticas por fecha")
    void obtenerEstadisticasPorFecha() {
        Object[] estadisticas = {10, BigDecimal.valueOf(50000)};
        LocalDate fechaInicio = LocalDate.now().minusDays(30);
        LocalDate fechaFin = LocalDate.now();
        
        when(movimientoRepository.getEstadisticasPorFecha(cveGpoEmpresa, cveEmpresa, fechaInicio, fechaFin))
                .thenReturn(estadisticas);
        when(movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PV"))
                .thenReturn(5L);
        when(movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PR"))
                .thenReturn(8L);
        when(movimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "PR"))
                .thenReturn(BigDecimal.valueOf(40000));

        Object[] resultado = movimientoService.obtenerEstadisticasPorFecha(cveGpoEmpresa, cveEmpresa, fechaInicio, fechaFin);

        assertNotNull(resultado);
        assertEquals(4, resultado.length);
        assertEquals(estadisticas, resultado[0]);
        assertEquals(5L, resultado[1]);
        assertEquals(8L, resultado[2]);
        assertEquals(BigDecimal.valueOf(40000), resultado[3]);
    }

    // ============ MÉTODOS AUXILIARES ============

    private PfinPreMovimiento crearPreMovimiento() {
        PfinPreMovimiento preMovimiento = new PfinPreMovimiento();
        preMovimiento.setCveGpoEmpresa(cveGpoEmpresa);
        preMovimiento.setCveEmpresa(cveEmpresa);
        preMovimiento.setIdPreMovimiento(1L);
        preMovimiento.setSitPreMovimiento("NP");
        preMovimiento.setIdCuenta(12345L);
        preMovimiento.setCveDivisa("USD");
        preMovimiento.setCveOperacion("DEPO");
        preMovimiento.setImpNeto(BigDecimal.valueOf(1000));
        preMovimiento.setFOperacion(LocalDate.now().minusDays(1));
        preMovimiento.setFLiquidacion(LocalDate.now());
        preMovimiento.setConceptos(new ArrayList<>());
        return preMovimiento;
    }

    private PfinPreMovimientoDet crearPreMovimientoDetalle() {
        PfinPreMovimientoDet detalle = new PfinPreMovimientoDet();
        detalle.setCveGpoEmpresa(cveGpoEmpresa);
        detalle.setCveEmpresa(cveEmpresa);
        detalle.setIdPreMovimiento(1L);
        detalle.setCveConcepto("PRINC");
        detalle.setImpConcepto(BigDecimal.valueOf(1000));
        return detalle;
    }

    private PfinMovimiento crearMovimiento() {
        PfinMovimiento movimiento = new PfinMovimiento();
        movimiento.setCveGpoEmpresa(cveGpoEmpresa);
        movimiento.setCveEmpresa(cveEmpresa);
        movimiento.setIdMovimiento(1L);
        movimiento.setIdPreMovimiento(1L);
        movimiento.setIdCuenta(12345L);
        movimiento.setCveDivisa("USD");
        movimiento.setCveOperacion("DEPO");
        movimiento.setImpNeto(BigDecimal.valueOf(1000));
        movimiento.setFOperacion(LocalDate.now().minusDays(1));
        movimiento.setFLiquidacion(LocalDate.now());
        movimiento.setSitMovimiento("PV");
        movimiento.setCveUsuario(usuario);
        movimiento.setFhRegistro(LocalDateTime.now());
        movimiento.setFhActivacion(LocalDateTime.now());
        return movimiento;
    }
}