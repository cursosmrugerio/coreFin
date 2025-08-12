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
@DisplayName("PreMovimientoService - Comprehensive Tests")
class PreMovimientoServiceComprehensiveTest {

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

    private String gpoEmpresa = "01";
    private String empresa = "001";
    private String usuario = "TEST_USER";
    private LocalDate fechaTest = LocalDate.of(2024, 1, 15);
    private PfinPreMovimiento preMovimientoTest;
    private PfinCatOperacion operacionTest;

    @BeforeEach
    void setUp() {
        preMovimientoTest = new PfinPreMovimiento();
        preMovimientoTest.setCveGpoEmpresa(gpoEmpresa);
        preMovimientoTest.setCveEmpresa(empresa);
        preMovimientoTest.setIdPreMovimiento(1L);
        preMovimientoTest.setIdCuenta(1000L);
        preMovimientoTest.setCveOperacion("DEPOSITO");
        preMovimientoTest.setImpNeto(BigDecimal.valueOf(1000));
        preMovimientoTest.setFOperacion(fechaTest);
        preMovimientoTest.setCveUsuario(usuario);
        preMovimientoTest.setSitPreMovimiento("NP");
        preMovimientoTest.setTxReferencia("REF-001");
        
        operacionTest = new PfinCatOperacion();
        operacionTest.setCveGpoEmpresa(gpoEmpresa);
        operacionTest.setCveEmpresa(empresa);
        operacionTest.setCveOperacion("DEPOSITO");
        operacionTest.setBActivo("S");
    }

    @Test
    @DisplayName("Debe obtener pre-movimiento por ID exitosamente")
    void obtenerPreMovimientoPorId_Existente_DebeRetornar() {
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));

        Optional<PfinPreMovimiento> resultado = preMovimientoService.obtenerPreMovimientoPorId(gpoEmpresa, empresa, 1L);

        assertTrue(resultado.isPresent());
        assertEquals(preMovimientoTest, resultado.get());
        verify(preMovimientoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L);
    }

    @Test
    @DisplayName("Debe obtener pre-movimiento con conceptos exitosamente")
    void obtenerPreMovimientoConConceptos_Existente_DebeRetornar() {
        when(preMovimientoRepository.findWithConceptos(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));

        Optional<PfinPreMovimiento> resultado = preMovimientoService.obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, 1L);

        assertTrue(resultado.isPresent());
        assertEquals(preMovimientoTest, resultado.get());
        verify(preMovimientoRepository).findWithConceptos(gpoEmpresa, empresa, 1L);
    }

    @Test
    @DisplayName("Debe listar pre-movimientos con filtros")
    void listarPreMovimientos_ConFiltros_DebeRetornarPagina() {
        List<PfinPreMovimiento> preMovimientos = Arrays.asList(preMovimientoTest);
        Page<PfinPreMovimiento> page = new PageImpl<>(preMovimientos);
        var pageable = PageRequest.of(0, 10);
        
        when(preMovimientoRepository.findWithFilters(gpoEmpresa, empresa, "NP", 1000L, 
                fechaTest, fechaTest.plusDays(7), pageable)).thenReturn(page);

        Page<PfinPreMovimiento> resultado = preMovimientoService.listarPreMovimientos(
                gpoEmpresa, empresa, "NP", 1000L, fechaTest, fechaTest.plusDays(7), pageable);

        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
        assertEquals(preMovimientoTest, resultado.getContent().get(0));
        verify(preMovimientoRepository).findWithFilters(gpoEmpresa, empresa, "NP", 1000L, 
                fechaTest, fechaTest.plusDays(7), pageable);
    }

    @Test
    @DisplayName("Debe obtener pendientes de procesamiento")
    void obtenerPendientesDeProcesamientos_ConPendientes_DebeRetornarLista() {
        List<PfinPreMovimiento> pendientes = Arrays.asList(preMovimientoTest);
        when(preMovimientoRepository.findNoProcesados(gpoEmpresa, empresa)).thenReturn(pendientes);

        List<PfinPreMovimiento> resultado = preMovimientoService.obtenerPendientesDeProcesamientos(gpoEmpresa, empresa);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(preMovimientoTest, resultado.get(0));
        verify(preMovimientoRepository).findNoProcesados(gpoEmpresa, empresa);
    }

    @Test
    @DisplayName("Debe validar consistencia de conceptos - conceptos cuadran")
    void validarConsistenciaConceptos_ConceptosCuadran_DebeRetornarTrue() {
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(preMovimientoDetRepository.sumImportesByPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(preMovimientoTest.getImpNeto());

        boolean resultado = preMovimientoService.validarConsistenciaConceptos(gpoEmpresa, empresa, 1L);

        assertTrue(resultado);
        verify(preMovimientoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L);
        verify(preMovimientoDetRepository).sumImportesByPreMovimiento(gpoEmpresa, empresa, 1L);
    }

    @Test
    @DisplayName("Debe validar inconsistencia de conceptos - conceptos no cuadran")
    void validarConsistenciaConceptos_ConceptosNoCuadran_DebeRetornarFalse() {
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(preMovimientoDetRepository.sumImportesByPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(BigDecimal.valueOf(999)); // Diferente al importe neto

        boolean resultado = preMovimientoService.validarConsistenciaConceptos(gpoEmpresa, empresa, 1L);

        assertFalse(resultado);
        verify(preMovimientoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L);
        verify(preMovimientoDetRepository).sumImportesByPreMovimiento(gpoEmpresa, empresa, 1L);
    }

    @Test
    @DisplayName("Debe obtener estadísticas por fecha")
    void obtenerEstadisticasPorFecha_ConFechas_DebeRetornarEstadisticas() {
        LocalDate fechaInicio = fechaTest;
        LocalDate fechaFin = fechaTest.plusDays(7);
        Object[] estadisticasBase = {BigDecimal.valueOf(50000), 15L, BigDecimal.valueOf(25000)};
        
        when(preMovimientoRepository.getEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin))
                .thenReturn(estadisticasBase);
        when(preMovimientoRepository.countByEstado(gpoEmpresa, empresa, "NP")).thenReturn(5L);
        when(preMovimientoRepository.countByEstado(gpoEmpresa, empresa, "PV")).thenReturn(3L);
        when(preMovimientoRepository.sumImportesByEstado(gpoEmpresa, empresa, "NP"))
                .thenReturn(BigDecimal.valueOf(10000));

        Object[] resultado = preMovimientoService.obtenerEstadisticasPorFecha(gpoEmpresa, empresa, fechaInicio, fechaFin);

        assertNotNull(resultado);
        assertEquals(4, resultado.length);
        assertEquals(estadisticasBase, resultado[0]);
        assertEquals(5L, resultado[1]);
        assertEquals(3L, resultado[2]);
        assertEquals(BigDecimal.valueOf(10000), resultado[3]);
    }

    @Test
    @DisplayName("Debe actualizar pre-movimiento exitosamente")
    void actualizarPreMovimiento_ConDatosValidos_DebeActualizarExitosamente() {
        PfinPreMovimiento preMovimientoActualizado = new PfinPreMovimiento();
        preMovimientoActualizado.setImpNeto(BigDecimal.valueOf(2000));
        preMovimientoActualizado.setTxNota("Nueva nota");
        preMovimientoActualizado.setTxReferencia("REF-002");
        preMovimientoActualizado.setFLiquidacion(fechaTest.plusDays(1));
        
        preMovimientoTest.setSitPreMovimiento("NP"); // Estado modificable
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);

        PfinPreMovimiento resultado = preMovimientoService.actualizarPreMovimiento(
                gpoEmpresa, empresa, 1L, preMovimientoActualizado);

        assertNotNull(resultado);
        verify(preMovimientoRepository).save(preMovimientoTest);
        assertEquals(BigDecimal.valueOf(2000), preMovimientoTest.getImpNeto());
        assertEquals("Nueva nota", preMovimientoTest.getTxNota());
        assertEquals("REF-002", preMovimientoTest.getTxReferencia());
    }

    @Test
    @DisplayName("Debe fallar al actualizar pre-movimiento no encontrado")
    void actualizarPreMovimiento_NoEncontrado_DebeFallar() {
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.empty());

        CoreFinancieroException exception = assertThrows(CoreFinancieroException.class, () ->
                preMovimientoService.actualizarPreMovimiento(gpoEmpresa, empresa, 1L, preMovimientoTest));
        
        assertEquals("Pre-movimiento no encontrado: 1", exception.getMessage());
        verify(preMovimientoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L);
        verify(preMovimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe cancelar pre-movimiento con motivo")
    void cancelarPreMovimiento_ConMotivo_DebeCancelarConMotivo() {
        String motivo = "Cancelado por el cliente";
        preMovimientoTest.setSitPreMovimiento("NP");
        
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(gpoEmpresa, empresa, 1L))
                .thenReturn(Optional.of(preMovimientoTest));
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimientoTest);

        PfinPreMovimiento resultado = preMovimientoService.cancelarPreMovimiento(
                gpoEmpresa, empresa, 1L, usuario, motivo);

        assertNotNull(resultado);
        assertEquals("CA", resultado.getSitPreMovimiento());
        assertTrue(resultado.getTxNota().contains(motivo));
        verify(preMovimientoRepository, atLeast(2)).save(any(PfinPreMovimiento.class));
    }

    @Test
    @DisplayName("Debe obtener información del sistema completa")
    void obtenerInformacionSistema_DebeRetornarInformacionCompleta() {
        ParametroService.EstadoSistema estadoSistema = ParametroService.EstadoSistema.builder()
                .fechaSistema(fechaTest)
                .fechaReal(fechaTest)
                .diferenciaDias(0)
                .puedeOperar(true)
                .modoOperacion("NORMAL")
                .build();
        
        CalendarioService.InformacionCalendario infoCalendario = CalendarioService.InformacionCalendario.builder()
                .puedeOperar(true)
                .esDiaHabil(true)
                .proximoDiaHabil(fechaTest.plusDays(1))
                .build();
        
        when(parametroService.obtenerEstadoSistema(gpoEmpresa, empresa)).thenReturn(estadoSistema);
        when(calendarioService.obtenerInformacionCalendario(gpoEmpresa, empresa)).thenReturn(infoCalendario);

        PreMovimientoService.InformacionSistema resultado = 
            preMovimientoService.obtenerInformacionSistema(gpoEmpresa, empresa);

        assertNotNull(resultado);
        assertEquals(fechaTest, resultado.getFechaSistema());
        assertEquals(fechaTest, resultado.getFechaReal());
        assertEquals(0, resultado.getDiferenciaDias());
        assertTrue(resultado.isPuedeOperar());
        assertTrue(resultado.isEsDiaHabil());
        assertEquals(fechaTest.plusDays(1), resultado.getProximoDiaHabil());
        assertEquals("NORMAL", resultado.getModoOperacion());
    }

    @Test
    @DisplayName("Debe validar si puede crear pre-movimientos - sistema operativo")
    void puedeCrearPreMovimientos_ConSistemaOperativo_DebeRetornarTrue() {
        ParametroService.EstadoSistema estadoSistema = ParametroService.EstadoSistema.builder()
                .puedeOperar(true)
                .build();
        
        CalendarioService.InformacionCalendario infoCalendario = CalendarioService.InformacionCalendario.builder()
                .puedeOperar(true)
                .esDiaHabil(true)
                .build();
        
        when(parametroService.obtenerEstadoSistema(gpoEmpresa, empresa)).thenReturn(estadoSistema);
        when(calendarioService.obtenerInformacionCalendario(gpoEmpresa, empresa)).thenReturn(infoCalendario);

        boolean resultado = preMovimientoService.puedeCrearPreMovimientos(gpoEmpresa, empresa);

        assertTrue(resultado);
        verify(parametroService).obtenerEstadoSistema(gpoEmpresa, empresa);
        verify(calendarioService).obtenerInformacionCalendario(gpoEmpresa, empresa);
    }

    @Test
    @DisplayName("Debe validar si puede crear pre-movimientos - sistema no operativo")
    void puedeCrearPreMovimientos_ConSistemaNoOperativo_DebeRetornarFalse() {
        ParametroService.EstadoSistema estadoSistema = ParametroService.EstadoSistema.builder()
                .puedeOperar(false)
                .build();
        
        CalendarioService.InformacionCalendario infoCalendario = CalendarioService.InformacionCalendario.builder()
                .puedeOperar(true)
                .esDiaHabil(true)
                .build();
        
        when(parametroService.obtenerEstadoSistema(gpoEmpresa, empresa)).thenReturn(estadoSistema);
        when(calendarioService.obtenerInformacionCalendario(gpoEmpresa, empresa)).thenReturn(infoCalendario);

        boolean resultado = preMovimientoService.puedeCrearPreMovimientos(gpoEmpresa, empresa);

        assertFalse(resultado);
    }

    @Test
    @DisplayName("Debe obtener fecha liquidación recomendada - día hábil")
    void obtenerFechaLiquidacionRecomendada_DiaHabil_DebeRetornarMismaFecha() {
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(true);

        LocalDate resultado = preMovimientoService.obtenerFechaLiquidacionRecomendada(gpoEmpresa, empresa, "DEPOSITO");

        assertEquals(fechaTest, resultado);
        verify(parametroService).dameFechaSistema(gpoEmpresa, empresa);
        verify(calendarioService).esDiaHabil(gpoEmpresa, empresa, fechaTest);
    }

    @Test
    @DisplayName("Debe obtener fecha liquidación recomendada - día no hábil")
    void obtenerFechaLiquidacionRecomendada_DiaNoHabil_DebeRetornarProximoDiaHabil() {
        LocalDate proximoDiaHabil = fechaTest.plusDays(1);
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa)).thenReturn(fechaTest);
        when(calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(false);
        when(calendarioService.obtenerProximoDiaHabil(gpoEmpresa, empresa, fechaTest)).thenReturn(proximoDiaHabil);

        LocalDate resultado = preMovimientoService.obtenerFechaLiquidacionRecomendada(gpoEmpresa, empresa, "DEPOSITO");

        assertEquals(proximoDiaHabil, resultado);
        verify(parametroService).dameFechaSistema(gpoEmpresa, empresa);
        verify(calendarioService).esDiaHabil(gpoEmpresa, empresa, fechaTest);
        verify(calendarioService).obtenerProximoDiaHabil(gpoEmpresa, empresa, fechaTest);
    }
}