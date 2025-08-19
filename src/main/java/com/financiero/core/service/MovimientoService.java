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
import java.util.Map;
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

    /**
     * Obtiene resumen de estados de movimientos (incluye pre-movimientos)
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerResumenEstados(String cveGpoEmpresa, String cveEmpresa) {
        List<Map<String, Object>> estadosData = new ArrayList<>();
        
        // Obtener conteos de pre-movimientos
        Long countPreNP = preMovimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "NP");
        Long countPrePV = preMovimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PV");
        Long countPrePR = preMovimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PR");
        Long countPreCA = preMovimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "CA");
        
        // Obtener conteos de movimientos
        Long countMovPV = movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PV");
        Long countMovPR = movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PR");
        Long countMovCA = movimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "CA");
        
        // Obtener importes totales
        BigDecimal importePreNP = preMovimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "NP") != null 
            ? preMovimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "NP") : BigDecimal.ZERO;
        BigDecimal importeMovPR = movimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "PR") != null 
            ? movimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "PR") : BigDecimal.ZERO;
        
        // Estado NP - No Procesados (solo pre-movimientos)
        Map<String, Object> estadoNP = new java.util.HashMap<>();
        estadoNP.put("estado", "NP");
        estadoNP.put("nombre", "No Procesado");
        estadoNP.put("descripcion", "Pre-movimientos recién creados, no afectan saldos");
        estadoNP.put("conteoPreMovimientos", countPreNP);
        estadoNP.put("conteoMovimientos", 0L);
        estadoNP.put("total", countPreNP);
        estadoNP.put("importeTotal", importePreNP);
        estadoNP.put("color", "#6b7280");
        estadoNP.put("icon", "fas fa-clock");
        estadoNP.put("reversible", true);
        estadoNP.put("afectaSaldo", false);
        estadosData.add(estadoNP);
        
        // Estado PV - Procesados Virtuales
        Map<String, Object> estadoPV = new java.util.HashMap<>();
        estadoPV.put("estado", "PV");
        estadoPV.put("nombre", "Procesado Virtual");
        estadoPV.put("descripcion", "Validados pero no definitivos, pueden revertirse");
        estadoPV.put("conteoPreMovimientos", countPrePV);
        estadoPV.put("conteoMovimientos", countMovPV);
        estadoPV.put("total", countPrePV + countMovPV);
        estadoPV.put("importeTotal", BigDecimal.ZERO); // Los PV no afectan saldos aún
        estadoPV.put("color", "#f59e0b");
        estadoPV.put("icon", "fas fa-hourglass-half");
        estadoPV.put("reversible", true);
        estadoPV.put("afectaSaldo", false);
        estadosData.add(estadoPV);
        
        // Estado PR - Procesados Reales  
        Map<String, Object> estadoPR = new java.util.HashMap<>();
        estadoPR.put("estado", "PR");
        estadoPR.put("nombre", "Procesado Real");
        estadoPR.put("descripcion", "Definitivos, SÍ afectan saldos, solo cancelables");
        estadoPR.put("conteoPreMovimientos", countPrePR);
        estadoPR.put("conteoMovimientos", countMovPR);
        estadoPR.put("total", countPrePR + countMovPR);
        estadoPR.put("importeTotal", importeMovPR);
        estadoPR.put("color", "#10b981");
        estadoPR.put("icon", "fas fa-check-circle");
        estadoPR.put("reversible", false);
        estadoPR.put("afectaSaldo", true);
        estadosData.add(estadoPR);
        
        // Estado CA - Cancelados
        Map<String, Object> estadoCA = new java.util.HashMap<>();
        estadoCA.put("estado", "CA");
        estadoCA.put("nombre", "Cancelado");
        estadoCA.put("descripcion", "Anulados formalmente, irreversibles");
        estadoCA.put("conteoPreMovimientos", countPreCA);
        estadoCA.put("conteoMovimientos", countMovCA);
        estadoCA.put("total", countPreCA + countMovCA);
        estadoCA.put("importeTotal", BigDecimal.ZERO); // Los cancelados no tienen impacto neto
        estadoCA.put("color", "#ef4444");
        estadoCA.put("icon", "fas fa-times-circle");
        estadoCA.put("reversible", false);
        estadoCA.put("afectaSaldo", false);
        estadosData.add(estadoCA);
        
        return estadosData;
    }

    /**
     * Obtiene lista combinada de pre-movimientos y movimientos para estados de movimientos
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerEstadosMovimientosCombinados(String cveGpoEmpresa, String cveEmpresa) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        
        // Obtener pre-movimientos
        List<PfinPreMovimiento> preMovimientos = preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresa(cveGpoEmpresa, cveEmpresa);
        
        for (PfinPreMovimiento pre : preMovimientos) {
            Map<String, Object> item = new java.util.HashMap<>();
            item.put("idMovimiento", null);
            item.put("idPreMovimiento", pre.getIdPreMovimiento());
            item.put("idCuenta", pre.getIdCuenta());
            item.put("cveOperacion", pre.getCveOperacion());
            item.put("impNeto", pre.getImpNeto());
            item.put("sitMovimiento", pre.getSitPreMovimiento());
            item.put("fOperacion", pre.getFOperacion());
            item.put("txNota", pre.getTxNota());
            item.put("cveUsuario", pre.getCveUsuario());
            item.put("tipo", "PRE_MOVIMIENTO");
            resultado.add(item);
        }
        
        // Obtener movimientos
        List<PfinMovimiento> movimientos = movimientoRepository.findByCveGpoEmpresaAndCveEmpresa(cveGpoEmpresa, cveEmpresa);
        
        for (PfinMovimiento mov : movimientos) {
            Map<String, Object> item = new java.util.HashMap<>();
            item.put("idMovimiento", mov.getIdMovimiento());
            item.put("idPreMovimiento", mov.getIdPreMovimiento());
            item.put("idCuenta", mov.getIdCuenta());
            item.put("cveOperacion", mov.getCveOperacion());
            item.put("impNeto", mov.getImpNeto());
            item.put("sitMovimiento", mov.getSitMovimiento());
            item.put("fOperacion", mov.getFOperacion());
            item.put("txNota", mov.getTxNota());
            item.put("cveUsuario", mov.getCveUsuario());
            item.put("tipo", "MOVIMIENTO");
            resultado.add(item);
        }
        
        return resultado;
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