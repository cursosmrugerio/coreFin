package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para gestión de saldos y su histórico.
 * Maneja el impacto de movimientos definitivos en los saldos de las cuentas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SaldoService {

    private final PfinSaldoRepository saldoRepository;
    private final PfinSaldoHistoricoRepository saldoHistoricoRepository;
    private final PfinLimiteCreditoRepository limiteCreditoRepository;
    private final PfinCatConceptoRepository conceptoRepository;

    /**
     * Obtiene el saldo actual de una cuenta, concepto y divisa específica
     */
    @Transactional(readOnly = true)
    public BigDecimal obtenerSaldoActual(String cveGpoEmpresa, String cveEmpresa, Long idCuenta, 
                                        String cveDivisa, String cveConcepto) {
        
        Optional<PfinSaldo> saldo = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                        cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa);
        
        return saldo.map(PfinSaldo::getSaldoActual).orElse(BigDecimal.ZERO);
    }

    /**
     * Obtiene el saldo disponible (actual - bloqueado) de una cuenta
     */
    @Transactional(readOnly = true)
    public BigDecimal obtenerSaldoDisponible(String cveGpoEmpresa, String cveEmpresa, Long idCuenta, 
                                            String cveDivisa, String cveConcepto) {
        
        Optional<PfinSaldo> saldo = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                        cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa);
        
        return saldo.map(PfinSaldo::getSaldoDisponible).orElse(BigDecimal.ZERO);
    }

    /**
     * Obtiene todos los saldos de una cuenta
     */
    @Transactional(readOnly = true)
    public List<PfinSaldo> obtenerSaldosCuenta(String cveGpoEmpresa, String cveEmpresa, Long idCuenta) {
        return saldoRepository.findByCuentaWithConcepto(cveGpoEmpresa, cveEmpresa, idCuenta);
    }

    /**
     * Aplica un movimiento al saldo correspondiente
     */
    public PfinSaldo aplicarMovimiento(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                      String cveDivisa, String cveConcepto, BigDecimal importe,
                                      Long idMovimiento, String usuario) {
        
        log.debug("Aplicando movimiento {} por {} en cuenta {}, concepto {}", 
                 idMovimiento, importe, idCuenta, cveConcepto);

        // Obtener o crear saldo
        PfinSaldo saldo = obtenerOCrearSaldo(cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa, cveConcepto, usuario);
        
        // Guardar saldo anterior para histórico
        BigDecimal saldoAnterior = saldo.getSaldoActual();
        
        // Aplicar movimiento
        saldo.aplicarMovimiento(importe, usuario);
        
        // Verificar límites de crédito si es necesario
        verificarLimitesCredito(saldo);
        
        // Guardar saldo actualizado
        PfinSaldo savedSaldo = saldoRepository.save(saldo);
        
        // Registrar en histórico
        registrarSaldoHistorico(saldo, idMovimiento, saldoAnterior, importe, usuario);
        
        log.debug("Saldo actualizado: cuenta {}, concepto {}, saldo anterior: {}, nuevo saldo: {}", 
                 idCuenta, cveConcepto, saldoAnterior, saldo.getSaldoActual());
        
        return savedSaldo;
    }

    /**
     * Bloquea una cantidad del saldo disponible
     */
    public boolean bloquearSaldo(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                String cveDivisa, String cveConcepto, BigDecimal monto, String usuario) {
        
        PfinSaldo saldo = obtenerOCrearSaldo(cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa, cveConcepto, usuario);
        
        if (saldo.bloquearMonto(monto)) {
            saldoRepository.save(saldo);
            log.info("Bloqueado ${} en cuenta {}, concepto {}", monto, idCuenta, cveConcepto);
            return true;
        }
        
        return false;
    }

    /**
     * Desbloquea una cantidad del saldo
     */
    public void desbloquearSaldo(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                String cveDivisa, String cveConcepto, BigDecimal monto, String usuario) {
        
        Optional<PfinSaldo> saldoOpt = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                        cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa);
        
        if (saldoOpt.isPresent()) {
            PfinSaldo saldo = saldoOpt.get();
            saldo.desbloquearMonto(monto);
            saldoRepository.save(saldo);
            log.info("Desbloqueado ${} en cuenta {}, concepto {}", monto, idCuenta, cveConcepto);
        }
    }

    /**
     * Verifica si hay fondos suficientes para una operación
     */
    @Transactional(readOnly = true)
    public boolean verificarFondosSuficientes(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                             String cveDivisa, String cveConcepto, BigDecimal monto) {
        
        Optional<PfinSaldo> saldoOpt = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                        cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa);
        
        if (saldoOpt.isPresent()) {
            return saldoOpt.get().tieneFondosSuficientes(monto);
        }
        
        // Si no existe el saldo, verificar si hay límite de crédito
        return verificarLimiteCreditoDisponible(cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa, monto);
    }

    /**
     * Obtiene el histórico de saldos de una cuenta y concepto
     */
    @Transactional(readOnly = true)
    public List<PfinSaldoHistorico> obtenerHistoricoSaldo(String cveGpoEmpresa, String cveEmpresa, 
                                                         Long idCuenta, String cveDivisa, String cveConcepto) {
        return saldoHistoricoRepository.findByCuentaYConcepto(cveGpoEmpresa, cveEmpresa, idCuenta, cveConcepto);
    }

    /**
     * Obtiene el saldo en una fecha específica
     */
    @Transactional(readOnly = true)
    public BigDecimal obtenerSaldoEnFecha(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                         String cveDivisa, String cveConcepto, LocalDate fecha) {
        
        // Buscar en histórico el último registro antes o igual a la fecha
        List<PfinSaldoHistorico> historico = saldoHistoricoRepository
                .findSaldoEnFecha(cveGpoEmpresa, cveEmpresa, idCuenta, cveConcepto, fecha, 
                                org.springframework.data.domain.PageRequest.of(0, 1));
        
        if (!historico.isEmpty()) {
            return historico.get(0).getSaldoPosterior();
        }
        
        return BigDecimal.ZERO;
    }

    /**
     * Calcula el saldo consolidado de una cuenta (suma de todos los conceptos)
     */
    @Transactional(readOnly = true)
    public BigDecimal calcularSaldoConsolidado(String cveGpoEmpresa, String cveEmpresa, Long idCuenta) {
        return saldoRepository.sumSaldosByCuenta(cveGpoEmpresa, cveEmpresa, idCuenta);
    }

    /**
     * Obtiene resumen de saldos por cuenta
     */
    @Transactional(readOnly = true)
    public List<Object[]> obtenerResumenSaldosPorCuenta(String cveGpoEmpresa, String cveEmpresa) {
        return saldoRepository.getResumenPorCuenta(cveGpoEmpresa, cveEmpresa);
    }

    /**
     * Obtiene saldos que requieren atención (negativos, límites excedidos)
     */
    @Transactional(readOnly = true)
    public List<PfinSaldo> obtenerSaldosConAlerta(String cveGpoEmpresa, String cveEmpresa) {
        return saldoRepository.findSaldosConAlerta(cveGpoEmpresa, cveEmpresa);
    }

    /**
     * Recalcula saldos de una cuenta basándose en el histórico
     * TODO: Temporarily simplified - needs concept field integration
     */
    public void recalcularSaldosCuenta(String cveGpoEmpresa, String cveEmpresa, Long idCuenta, String usuario) {
        
        log.info("Recalculando saldos para cuenta: {} (funcionalidad simplificada)", idCuenta);
        
        // TODO: Implementar lógica de recálculo una vez que se defina el esquema final
        
        log.info("Recálculo de saldos completado para cuenta: {}", idCuenta);
    }

    // ============ MÉTODOS PRIVADOS ============

    private PfinSaldo obtenerOCrearSaldo(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                        String cveDivisa, String cveConcepto, String usuario) {
        
        Optional<PfinSaldo> saldoOpt = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisa(
                        cveGpoEmpresa, cveEmpresa, idCuenta, cveDivisa);
        
        if (saldoOpt.isPresent()) {
            return saldoOpt.get();
        }
        
        // Crear nuevo saldo
        PfinSaldo nuevoSaldo = new PfinSaldo();
        nuevoSaldo.setCveGpoEmpresa(cveGpoEmpresa);
        nuevoSaldo.setCveEmpresa(cveEmpresa);
        nuevoSaldo.setIdCuenta(idCuenta);
        nuevoSaldo.setCveDivisa(cveDivisa);
        nuevoSaldo.setFFoto(LocalDate.now());
        nuevoSaldo.setSaldoActual(BigDecimal.ZERO);
        nuevoSaldo.setSaldoBloqueado(BigDecimal.ZERO);
        nuevoSaldo.setSaldoDisponible(BigDecimal.ZERO);
        nuevoSaldo.setFhActualizacion(LocalDateTime.now());
        
        log.info("Creando nuevo saldo para cuenta {}, divisa {}", idCuenta, cveDivisa);
        return saldoRepository.save(nuevoSaldo);
    }

    private void registrarSaldoHistorico(PfinSaldo saldo, Long idMovimiento, BigDecimal saldoAnterior, 
                                        BigDecimal importeMovimiento, String usuario) {
        
        // TODO: Simplificado temporalmente - se requiere ajustar esquema histórico
        log.info("Registro histórico omitido para cuenta {} por simplificación temporal", saldo.getIdCuenta());
    }

    private void verificarLimitesCredito(PfinSaldo saldo) {
        if (saldo.requiereAtencion()) {
            log.warn("Saldo negativo: cuenta {}, saldo: {}", 
                    saldo.getIdCuenta(), saldo.getSaldoActual());
        }
    }

    private boolean verificarLimiteCreditoDisponible(String cveGpoEmpresa, String cveEmpresa, Long idCuenta,
                                                   String cveDivisa, BigDecimal monto) {
        
        // TODO: Simplificado temporalmente - requiere integración de límites de crédito
        return false; // Sin límite de crédito por ahora, no hay fondos si no hay saldo
    }
}