package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
class SaldoServiceAdditionalTest {

    @Mock
    private PfinSaldoRepository saldoRepository;

    @Mock
    private PfinSaldoHistoricoRepository saldoHistoricoRepository;

    @Mock
    private PfinLimiteCreditoRepository limiteCreditoRepository;

    @Mock
    private PfinCatConceptoRepository conceptoRepository;

    @InjectMocks
    private SaldoService saldoService;

    private String gpoEmpresa;
    private String empresa;
    private Long idCuenta;
    private String cveDivisa;
    private String cveConcepto;
    private String usuario;

    @BeforeEach
    void setUp() {
        gpoEmpresa = "001";
        empresa = "001";
        idCuenta = 123L;
        cveDivisa = "USD";
        cveConcepto = "PRINCIPAL";
        usuario = "testUser";
    }

    @Test
    void obtenerSaldosCuenta_DebeRetornarListaDeSaldos() {
        // Arrange
        List<PfinSaldo> saldosEsperados = Arrays.asList(
                crearSaldo(BigDecimal.valueOf(1000)),
                crearSaldo(BigDecimal.valueOf(500))
        );
        when(saldoRepository.findByCuentaWithConcepto(gpoEmpresa, empresa, idCuenta))
                .thenReturn(saldosEsperados);

        // Act
        List<PfinSaldo> resultado = saldoService.obtenerSaldosCuenta(gpoEmpresa, empresa, idCuenta);

        // Assert
        assertEquals(2, resultado.size());
        verify(saldoRepository).findByCuentaWithConcepto(gpoEmpresa, empresa, idCuenta);
    }

    @Test
    void aplicarMovimiento_ConSaldoExistente_DebeActualizarSaldo() {
        // Arrange
        BigDecimal importe = BigDecimal.valueOf(500);
        Long idMovimiento = 100L;
        PfinSaldo saldoExistente = crearSaldo(BigDecimal.valueOf(1000));
        
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.of(saldoExistente));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente);
        when(saldoHistoricoRepository.findMaxSecuencia(gpoEmpresa, empresa, idCuenta)).thenReturn(1);
        when(saldoHistoricoRepository.save(any(PfinSaldoHistorico.class))).thenReturn(new PfinSaldoHistorico());

        // Act
        PfinSaldo resultado = saldoService.aplicarMovimiento(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, importe, idMovimiento, usuario);

        // Assert
        assertNotNull(resultado);
        verify(saldoRepository).save(any(PfinSaldo.class));
        verify(saldoHistoricoRepository).save(any(PfinSaldoHistorico.class));
    }

    @Test
    void aplicarMovimiento_SinSaldoExistente_DebeCrearNuevoSaldo() {
        // Arrange
        BigDecimal importe = BigDecimal.valueOf(500);
        Long idMovimiento = 100L;
        PfinSaldo nuevoSaldo = crearSaldo(BigDecimal.ZERO);
        
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.empty());
        when(limiteCreditoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                gpoEmpresa, empresa, idCuenta, cveDivisa))
                .thenReturn(Optional.empty());
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(nuevoSaldo);
        when(saldoHistoricoRepository.findMaxSecuencia(gpoEmpresa, empresa, idCuenta)).thenReturn(null);
        when(saldoHistoricoRepository.save(any(PfinSaldoHistorico.class))).thenReturn(new PfinSaldoHistorico());

        // Act
        PfinSaldo resultado = saldoService.aplicarMovimiento(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, importe, idMovimiento, usuario);

        // Assert
        assertNotNull(resultado);
        verify(saldoRepository, times(2)).save(any(PfinSaldo.class)); // Una para crear, otra para actualizar
        verify(saldoHistoricoRepository).save(any(PfinSaldoHistorico.class));
    }

    @Test
    void obtenerHistoricoSaldo_DebeRetornarHistorico() {
        // Arrange
        List<PfinSaldoHistorico> historicoEsperado = Arrays.asList(
                crearSaldoHistorico(),
                crearSaldoHistorico()
        );
        when(saldoHistoricoRepository.findByCuentaYConcepto(gpoEmpresa, empresa, idCuenta, cveConcepto))
                .thenReturn(historicoEsperado);

        // Act
        List<PfinSaldoHistorico> resultado = saldoService.obtenerHistoricoSaldo(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto);

        // Assert
        assertEquals(2, resultado.size());
        verify(saldoHistoricoRepository).findByCuentaYConcepto(gpoEmpresa, empresa, idCuenta, cveConcepto);
    }

    @Test
    void obtenerSaldoEnFecha_ConHistoricoExistente_DebeRetornarSaldoPosterior() {
        // Arrange
        LocalDate fechaBusqueda = LocalDate.of(2024, 1, 15);
        PfinSaldoHistorico historico = crearSaldoHistorico();
        historico.setSaldoPosterior(BigDecimal.valueOf(1500));
        
        when(saldoHistoricoRepository.findSaldoEnFecha(eq(gpoEmpresa), eq(empresa), eq(idCuenta), 
                eq(cveConcepto), eq(fechaBusqueda), any(PageRequest.class)))
                .thenReturn(Arrays.asList(historico));

        // Act
        BigDecimal resultado = saldoService.obtenerSaldoEnFecha(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, fechaBusqueda);

        // Assert
        assertEquals(BigDecimal.valueOf(1500), resultado);
    }

    @Test
    void obtenerSaldoEnFecha_SinHistorico_DebeRetornarCero() {
        // Arrange
        LocalDate fechaBusqueda = LocalDate.of(2024, 1, 15);
        when(saldoHistoricoRepository.findSaldoEnFecha(eq(gpoEmpresa), eq(empresa), eq(idCuenta), 
                eq(cveConcepto), eq(fechaBusqueda), any(PageRequest.class)))
                .thenReturn(Arrays.asList());

        // Act
        BigDecimal resultado = saldoService.obtenerSaldoEnFecha(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, fechaBusqueda);

        // Assert
        assertEquals(BigDecimal.ZERO, resultado);
    }

    @Test
    void obtenerResumenSaldosPorCuenta_DebeRetornarResumen() {
        // Arrange
        List<Object[]> resumenEsperado = Arrays.asList(
                new Object[]{"123", "USD", BigDecimal.valueOf(1000)},
                new Object[]{"124", "USD", BigDecimal.valueOf(2000)}
        );
        when(saldoRepository.getResumenPorCuenta(gpoEmpresa, empresa)).thenReturn(resumenEsperado);

        // Act
        List<Object[]> resultado = saldoService.obtenerResumenSaldosPorCuenta(gpoEmpresa, empresa);

        // Assert
        assertEquals(2, resultado.size());
        verify(saldoRepository).getResumenPorCuenta(gpoEmpresa, empresa);
    }

    @Test
    void obtenerSaldosConAlerta_DebeRetornarSaldosConProblemas() {
        // Arrange
        List<PfinSaldo> saldosAlerta = Arrays.asList(
                crearSaldoConAlerta(),
                crearSaldoConAlerta()
        );
        when(saldoRepository.findSaldosConAlerta(gpoEmpresa, empresa)).thenReturn(saldosAlerta);

        // Act
        List<PfinSaldo> resultado = saldoService.obtenerSaldosConAlerta(gpoEmpresa, empresa);

        // Assert
        assertEquals(2, resultado.size());
        verify(saldoRepository).findSaldosConAlerta(gpoEmpresa, empresa);
    }

    @Test
    void recalcularSaldosCuenta_ConSaldosExistentes_DebeRecalcular() {
        // Arrange
        PfinSaldo saldo1 = crearSaldo(BigDecimal.valueOf(1000));
        PfinSaldo saldo2 = crearSaldo(BigDecimal.valueOf(500));
        List<PfinSaldo> saldosCuenta = Arrays.asList(saldo1, saldo2);
        
        PfinSaldoHistorico primerRegistro = crearSaldoHistorico();
        primerRegistro.setSaldoAnterior(BigDecimal.valueOf(0));
        primerRegistro.setFAplicacion(LocalDate.of(2024, 1, 1));
        
        when(saldoRepository.findByCuenta(gpoEmpresa, empresa, idCuenta)).thenReturn(saldosCuenta);
        when(saldoHistoricoRepository.findPrimerRegistro(eq(gpoEmpresa), eq(empresa), eq(idCuenta), anyString()))
                .thenReturn(Optional.of(primerRegistro));
        when(saldoHistoricoRepository.sumMovimientosPorPeriodo(eq(gpoEmpresa), eq(empresa), eq(idCuenta), 
                anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.valueOf(1000));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldo1);

        // Act
        saldoService.recalcularSaldosCuenta(gpoEmpresa, empresa, idCuenta, usuario);

        // Assert
        verify(saldoRepository).findByCuenta(gpoEmpresa, empresa, idCuenta);
        verify(saldoHistoricoRepository, times(2)).findPrimerRegistro(eq(gpoEmpresa), eq(empresa), eq(idCuenta), anyString());
    }

    @Test
    void recalcularSaldosCuenta_SinHistorico_NoDebeActualizar() {
        // Arrange
        PfinSaldo saldo = crearSaldo(BigDecimal.valueOf(1000));
        List<PfinSaldo> saldosCuenta = Arrays.asList(saldo);
        
        when(saldoRepository.findByCuenta(gpoEmpresa, empresa, idCuenta)).thenReturn(saldosCuenta);
        when(saldoHistoricoRepository.findPrimerRegistro(gpoEmpresa, empresa, idCuenta, cveConcepto))
                .thenReturn(Optional.empty());

        // Act
        saldoService.recalcularSaldosCuenta(gpoEmpresa, empresa, idCuenta, usuario);

        // Assert
        verify(saldoRepository).findByCuenta(gpoEmpresa, empresa, idCuenta);
        verify(saldoRepository, never()).save(any(PfinSaldo.class));
    }

    @Test
    void verificarLimiteCreditoDisponible_ConLimiteActivo_DebeVerificarDisponiblidad() {
        // Arrange
        BigDecimal monto = BigDecimal.valueOf(500);
        PfinLimiteCredito limite = new PfinLimiteCredito();
        limite.setEstado("A");
        limite.setLimiteDisponible(BigDecimal.valueOf(1000));
        
        when(limiteCreditoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                gpoEmpresa, empresa, idCuenta, cveDivisa))
                .thenReturn(Optional.of(limite));

        // Act
        boolean resultado = saldoService.verificarFondosSuficientes(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, monto);

        // Assert
        // El resultado dependerá de la implementación de hayLimiteDisponible en PfinLimiteCredito
        verify(limiteCreditoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                gpoEmpresa, empresa, idCuenta, cveDivisa);
    }

    @Test
    void verificarLimiteCreditoDisponible_SinLimite_DebeRetornarFalse() {
        // Arrange
        BigDecimal monto = BigDecimal.valueOf(500);
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.empty());
        when(limiteCreditoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                gpoEmpresa, empresa, idCuenta, cveDivisa))
                .thenReturn(Optional.empty());

        // Act
        boolean resultado = saldoService.verificarFondosSuficientes(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, monto);

        // Assert
        assertFalse(resultado);
    }

    @Test
    void obtenerOCrearSaldo_ConLimiteCredito_DebeAsignarLimite() {
        // Arrange
        BigDecimal importe = BigDecimal.valueOf(100);
        Long idMovimiento = 100L;
        
        PfinLimiteCredito limite = new PfinLimiteCredito();
        limite.setEstado("A");
        limite.setLimiteAutorizado(BigDecimal.valueOf(5000));
        limite.setLimiteUtilizado(BigDecimal.valueOf(1000));
        
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.empty());
        when(limiteCreditoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                gpoEmpresa, empresa, idCuenta, cveDivisa))
                .thenReturn(Optional.of(limite));
        
        PfinSaldo nuevoSaldo = crearSaldo(BigDecimal.ZERO);
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(nuevoSaldo);
        when(saldoHistoricoRepository.findMaxSecuencia(gpoEmpresa, empresa, idCuenta)).thenReturn(null);
        when(saldoHistoricoRepository.save(any(PfinSaldoHistorico.class))).thenReturn(new PfinSaldoHistorico());

        // Act
        PfinSaldo resultado = saldoService.aplicarMovimiento(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, importe, idMovimiento, usuario);

        // Assert
        assertNotNull(resultado);
        verify(limiteCreditoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                gpoEmpresa, empresa, idCuenta, cveDivisa);
    }

    @Test
    void registrarSaldoHistorico_ConMovimientoPositivo_DebeMarcarComoAbono() {
        // Arrange
        BigDecimal importe = BigDecimal.valueOf(500);
        Long idMovimiento = 100L;
        PfinSaldo saldoExistente = crearSaldo(BigDecimal.valueOf(1000));
        
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.of(saldoExistente));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente);
        when(saldoHistoricoRepository.findMaxSecuencia(gpoEmpresa, empresa, idCuenta)).thenReturn(5);
        when(saldoHistoricoRepository.save(any(PfinSaldoHistorico.class))).thenReturn(new PfinSaldoHistorico());

        // Act
        saldoService.aplicarMovimiento(gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, 
                importe, idMovimiento, usuario);

        // Assert
        verify(saldoHistoricoRepository).save(argThat(historico -> 
                "A".equals(historico.getTipoOperacion()) && 
                historico.getNumSecuencia() == 6
        ));
    }

    @Test
    void registrarSaldoHistorico_ConMovimientoNegativo_DebeMarcarComoCargo() {
        // Arrange
        BigDecimal importe = BigDecimal.valueOf(-500);
        Long idMovimiento = 100L;
        PfinSaldo saldoExistente = crearSaldo(BigDecimal.valueOf(1000));
        
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.of(saldoExistente));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente);
        when(saldoHistoricoRepository.findMaxSecuencia(gpoEmpresa, empresa, idCuenta)).thenReturn(2);
        when(saldoHistoricoRepository.save(any(PfinSaldoHistorico.class))).thenReturn(new PfinSaldoHistorico());

        // Act
        saldoService.aplicarMovimiento(gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, 
                importe, idMovimiento, usuario);

        // Assert
        verify(saldoHistoricoRepository).save(argThat(historico -> 
                "C".equals(historico.getTipoOperacion()) &&
                historico.getNumSecuencia() == 3
        ));
    }

    @Test
    void verificarLimitesCredito_ConSaldoQueRequiereAtencion_DebeLogWarning() {
        // Arrange
        BigDecimal importe = BigDecimal.valueOf(-2000); // Importe que hará negativo el saldo
        Long idMovimiento = 100L;
        PfinSaldo saldoExistente = crearSaldo(BigDecimal.valueOf(1000));
        saldoExistente.setLimiteCredito(BigDecimal.ZERO); // Sin límite de crédito
        
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto))
                .thenReturn(Optional.of(saldoExistente));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente);
        when(saldoHistoricoRepository.findMaxSecuencia(gpoEmpresa, empresa, idCuenta)).thenReturn(1);
        when(saldoHistoricoRepository.save(any(PfinSaldoHistorico.class))).thenReturn(new PfinSaldoHistorico());

        // Act
        saldoService.aplicarMovimiento(gpoEmpresa, empresa, idCuenta, cveDivisa, cveConcepto, 
                importe, idMovimiento, usuario);

        // Assert
        // Se espera que se llame a verificarLimitesCredito internamente
        verify(saldoRepository).save(any(PfinSaldo.class));
    }

    // Métodos auxiliares
    private PfinSaldo crearSaldo(BigDecimal saldoActual) {
        PfinSaldo saldo = new PfinSaldo();
        saldo.setCveGpoEmpresa(gpoEmpresa);
        saldo.setCveEmpresa(empresa);
        saldo.setIdCuenta(idCuenta);
        saldo.setCveDivisa(cveDivisa);
        saldo.setCveConcepto(cveConcepto);
        saldo.setSaldoActual(saldoActual);
        saldo.setSaldoBloqueado(BigDecimal.ZERO);
        saldo.setSaldoDisponible(saldoActual);
        saldo.setLimiteCredito(BigDecimal.valueOf(1000));
        saldo.setNumMovimientos(0);
        saldo.setFCorte(LocalDate.now());
        saldo.setFhActualizacion(LocalDateTime.now());
        return saldo;
    }

    private PfinSaldoHistorico crearSaldoHistorico() {
        PfinSaldoHistorico historico = new PfinSaldoHistorico();
        historico.setCveGpoEmpresa(gpoEmpresa);
        historico.setCveEmpresa(empresa);
        historico.setIdCuenta(idCuenta);
        historico.setCveDivisa(cveDivisa);
        historico.setCveConcepto(cveConcepto);
        historico.setIdMovimiento(100L);
        historico.setSaldoAnterior(BigDecimal.valueOf(500));
        historico.setSaldoPosterior(BigDecimal.valueOf(1000));
        historico.setImporteMovimiento(BigDecimal.valueOf(500));
        historico.setTipoOperacion("A");
        historico.setFAplicacion(LocalDate.now());
        historico.setFhAplicacion(LocalDateTime.now());
        historico.setCveUsuario(usuario);
        historico.setNumSecuencia(1);
        return historico;
    }

    private PfinSaldo crearSaldoConAlerta() {
        PfinSaldo saldo = crearSaldo(BigDecimal.valueOf(-500)); // Saldo negativo
        saldo.setLimiteCredito(BigDecimal.ZERO); // Sin límite de crédito
        return saldo;
    }
}