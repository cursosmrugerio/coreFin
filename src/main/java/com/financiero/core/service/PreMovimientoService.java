package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import com.financiero.core.repository.PfinCatOperacionConceptoRepositoryMinimal;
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
 * Servicio de negocio para gestión de pre-movimientos (intenciones de transacción).
 * Implementa la lógica completa del Core Financiero para el manejo de transacciones
 * que aún no afectan saldos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PreMovimientoService {

    private final PfinPreMovimientoRepository preMovimientoRepository;
    private final PfinPreMovimientoDetRepository preMovimientoDetRepository;
    private final PfinCatOperacionRepository operacionRepository;
    private final PfinCatConceptoRepository conceptoRepository;
    private final PfinCatOperacionConceptoRepositoryMinimal operacionConceptoRepository;
    private final PfinParametroRepository parametroRepository;
    private final ParametroService parametroService;
    private final CalendarioService calendarioService;

    /**
     * Crea un nuevo pre-movimiento con validaciones completas
     * @param bGeneraAutomatico si debe generar conceptos automáticamente (DEFAULT: true)
     */
    public PfinPreMovimiento crearPreMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                               PfinPreMovimiento preMovimiento,
                                               Boolean bGeneraAutomatico) {
        log.info("Creando pre-movimiento para cuenta: {}, operacion: {}, importe: {}", 
                preMovimiento.getIdCuenta(), preMovimiento.getCveOperacion(), preMovimiento.getImpNeto());

        // Validaciones básicas
        validarDatosBasicos(preMovimiento);

        // Asignar clave compuesta
        preMovimiento.setCveGpoEmpresa(cveGpoEmpresa);
        preMovimiento.setCveEmpresa(cveEmpresa);

        // Generar ID único
        if (preMovimiento.getIdPreMovimiento() == null) {
            preMovimiento.setIdPreMovimiento(generarProximoId(cveGpoEmpresa, cveEmpresa));
        }

        // Validar operación existe y está activa
        PfinCatOperacion operacion = validarOperacion(cveGpoEmpresa, cveEmpresa, preMovimiento.getCveOperacion());
        
        // Validar fecha de operación contra fecha del sistema
        validarFechaOperacion(cveGpoEmpresa, cveEmpresa, preMovimiento.getFOperacion());
        
        // Establecer fecha de liquidación si no se proporcionó
        if (preMovimiento.getFLiquidacion() == null) {
            preMovimiento.setFLiquidacion(calcularFechaLiquidacion(cveGpoEmpresa, cveEmpresa, preMovimiento.getFOperacion()));
        }

        // Establecer estado inicial
        preMovimiento.setSitPreMovimiento("NP");
        preMovimiento.setFhRegistro(LocalDateTime.now());

        // Guardar pre-movimiento
        PfinPreMovimiento savedPreMovimiento = preMovimientoRepository.save(preMovimiento);

        // Generar conceptos automáticamente SOLO si se solicita (parámetro del documento)
        if (Boolean.TRUE.equals(bGeneraAutomatico)) {
            List<PfinPreMovimientoDet> conceptos = generarConceptosAutomaticos(savedPreMovimiento, operacion);
            if (!conceptos.isEmpty()) {
                preMovimientoDetRepository.saveAll(conceptos);
                
                // Validar cuadre de conceptos si existen
                validarCuadreConceptos(savedPreMovimiento, conceptos);
            }
        }

        log.info("Pre-movimiento creado exitosamente con ID: {}", savedPreMovimiento.getIdPreMovimiento());
        return savedPreMovimiento;
    }

    /**
     * Crea un nuevo pre-movimiento con generación automática de conceptos (DEFAULT)
     * Mantiene compatibilidad hacia atrás
     */
    public PfinPreMovimiento crearPreMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                               PfinPreMovimiento preMovimiento) {
        return crearPreMovimiento(cveGpoEmpresa, cveEmpresa, preMovimiento, true);
    }

    /**
     * Actualiza un pre-movimiento existente
     */
    public PfinPreMovimiento actualizarPreMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                                    Long idPreMovimiento, PfinPreMovimiento preMovimientoActualizado) {
        
        PfinPreMovimiento preMovimientoExistente = obtenerPreMovimientoPorId(cveGpoEmpresa, cveEmpresa, idPreMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Pre-movimiento no encontrado: " + idPreMovimiento));

        // Verificar que se puede modificar
        if (!preMovimientoExistente.puedeModificarse()) {
            throw new CoreFinancieroException("El pre-movimiento no puede modificarse en estado: " + 
                                            preMovimientoExistente.getSitPreMovimiento());
        }

        // Actualizar campos permitidos
        preMovimientoExistente.setImpNeto(preMovimientoActualizado.getImpNeto());
        preMovimientoExistente.setTxNota(preMovimientoActualizado.getTxNota());
        preMovimientoExistente.setTxReferencia(preMovimientoActualizado.getTxReferencia());
        preMovimientoExistente.setFLiquidacion(preMovimientoActualizado.getFLiquidacion());

        return preMovimientoRepository.save(preMovimientoExistente);
    }

    /**
     * Agregar concepto manual a un pre-movimiento
     */
    public PfinPreMovimientoDet agregarConcepto(String cveGpoEmpresa, String cveEmpresa, 
                                               Long idPreMovimiento, PfinPreMovimientoDet concepto) {
        
        PfinPreMovimiento preMovimiento = obtenerPreMovimientoPorId(cveGpoEmpresa, cveEmpresa, idPreMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Pre-movimiento no encontrado: " + idPreMovimiento));

        if (!preMovimiento.puedeModificarse()) {
            throw new CoreFinancieroException("No se pueden agregar conceptos en estado: " + 
                                            preMovimiento.getSitPreMovimiento());
        }

        // Validar que el concepto no exista
        if (preMovimientoDetRepository.existsByCveGpoEmpresaAndCveEmpresaAndIdPreMovimientoAndCveConcepto(
                cveGpoEmpresa, cveEmpresa, idPreMovimiento, concepto.getCveConcepto())) {
            throw new CoreFinancieroException("El concepto ya existe en este pre-movimiento: " + concepto.getCveConcepto());
        }

        // Validar que el concepto existe y está activo
        validarConcepto(cveGpoEmpresa, cveEmpresa, concepto.getCveConcepto());

        // Asignar clave compuesta
        concepto.setCveGpoEmpresa(cveGpoEmpresa);
        concepto.setCveEmpresa(cveEmpresa);
        concepto.setIdPreMovimiento(idPreMovimiento);
        concepto.setFCreacion(LocalDate.now());

        return preMovimientoDetRepository.save(concepto);
    }

    /**
     * Cambiar estado de un pre-movimiento
     */
    public PfinPreMovimiento cambiarEstado(String cveGpoEmpresa, String cveEmpresa, 
                                          Long idPreMovimiento, String nuevoEstado, String usuario) {
        
        PfinPreMovimiento preMovimiento = obtenerPreMovimientoPorId(cveGpoEmpresa, cveEmpresa, idPreMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Pre-movimiento no encontrado: " + idPreMovimiento));

        // Validar transición de estado
        if (!preMovimiento.puedeTransicionarA(nuevoEstado)) {
            throw new CoreFinancieroException(String.format("No se puede cambiar de estado %s a %s", 
                                            preMovimiento.getSitPreMovimiento(), nuevoEstado));
        }

        // Validaciones específicas por estado
        switch (nuevoEstado) {
            case "PV":
                validarParaProcesarVirtual(preMovimiento);
                preMovimiento.setFhActivacion(LocalDateTime.now());
                break;
            case "PR":
                validarParaProcesarReal(preMovimiento);
                preMovimiento.setFhActivacion(LocalDateTime.now());
                break;
            case "CA":
                preMovimiento.setCveUsuarioCancela(usuario);
                break;
        }

        preMovimiento.setSitPreMovimiento(nuevoEstado);
        
        log.info("Pre-movimiento {} cambió de estado a: {}", idPreMovimiento, nuevoEstado);
        return preMovimientoRepository.save(preMovimiento);
    }

    /**
     * Obtener pre-movimiento por ID
     */
    @Transactional(readOnly = true)
    public Optional<PfinPreMovimiento> obtenerPreMovimientoPorId(String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento) {
        return preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(cveGpoEmpresa, cveEmpresa, idPreMovimiento);
    }

    /**
     * Obtener pre-movimiento con conceptos
     */
    @Transactional(readOnly = true)
    public Optional<PfinPreMovimiento> obtenerPreMovimientoConConceptos(String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento) {
        return preMovimientoRepository.findWithConceptos(cveGpoEmpresa, cveEmpresa, idPreMovimiento);
    }

    /**
     * Listar pre-movimientos con filtros
     */
    @Transactional(readOnly = true)
    public Page<PfinPreMovimiento> listarPreMovimientos(String cveGpoEmpresa, String cveEmpresa,
                                                       String estado, Long idCuenta, 
                                                       LocalDate fechaInicio, LocalDate fechaFin,
                                                       Pageable pageable) {
        return preMovimientoRepository.findWithFilters(cveGpoEmpresa, cveEmpresa, estado, idCuenta, 
                                                      fechaInicio, fechaFin, pageable);
    }

    /**
     * Obtener pre-movimientos pendientes de procesamiento
     */
    @Transactional(readOnly = true)
    public List<PfinPreMovimiento> obtenerPendientesDeProcesamientos(String cveGpoEmpresa, String cveEmpresa) {
        return preMovimientoRepository.findNoProcesados(cveGpoEmpresa, cveEmpresa);
    }

    /**
     * Validar consistencia de conceptos
     */
    @Transactional(readOnly = true)
    public boolean validarConsistenciaConceptos(String cveGpoEmpresa, String cveEmpresa, Long idPreMovimiento) {
        PfinPreMovimiento preMovimiento = obtenerPreMovimientoPorId(cveGpoEmpresa, cveEmpresa, idPreMovimiento)
                .orElseThrow(() -> new CoreFinancieroException("Pre-movimiento no encontrado: " + idPreMovimiento));
        
        BigDecimal totalConceptos = preMovimientoDetRepository.sumImportesByPreMovimiento(cveGpoEmpresa, cveEmpresa, idPreMovimiento);
        
        return preMovimiento.getImpNeto().compareTo(totalConceptos) == 0;
    }

    /**
     * Cancelar pre-movimiento
     */
    public PfinPreMovimiento cancelarPreMovimiento(String cveGpoEmpresa, String cveEmpresa, 
                                                  Long idPreMovimiento, String usuario, String motivo) {
        
        PfinPreMovimiento preMovimiento = cambiarEstado(cveGpoEmpresa, cveEmpresa, idPreMovimiento, "CA", usuario);
        
        // Agregar motivo de cancelación en las notas
        if (motivo != null && !motivo.trim().isEmpty()) {
            String notaActual = preMovimiento.getTxNota() != null ? preMovimiento.getTxNota() : "";
            preMovimiento.setTxNota(notaActual + " [CANCELADO: " + motivo + "]");
            preMovimiento = preMovimientoRepository.save(preMovimiento);
        }
        
        log.info("Pre-movimiento {} cancelado por usuario: {} con motivo: {}", idPreMovimiento, usuario, motivo);
        return preMovimiento;
    }

    /**
     * Obtener estadísticas de pre-movimientos
     */
    @Transactional(readOnly = true)
    public Object[] obtenerEstadisticasPorFecha(String cveGpoEmpresa, String cveEmpresa, 
                                               LocalDate fechaInicio, LocalDate fechaFin) {
        return new Object[]{
            preMovimientoRepository.getEstadisticasPorFecha(cveGpoEmpresa, cveEmpresa, fechaInicio, fechaFin),
            preMovimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "NP"),
            preMovimientoRepository.countByEstado(cveGpoEmpresa, cveEmpresa, "PV"),
            preMovimientoRepository.sumImportesByEstado(cveGpoEmpresa, cveEmpresa, "NP")
        };
    }
    
    /**
     * Crear pre-movimiento usando fecha del sistema como fecha de operación
     */
    public PfinPreMovimiento crearPreMovimientoConFechaSistema(String cveGpoEmpresa, String cveEmpresa,
                                                              PfinPreMovimiento preMovimiento) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        preMovimiento.setFOperacion(fechaSistema);
        
        return crearPreMovimiento(cveGpoEmpresa, cveEmpresa, preMovimiento);
    }
    
    /**
     * Obtiene información del estado del sistema para la empresa
     */
    @Transactional(readOnly = true)
    public InformacionSistema obtenerInformacionSistema(String cveGpoEmpresa, String cveEmpresa) {
        ParametroService.EstadoSistema estadoSistema = parametroService.obtenerEstadoSistema(cveGpoEmpresa, cveEmpresa);
        CalendarioService.InformacionCalendario infoCalendario = calendarioService.obtenerInformacionCalendario(cveGpoEmpresa, cveEmpresa);
        
        return InformacionSistema.builder()
                .fechaSistema(estadoSistema.getFechaSistema())
                .fechaReal(estadoSistema.getFechaReal())
                .diferenciaDias(estadoSistema.getDiferenciaDias())
                .puedeOperar(estadoSistema.isPuedeOperar() && infoCalendario.isPuedeOperar())
                .esDiaHabil(infoCalendario.isEsDiaHabil())
                .proximoDiaHabil(infoCalendario.getProximoDiaHabil())
                .modoOperacion(estadoSistema.getModoOperacion())
                .build();
    }
    
    /**
     * Valida si se pueden crear pre-movimientos en el estado actual del sistema
     */
    @Transactional(readOnly = true)
    public boolean puedeCrearPreMovimientos(String cveGpoEmpresa, String cveEmpresa) {
        InformacionSistema info = obtenerInformacionSistema(cveGpoEmpresa, cveEmpresa);
        return info.isPuedeOperar() && info.isEsDiaHabil();
    }
    
    /**
     * Obtener fecha de liquidación recomendada para una operación
     */
    @Transactional(readOnly = true)
    public LocalDate obtenerFechaLiquidacionRecomendada(String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        
        // Por defecto, T+0 (mismo día) si es hábil, sino próximo día hábil
        LocalDate fechaRecomendada = calendarioService.esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema) ? 
            fechaSistema : calendarioService.obtenerProximoDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema);
            
        // Aquí se podría implementar lógica específica por tipo de operación
        // Por ejemplo: instrumentos de renta fija T+2, divisas T+2, etc.
        
        return fechaRecomendada;
    }

    // ============ MÉTODOS PRIVADOS DE VALIDACIÓN ============

    private void validarDatosBasicos(PfinPreMovimiento preMovimiento) {
        if (preMovimiento.getIdCuenta() == null) {
            throw new CoreFinancieroException("ID de cuenta es requerido");
        }
        
        if (preMovimiento.getCveOperacion() == null || preMovimiento.getCveOperacion().trim().isEmpty()) {
            throw new CoreFinancieroException("Clave de operación es requerida");
        }
        
        if (preMovimiento.getImpNeto() == null || preMovimiento.getImpNeto().compareTo(BigDecimal.ZERO) == 0) {
            throw new CoreFinancieroException("Importe neto debe ser diferente de cero");
        }
        
        if (preMovimiento.getFOperacion() == null) {
            throw new CoreFinancieroException("Fecha de operación es requerida");
        }
        
        if (preMovimiento.getCveUsuario() == null || preMovimiento.getCveUsuario().trim().isEmpty()) {
            throw new CoreFinancieroException("Usuario es requerido");
        }
    }

    private PfinCatOperacion validarOperacion(String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        return operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion)
                .orElseThrow(() -> new CoreFinancieroException("Operación no encontrada o inactiva: " + cveOperacion));
    }

    private void validarConcepto(String cveGpoEmpresa, String cveEmpresa, String cveConcepto) {
        if (!conceptoRepository.existsByCveGpoEmpresaAndCveEmpresaAndCveConcepto(cveGpoEmpresa, cveEmpresa, cveConcepto)) {
            throw new CoreFinancieroException("Concepto no encontrado o inactivo: " + cveConcepto);
        }
    }

    private Long generarProximoId(String cveGpoEmpresa, String cveEmpresa) {
        return preMovimientoRepository.findNextId(cveGpoEmpresa, cveEmpresa);
    }

    private LocalDate calcularFechaLiquidacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaOperacion) {
        // Por defecto, usar la misma fecha de operación si es día hábil
        if (calendarioService.esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaOperacion)) {
            return fechaOperacion;
        } else {
            // Si no es día hábil, usar el próximo día hábil
            return calendarioService.obtenerProximoDiaHabil(cveGpoEmpresa, cveEmpresa, fechaOperacion);
        }
    }
    
    /**
     * Valida que la fecha de operación sea consistente con la fecha del sistema
     */
    private void validarFechaOperacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaOperacion) {
        if (!calendarioService.validarFechaOperacion(cveGpoEmpresa, cveEmpresa, fechaOperacion)) {
            LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
            throw new CoreFinancieroException(String.format(
                "Fecha de operación inválida: %s. Fecha del sistema: %s. " +
                "La fecha de operación no puede ser futura ni más de 30 días atrás.",
                fechaOperacion, fechaSistema
            ));
        }
    }

    private List<PfinPreMovimientoDet> generarConceptosAutomaticos(PfinPreMovimiento preMovimiento, PfinCatOperacion operacion) {
        List<PfinCatOperacionConcepto> configuraciones = operacionConceptoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(preMovimiento.getCveGpoEmpresa(), 
                                                                preMovimiento.getCveEmpresa(), 
                                                                preMovimiento.getCveOperacion());

        List<PfinPreMovimientoDet> conceptos = new ArrayList<>();
        
        for (PfinCatOperacionConcepto config : configuraciones) {
            PfinPreMovimientoDet concepto = new PfinPreMovimientoDet();
            concepto.setCveGpoEmpresa(preMovimiento.getCveGpoEmpresa());
            concepto.setCveEmpresa(preMovimiento.getCveEmpresa());
            concepto.setIdPreMovimiento(preMovimiento.getIdPreMovimiento());
            concepto.setCveConcepto(config.getCveConcepto());
            concepto.setCveUsuarioCreacion(preMovimiento.getCveUsuario());
            concepto.setFCreacion(LocalDate.now());

            // Calcular importe según configuración
            BigDecimal importe = calcularImporteConcepto(preMovimiento.getImpNeto(), config);
            concepto.setImpConcepto(importe);

            if (config.getPorcentaje() != null && config.getPorcentaje().compareTo(BigDecimal.ZERO) > 0) {
                concepto.setPorcentaje(config.getPorcentaje());
                concepto.setImpBaseCalculo(preMovimiento.getImpNeto());
            }

            conceptos.add(concepto);
        }

        return conceptos;
    }

    private BigDecimal calcularImporteConcepto(BigDecimal importeTotal, PfinCatOperacionConcepto config) {
        if (config.getMontoFijo() != null && config.getMontoFijo().compareTo(BigDecimal.ZERO) > 0) {
            return config.getMontoFijo();
        }
        
        if (config.getPorcentaje() != null && config.getPorcentaje().compareTo(BigDecimal.ZERO) > 0) {
            return importeTotal.multiply(config.getPorcentaje()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        }
        
        // Si no hay configuración específica, usar el total (concepto principal)
        return importeTotal;
    }

    private void validarCuadreConceptos(PfinPreMovimiento preMovimiento, List<PfinPreMovimientoDet> conceptos) {
        BigDecimal totalConceptos = conceptos.stream()
                .map(PfinPreMovimientoDet::getImpConcepto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (preMovimiento.getImpNeto().compareTo(totalConceptos) != 0) {
            throw new CoreFinancieroException(String.format("Descuadre en conceptos: Esperado %s, Total conceptos: %s", 
                                            preMovimiento.getImpNeto(), totalConceptos));
        }
    }

    private void validarParaProcesarVirtual(PfinPreMovimiento preMovimiento) {
        // Validar que tenga conceptos
        Long countConceptos = preMovimientoDetRepository.countByPreMovimiento(
                preMovimiento.getCveGpoEmpresa(), 
                preMovimiento.getCveEmpresa(), 
                preMovimiento.getIdPreMovimiento());
        
        if (countConceptos == 0) {
            throw new CoreFinancieroException("El pre-movimiento debe tener al menos un concepto para procesar");
        }

        // Validar cuadre de conceptos
        if (!validarConsistenciaConceptos(preMovimiento.getCveGpoEmpresa(), 
                                        preMovimiento.getCveEmpresa(), 
                                        preMovimiento.getIdPreMovimiento())) {
            throw new CoreFinancieroException("Los conceptos no cuadran con el importe neto");
        }
    }

    private void validarParaProcesarReal(PfinPreMovimiento preMovimiento) {
        validarParaProcesarVirtual(preMovimiento);
        
        // Validaciones adicionales para procesamiento real
        if (preMovimiento.getFLiquidacion().isBefore(LocalDate.now())) {
            throw new CoreFinancieroException("La fecha de liquidación no puede ser anterior a hoy");
        }
    }
    
    /**
     * Clase para representar información completa del sistema
     */
    @lombok.Builder
    @lombok.Data
    public static class InformacionSistema {
        private LocalDate fechaSistema;
        private LocalDate fechaReal;
        private int diferenciaDias;
        private boolean puedeOperar;
        private boolean esDiaHabil;
        private LocalDate proximoDiaHabil;
        private String modoOperacion;
    }
}