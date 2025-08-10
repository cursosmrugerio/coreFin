package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para gestión de movimientos definitivos.
 * Implementa la lógica completa del Core Financiero para transacciones
 * que SÍ afectan saldos (NP → PV → PR).
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MovimientoService {

    private final PfinMovimientoRepository movimientoRepository;
    private final PfinMovimientoDetRepository movimientoDetRepository;
    private final PfinPreMovimientoRepository preMovimientoRepository;
    private final PfinPreMovimientoDetRepository preMovimientoDetRepository;
    private final PreMovimientoService preMovimientoService;
    private final SaldoService saldoService;
    private final CalendarioService calendarioService;

    /**
     * Procesa un pre-movimiento convirtiéndolo en movimiento definitivo
     */
    public PfinMovimiento procesarPreMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                               Long idPreMovimiento, String usuario) {
        
        log.info("Procesando pre-movimiento {} a movimiento definitivo", idPreMovimiento);

        // Obtener pre-movimiento con conceptos
        PfinPreMovimiento preMovimiento = preMovimientoService
                .obtenerPreMovimientoConConceptos(cveGpoEmpresa, cveEmpresa, idPreMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Pre-movimiento no encontrado: " + idPreMovimiento));

        // Validar que se puede procesar
        validarPuedeProcestar(preMovimiento);

        // Cambiar estado del pre-movimiento a PV (Procesado Virtual)
        preMovimientoService.cambiarEstado(cveGpoEmpresa, cveEmpresa, idPreMovimiento, "PV", usuario);

        // Crear movimiento definitivo
        PfinMovimiento movimiento = crearMovimientoDesdePreMovimiento(preMovimiento, usuario);
        
        // Guardar movimiento
        PfinMovimiento savedMovimiento = movimientoRepository.save(movimiento);

        // Crear conceptos del movimiento
        List<PfinMovimientoDet> conceptosMovimiento = crearConceptosMovimiento(savedMovimiento, preMovimiento.getConceptos(), usuario);
        movimientoDetRepository.saveAll(conceptosMovimiento);

        // Actualizar pre-movimiento con ID de movimiento generado
        preMovimiento.setIdMovimiento(savedMovimiento.getIdMovimiento());
        preMovimientoRepository.save(preMovimiento);

        log.info("Movimiento {} creado exitosamente desde pre-movimiento {}", 
                savedMovimiento.getIdMovimiento(), idPreMovimiento);
        
        return savedMovimiento;
    }

    /**
     * Confirma un movimiento procesado virtual (PV → PR)
     */
    public PfinMovimiento confirmarMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                             Long idMovimiento, String usuario) {
        
        log.info("Confirmando movimiento {} (PV → PR)", idMovimiento);

        PfinMovimiento movimiento = obtenerMovimientoPorId(cveGpoEmpresa, cveEmpresa, idMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Movimiento no encontrado: " + idMovimiento));

        // Validar transición de estado
        if (!movimiento.puedeTransicionarA("PR")) {
            throw new CoreFinancieroException("No se puede confirmar el movimiento en estado: " + 
                                            movimiento.getSitMovimiento());
        }

        // Validar fecha de liquidación
        if (!calendarioService.esDiaHabil(cveGpoEmpresa, cveEmpresa, movimiento.getFLiquidacion())) {
            throw new CoreFinancieroException("La fecha de liquidación debe ser un día hábil: " + 
                                            movimiento.getFLiquidacion());
        }

        // Aplicar impacto en saldos
        aplicarImpactoEnSaldos(movimiento, usuario);

        // Cambiar estado a PR (Procesado Real)
        movimiento.setSitMovimiento("PR");
        movimiento.setFAplicacion(LocalDate.now());
        movimiento.setFhActivacion(LocalDateTime.now());

        // Actualizar pre-movimiento relacionado
        if (movimiento.getIdPreMovimiento() != null) {
            preMovimientoService.cambiarEstado(cveGpoEmpresa, cveEmpresa, 
                                             movimiento.getIdPreMovimiento(), "PR", usuario);
        }

        PfinMovimiento savedMovimiento = movimientoRepository.save(movimiento);
        
        log.info("Movimiento {} confirmado exitosamente, saldos actualizados", idMovimiento);
        return savedMovimiento;
    }

    /**
     * Reversa un movimiento procesado virtual (PV → CA)
     */
    public PfinMovimiento reversarMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                            Long idMovimiento, String usuario, String motivo) {
        
        log.info("Reversando movimiento {} con motivo: {}", idMovimiento, motivo);

        PfinMovimiento movimiento = obtenerMovimientoPorId(cveGpoEmpresa, cveEmpresa, idMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Movimiento no encontrado: " + idMovimiento));

        // Solo se pueden reversar movimientos en estado PV
        if (!movimiento.esProcesadoVirtual()) {
            throw new CoreFinancieroException("Solo se pueden reversar movimientos procesados virtuales");
        }

        // Cambiar estado a CA (Cancelado)
        movimiento.setSitMovimiento("CA");
        movimiento.setCveUsuarioCancela(usuario);
        
        // Agregar motivo en las notas
        if (motivo != null && !motivo.trim().isEmpty()) {
            String notaActual = movimiento.getTxNota() != null ? movimiento.getTxNota() : "";
            movimiento.setTxNota(notaActual + " [REVERSADO: " + motivo + "]");
        }

        // Cancelar pre-movimiento relacionado
        if (movimiento.getIdPreMovimiento() != null) {
            preMovimientoService.cancelarPreMovimiento(cveGpoEmpresa, cveEmpresa, 
                                                      movimiento.getIdPreMovimiento(), usuario, motivo);
        }

        PfinMovimiento savedMovimiento = movimientoRepository.save(movimiento);
        
        log.info("Movimiento {} reversado exitosamente", idMovimiento);
        return savedMovimiento;
    }

    /**
     * Cancela un movimiento procesado real (genera movimiento de reversa)
     */
    public PfinMovimiento cancelarMovimientoReal(String cveGpoEmpresa, String cveEmpresa, 
                                                Long idMovimiento, String usuario, String motivo) {
        
        log.info("Cancelando movimiento real {} con motivo: {}", idMovimiento, motivo);

        PfinMovimiento movimientoOriginal = obtenerMovimientoPorId(cveGpoEmpresa, cveEmpresa, idMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Movimiento no encontrado: " + idMovimiento));

        if (!movimientoOriginal.esProcesadoReal()) {
            throw new CoreFinancieroException("Solo se pueden cancelar movimientos procesados reales");
        }

        // Crear movimiento de reversa (con signo opuesto)
        PfinMovimiento movimientoReversa = crearMovimientoReversa(movimientoOriginal, usuario, motivo);
        PfinMovimiento savedReversa = movimientoRepository.save(movimientoReversa);

        // Crear conceptos de reversa
        List<PfinMovimientoDet> conceptosOriginales = movimientoDetRepository
                .findByMovimiento(cveGpoEmpresa, cveEmpresa, idMovimiento);
        
        List<PfinMovimientoDet> conceptosReversa = new ArrayList<>();
        for (PfinMovimientoDet conceptoOriginal : conceptosOriginales) {
            PfinMovimientoDet conceptoReversa = crearConceptoReversa(conceptoOriginal, savedReversa, usuario);
            conceptosReversa.add(conceptoReversa);
        }
        
        movimientoDetRepository.saveAll(conceptosReversa);

        // Aplicar impacto de reversa en saldos
        aplicarImpactoEnSaldos(savedReversa, usuario);

        // Marcar movimiento original como cancelado
        movimientoOriginal.setSitMovimiento("CA");
        movimientoOriginal.setCveUsuarioCancela(usuario);
        movimientoRepository.save(movimientoOriginal);

        log.info("Movimiento real {} cancelado, creada reversa {}", idMovimiento, savedReversa.getIdMovimiento());
        return savedReversa;
    }

    /**
     * Obtiene un movimiento por ID
     */
    @Transactional(readOnly = true)
    public Optional<PfinMovimiento> obtenerMovimientoPorId(String cveGpoEmpresa, String cveEmpresa, Long idMovimiento) {
        return movimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdMovimiento(cveGpoEmpresa, cveEmpresa, idMovimiento);
    }

    /**
     * Obtiene un movimiento con conceptos
     */
    @Transactional(readOnly = true)
    public Optional<PfinMovimiento> obtenerMovimientoConConceptos(String cveGpoEmpresa, String cveEmpresa, Long idMovimiento) {
        return movimientoRepository.findWithConceptos(cveGpoEmpresa, cveEmpresa, idMovimiento);
    }

    /**
     * Lista movimientos con filtros
     */
    @Transactional(readOnly = true)
    public Page<PfinMovimiento> listarMovimientos(String cveGpoEmpresa, String cveEmpresa,
                                                 String estado, Long idCuenta, 
                                                 LocalDate fechaInicio, LocalDate fechaFin,
                                                 Pageable pageable) {
        return movimientoRepository.findWithFilters(cveGpoEmpresa, cveEmpresa, estado, idCuenta, 
                                                   fechaInicio, fechaFin, pageable);
    }

    /**
     * Obtiene movimientos por cuenta
     */
    @Transactional(readOnly = true)
    public List<PfinMovimiento> obtenerMovimientosPorCuenta(String cveGpoEmpresa, String cveEmpresa, Long idCuenta) {
        return movimientoRepository.findByCuenta(cveGpoEmpresa, cveEmpresa, idCuenta);
    }

    /**
     * Obtiene estadísticas de movimientos
     */
    @Transactional(readOnly = true)
    public Object[] obtenerEstadisticasPorFecha(String cveGpoEmpresa, String cveEmpresa, 
                                               LocalDate fechaInicio, LocalDate fechaFin) {
        return new Object[]{
            movimientoRepository.getEstadisticasPorFecha(cveGpoEmpresa, cveEmpresa, fechaInicio, fechaFin),
            movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PV"),
            movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PR"),
            movimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "PR")
        };
    }

    // ============ MÉTODOS PRIVADOS ============

    private void validarPuedeProcestar(PfinPreMovimiento preMovimiento) {
        if (!preMovimiento.esNoProcesado()) {
            throw new CoreFinancieroException("El pre-movimiento debe estar en estado NP para procesarse");
        }

        if (preMovimiento.getConceptos() == null || preMovimiento.getConceptos().isEmpty()) {
            throw new CoreFinancieroException("El pre-movimiento debe tener conceptos para procesarse");
        }

        if (!preMovimiento.validarCuadreConceptos()) {
            throw new CoreFinancieroException("Los conceptos no cuadran con el importe neto");
        }
    }

    private PfinMovimiento crearMovimientoDesdePreMovimiento(PfinPreMovimiento preMovimiento, String usuario) {
        PfinMovimiento movimiento = new PfinMovimiento();
        
        // Clave compuesta
        movimiento.setCveGpoEmpresa(preMovimiento.getCveGpoEmpresa());
        movimiento.setCveEmpresa(preMovimiento.getCveEmpresa());
        movimiento.setIdMovimiento(generarProximoIdMovimiento(preMovimiento.getCveGpoEmpresa(), preMovimiento.getCveEmpresa()));

        // Referencias
        movimiento.setIdPreMovimiento(preMovimiento.getIdPreMovimiento());

        // Copiar datos del pre-movimiento
        movimiento.setIdCuenta(preMovimiento.getIdCuenta());
        movimiento.setIdPrestamo(preMovimiento.getIdPrestamo());
        movimiento.setCveDivisa(preMovimiento.getCveDivisa());
        movimiento.setFOperacion(preMovimiento.getFOperacion());
        movimiento.setFLiquidacion(preMovimiento.getFLiquidacion());
        movimiento.setFAplicacion(preMovimiento.getFAplicacion());
        movimiento.setCveOperacion(preMovimiento.getCveOperacion());
        movimiento.setCveMercado(preMovimiento.getCveMercado());
        movimiento.setCveMedio(preMovimiento.getCveMedio());
        movimiento.setImpNeto(preMovimiento.getImpNeto());
        movimiento.setPrecOperacion(preMovimiento.getPrecOperacion());
        movimiento.setTipoCambio(preMovimiento.getTipoCambio());
        movimiento.setIdReferencia(preMovimiento.getIdReferencia());
        movimiento.setTxNota(preMovimiento.getTxNota());
        movimiento.setTxReferencia(preMovimiento.getTxReferencia());
        movimiento.setIdGrupo(preMovimiento.getIdGrupo());
        movimiento.setCveUsuario(usuario);
        movimiento.setNumPagoAmortizacion(preMovimiento.getNumPagoAmortizacion());

        // Estado inicial
        movimiento.setSitMovimiento("PV"); // Procesado Virtual
        movimiento.setFhRegistro(LocalDateTime.now());
        movimiento.setFhActivacion(LocalDateTime.now());

        return movimiento;
    }

    private List<PfinMovimientoDet> crearConceptosMovimiento(PfinMovimiento movimiento, 
                                                           List<PfinPreMovimientoDet> preConceptos, 
                                                           String usuario) {
        List<PfinMovimientoDet> conceptos = new ArrayList<>();
        
        for (PfinPreMovimientoDet preConcepto : preConceptos) {
            PfinMovimientoDet concepto = new PfinMovimientoDet();
            
            // Clave compuesta
            concepto.setCveGpoEmpresa(movimiento.getCveGpoEmpresa());
            concepto.setCveEmpresa(movimiento.getCveEmpresa());
            concepto.setIdMovimiento(movimiento.getIdMovimiento());
            concepto.setCveConcepto(preConcepto.getCveConcepto());

            // Copiar datos
            concepto.setImpConcepto(preConcepto.getImpConcepto());
            concepto.setTxNota(preConcepto.getTxNota());
            concepto.setPorcentaje(preConcepto.getPorcentaje());
            concepto.setImpBaseCalculo(preConcepto.getImpBaseCalculo());
            concepto.setIdCuentaAfectada(movimiento.getIdCuenta()); // Por defecto, misma cuenta
            concepto.setCveUsuarioAplicacion(usuario);
            concepto.setFAplicacion(LocalDate.now());

            conceptos.add(concepto);
        }
        
        return conceptos;
    }

    private void aplicarImpactoEnSaldos(PfinMovimiento movimiento, String usuario) {
        // Obtener conceptos del movimiento
        List<PfinMovimientoDet> conceptos = movimientoDetRepository
                .findByMovimiento(movimiento.getCveGpoEmpresa(), 
                                movimiento.getCveEmpresa(), 
                                movimiento.getIdMovimiento());

        for (PfinMovimientoDet concepto : conceptos) {
            // Calcular impacto real en el saldo
            BigDecimal impactoSaldo = concepto.calcularImpactoSaldo();
            
            if (impactoSaldo.compareTo(BigDecimal.ZERO) != 0) {
                // Obtener saldo anterior
                BigDecimal saldoAnterior = saldoService.obtenerSaldoActual(
                        concepto.getCveGpoEmpresa(),
                        concepto.getCveEmpresa(),
                        concepto.getIdCuentaAfectada(),
                        movimiento.getCveDivisa(),
                        concepto.getCveConcepto()
                );

                // Aplicar movimiento en saldos
                saldoService.aplicarMovimiento(
                        concepto.getCveGpoEmpresa(),
                        concepto.getCveEmpresa(),
                        concepto.getIdCuentaAfectada(),
                        movimiento.getCveDivisa(),
                        concepto.getCveConcepto(),
                        impactoSaldo,
                        movimiento.getIdMovimiento(),
                        usuario
                );

                // Actualizar concepto con información de saldos
                concepto.setSaldoAnterior(saldoAnterior);
                concepto.setSaldoNuevo(saldoAnterior.add(impactoSaldo));
                movimientoDetRepository.save(concepto);
            }
        }
    }

    private PfinMovimiento crearMovimientoReversa(PfinMovimiento original, String usuario, String motivo) {
        PfinMovimiento reversa = new PfinMovimiento();
        
        // Clave compuesta
        reversa.setCveGpoEmpresa(original.getCveGpoEmpresa());
        reversa.setCveEmpresa(original.getCveEmpresa());
        reversa.setIdMovimiento(generarProximoIdMovimiento(original.getCveGpoEmpresa(), original.getCveEmpresa()));

        // Copiar datos básicos
        reversa.setIdCuenta(original.getIdCuenta());
        reversa.setIdPrestamo(original.getIdPrestamo());
        reversa.setCveDivisa(original.getCveDivisa());
        reversa.setFOperacion(LocalDate.now());
        reversa.setFLiquidacion(LocalDate.now());
        reversa.setFAplicacion(LocalDate.now());
        reversa.setCveOperacion(original.getCveOperacion());
        reversa.setCveMercado(original.getCveMercado());
        reversa.setCveMedio(original.getCveMedio());
        
        // Importe con signo opuesto
        reversa.setImpNeto(original.getImpNeto().negate());
        
        reversa.setPrecOperacion(original.getPrecOperacion());
        reversa.setTipoCambio(original.getTipoCambio());
        reversa.setIdReferencia(original.getIdReferencia());
        reversa.setTxNota("REVERSA DE MOV " + original.getIdMovimiento() + 
                         (motivo != null ? " - " + motivo : ""));
        reversa.setTxReferencia("REV-" + original.getIdMovimiento());
        reversa.setIdGrupo(original.getIdGrupo());
        reversa.setCveUsuario(usuario);

        // Estado procesado real directo
        reversa.setSitMovimiento("PR");
        reversa.setFhRegistro(LocalDateTime.now());
        reversa.setFhActivacion(LocalDateTime.now());

        return reversa;
    }

    private PfinMovimientoDet crearConceptoReversa(PfinMovimientoDet original, PfinMovimiento movimientoReversa, String usuario) {
        PfinMovimientoDet reversa = new PfinMovimientoDet();
        
        // Clave compuesta
        reversa.setCveGpoEmpresa(original.getCveGpoEmpresa());
        reversa.setCveEmpresa(original.getCveEmpresa());
        reversa.setIdMovimiento(movimientoReversa.getIdMovimiento());
        reversa.setCveConcepto(original.getCveConcepto());

        // Copiar datos con signo opuesto
        reversa.setImpConcepto(original.getImpConcepto().negate());
        reversa.setTxNota("REVERSA - " + (original.getTxNota() != null ? original.getTxNota() : ""));
        reversa.setPorcentaje(original.getPorcentaje());
        reversa.setImpBaseCalculo(original.getImpBaseCalculo());
        reversa.setIdCuentaAfectada(original.getIdCuentaAfectada());
        reversa.setCveUsuarioAplicacion(usuario);
        reversa.setFAplicacion(LocalDate.now());

        return reversa;
    }

    private Long generarProximoIdMovimiento(String cveGpoEmpresa, String cveEmpresa) {
        return movimientoRepository.findNextId(cveGpoEmpresa, cveEmpresa);
    }
}