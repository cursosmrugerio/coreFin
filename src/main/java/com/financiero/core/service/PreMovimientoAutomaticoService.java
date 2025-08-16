package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import com.financiero.core.util.FormulaCalculoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio especializado para la generación automática de pre-movimientos
 * basado en plantillas de configuración operación-concepto.
 * 
 * Implementa exactamente la funcionalidad especificada en el documento
 * mejora-relacion-operacion-concepto.md
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PreMovimientoAutomaticoService {

    private final PfinPreMovimientoRepository preMovimientoRepository;
    private final PfinPreMovimientoDetRepository preMovimientoDetRepository;
    private final PfinCatOperacionRepository operacionRepository;
    private final PfinCatConceptoRepository conceptoRepository;
    private final PfinCatOperacionConceptoRepositoryMinimal operacionConceptoRepository;
    private final FormulaCalculoValidator formulaValidator;
    private final PreMovimientoService preMovimientoService;
    private final ParametroService parametroService;
    private final CalendarioService calendarioService;

    /**
     * Implementación del pGeneraPreMovtoAutomatico especificado en el documento.
     * Crea un pre-movimiento completo con todos sus conceptos automáticamente.
     * 
     * @param cveGpoEmpresa grupo de empresa
     * @param cveEmpresa empresa  
     * @param cveOperacion tipo de operación (ej: FACTURA_VENTA, PAGO_PRESTAMO)
     * @param idCuenta cuenta del cliente
     * @param impTotal importe total de la operación
     * @param fLiquidacion fecha de liquidación
     * @param cveUsuario usuario que crea la operación
     * @return pre-movimiento creado con todos sus conceptos
     */
    public PfinPreMovimiento pGeneraPreMovtoAutomatico(
            String cveGpoEmpresa,
            String cveEmpresa,
            String cveOperacion,
            Long idCuenta,
            BigDecimal impTotal,
            LocalDate fLiquidacion,
            String cveUsuario) {
        
        log.info("Iniciando generación automática - Operación: {}, Cuenta: {}, Importe: {}", 
                cveOperacion, idCuenta, impTotal);

        try {
            // 1. Validar que existe configuración para la operación
            List<PfinCatOperacionConcepto> configuraciones = obtenerConfiguracionOperacion(
                    cveGpoEmpresa, cveEmpresa, cveOperacion);
            
            if (configuraciones.isEmpty()) {
                throw new CoreFinancieroException(
                    "No existe configuración automática para operación: " + cveOperacion);
            }

            // 2. Crear el pre-movimiento principal (sin conceptos automáticos por ahora)
            PfinPreMovimiento preMovimiento = crearPreMovimientoPrincipal(
                    cveGpoEmpresa, cveEmpresa, idCuenta, cveOperacion, 
                    impTotal, fLiquidacion, cveUsuario);

            // 3. Generar conceptos automáticamente según configuración
            List<PfinPreMovimientoDet> conceptosGenerados = generarConceptosSegunConfiguracion(
                    preMovimiento, configuraciones, impTotal);

            // 4. Validar cuadre de importes
            validarCuadreConceptos(preMovimiento, conceptosGenerados);

            // 5. Guardar conceptos generados
            preMovimientoDetRepository.saveAll(conceptosGenerados);

            log.info("Pre-movimiento automático creado exitosamente - ID: {}, Conceptos: {}", 
                    preMovimiento.getIdPreMovimiento(), conceptosGenerados.size());

            return preMovimiento;

        } catch (Exception e) {
            log.error("Error generando pre-movimiento automático para operación {}: {}", 
                    cveOperacion, e.getMessage());
            throw new CoreFinancieroException("Error en generación automática: " + e.getMessage(), e);
        }
    }

    /**
     * Genera conceptos automáticamente para un pre-movimiento existente
     * usando la configuración de la operación
     */
    public List<PfinPreMovimientoDet> generarConceptosAutomaticos(PfinPreMovimiento preMovimiento) {
        List<PfinCatOperacionConcepto> configuraciones = obtenerConfiguracionOperacion(
                preMovimiento.getCveGpoEmpresa(), 
                preMovimiento.getCveEmpresa(), 
                preMovimiento.getCveOperacion());

        return generarConceptosSegunConfiguracion(preMovimiento, configuraciones, preMovimiento.getImpNeto());
    }

    /**
     * Valida que una operación tenga configuración automática completa
     */
    @Transactional(readOnly = true)
    public boolean tieneConfiguracionAutomatica(String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        List<PfinCatOperacionConcepto> configuraciones = operacionConceptoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);
        
        return !configuraciones.isEmpty() && 
               configuraciones.stream().anyMatch(PfinCatOperacionConcepto::esObligatorio);
    }

    /**
     * Obtiene la configuración completa de una operación como DTOs
     */
    @Transactional(readOnly = true)
    public List<ConfiguracionConcepto> obtenerConfiguracionOperacionDTO(String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        List<PfinCatOperacionConcepto> configuraciones = operacionConceptoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion);

        return configuraciones.stream()
                .filter(PfinCatOperacionConcepto::isActivo)
                .sorted(Comparator.comparing(PfinCatOperacionConcepto::getOrden))
                .map(this::convertirAConfiguracionConcepto)
                .collect(Collectors.toList());
    }

    /**
     * Valida la configuración de una operación
     */
    @Transactional(readOnly = true)
    public ResultadoValidacion validarConfiguracionOperacion(String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        try {
            List<PfinCatOperacionConcepto> configuraciones = obtenerConfiguracionOperacion(
                    cveGpoEmpresa, cveEmpresa, cveOperacion);

            List<String> errores = new ArrayList<>();
            List<String> advertencias = new ArrayList<>();

            // Validar que existen conceptos
            if (configuraciones.isEmpty()) {
                errores.add("No existe configuración para la operación " + cveOperacion);
                return new ResultadoValidacion(false, errores, advertencias);
            }

            // Validar conceptos obligatorios
            boolean tieneObligatorios = configuraciones.stream()
                    .anyMatch(PfinCatOperacionConcepto::esObligatorio);
            
            if (!tieneObligatorios) {
                advertencias.add("La operación no tiene conceptos obligatorios configurados");
            }

            // Validar fórmulas
            for (PfinCatOperacionConcepto config : configuraciones) {
                if (config.tieneFormula() && 
                    !formulaValidator.validarSintaxisFormula(config.getFormulaCalculo())) {
                    errores.add("Fórmula inválida en concepto " + config.getCveConcepto() + 
                               ": " + config.getFormulaCalculo());
                }
            }

            // Validar cuadre de porcentajes (solo advertencia)
            BigDecimal totalPorcentajes = configuraciones.stream()
                    .filter(c -> c.tienePorcentaje() && !c.tieneFormula())
                    .map(PfinCatOperacionConcepto::getPorcentaje)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalPorcentajes.compareTo(new BigDecimal("100")) != 0) {
                advertencias.add("Los porcentajes no suman 100%. Total: " + totalPorcentajes + "%");
            }

            return new ResultadoValidacion(errores.isEmpty(), errores, advertencias);

        } catch (Exception e) {
            return new ResultadoValidacion(false, 
                    Arrays.asList("Error validando configuración: " + e.getMessage()), 
                    new ArrayList<>());
        }
    }

    // ============ MÉTODOS PRIVADOS ============

    private List<PfinCatOperacionConcepto> obtenerConfiguracionOperacion(
            String cveGpoEmpresa, String cveEmpresa, String cveOperacion) {
        
        return operacionConceptoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(cveGpoEmpresa, cveEmpresa, cveOperacion)
                .stream()
                .filter(PfinCatOperacionConcepto::isActivo)
                .filter(PfinCatOperacionConcepto::esAutomatico)
                .sorted(Comparator.comparing(PfinCatOperacionConcepto::getOrden))
                .collect(Collectors.toList());
    }

    private PfinPreMovimiento crearPreMovimientoPrincipal(
            String cveGpoEmpresa, String cveEmpresa, Long idCuenta, String cveOperacion,
            BigDecimal impTotal, LocalDate fLiquidacion, String cveUsuario) {

        // Crear pre-movimiento usando el servicio existente (sin generación automática)
        PfinPreMovimiento preMovimiento = new PfinPreMovimiento();
        preMovimiento.setCveGpoEmpresa(cveGpoEmpresa);
        preMovimiento.setCveEmpresa(cveEmpresa);
        preMovimiento.setIdCuenta(idCuenta);
        preMovimiento.setCveOperacion(cveOperacion);
        preMovimiento.setImpNeto(impTotal);
        preMovimiento.setFLiquidacion(fLiquidacion);
        preMovimiento.setCveUsuario(cveUsuario);
        
        // Usar fecha del sistema como fecha de operación
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        preMovimiento.setFOperacion(fechaSistema);

        // Llamar al servicio existente pero SIN generación automática de conceptos
        return preMovimientoService.crearPreMovimiento(cveGpoEmpresa, cveEmpresa, preMovimiento, false);
    }

    private List<PfinPreMovimientoDet> generarConceptosSegunConfiguracion(
            PfinPreMovimiento preMovimiento, 
            List<PfinCatOperacionConcepto> configuraciones,
            BigDecimal montoTotal) {

        List<PfinPreMovimientoDet> conceptos = new ArrayList<>();
        Map<String, BigDecimal> contextoPrevio = new HashMap<>();
        BigDecimal montoAcumulado = BigDecimal.ZERO;
        
        // Procesar conceptos en orden
        for (PfinCatOperacionConcepto config : configuraciones) {
            PfinPreMovimientoDet concepto = crearConceptoDesdeConfiguracion(
                    preMovimiento, config, montoTotal, contextoPrevio);
            
            conceptos.add(concepto);
            contextoPrevio.put(config.getCveConcepto(), concepto.getImpConcepto());
            montoAcumulado = montoAcumulado.add(concepto.getImpConcepto());
        }

        // Ajustar último concepto para cuadrar exactamente (como especifica el documento)
        if (!conceptos.isEmpty() && montoAcumulado.compareTo(montoTotal) != 0) {
            PfinPreMovimientoDet ultimoConcepto = conceptos.get(conceptos.size() - 1);
            BigDecimal ajuste = montoTotal.subtract(montoAcumulado).add(ultimoConcepto.getImpConcepto());
            ultimoConcepto.setImpConcepto(ajuste);
            
            log.debug("Ajuste aplicado al último concepto {}: {}", 
                    ultimoConcepto.getCveConcepto(), ajuste);
        }

        return conceptos;
    }

    private PfinPreMovimientoDet crearConceptoDesdeConfiguracion(
            PfinPreMovimiento preMovimiento,
            PfinCatOperacionConcepto config,
            BigDecimal montoTotal,
            Map<String, BigDecimal> contextoPrevio) {

        PfinPreMovimientoDet concepto = new PfinPreMovimientoDet();
        concepto.setCveGpoEmpresa(preMovimiento.getCveGpoEmpresa());
        concepto.setCveEmpresa(preMovimiento.getCveEmpresa());
        concepto.setIdPreMovimiento(preMovimiento.getIdPreMovimiento());
        concepto.setCveConcepto(config.getCveConcepto());
        concepto.setCveUsuarioCreacion(preMovimiento.getCveUsuario());
        concepto.setFCreacion(LocalDate.now());

        // Calcular importe según configuración
        BigDecimal importe = calcularImporteConcepto(config, montoTotal, contextoPrevio);
        concepto.setImpConcepto(importe);

        // Establecer información de cálculo
        if (config.tienePorcentaje()) {
            concepto.setPorcentaje(config.getPorcentaje());
            concepto.setImpBaseCalculo(montoTotal);
        }

        // Agregar nota explicativa
        String nota = generarNotaConcepto(config, importe, montoTotal);
        concepto.setTxNota(nota);

        return concepto;
    }

    private BigDecimal calcularImporteConcepto(
            PfinCatOperacionConcepto config,
            BigDecimal montoTotal,
            Map<String, BigDecimal> contextoPrevio) {

        // 1. Si tiene fórmula, evaluarla
        if (config.tieneFormula()) {
            try {
                // Agregar el total al contexto
                Map<String, BigDecimal> contextoCompleto = new HashMap<>(contextoPrevio);
                contextoCompleto.put("TOTAL", montoTotal);
                contextoCompleto.put("SUBTOTAL", contextoPrevio.getOrDefault("SUBTOTAL", montoTotal));
                
                return formulaValidator.evaluarFormula(config.getFormulaCalculo(), contextoCompleto);
            } catch (Exception e) {
                log.warn("Error evaluando fórmula para concepto {}: {}. Usando cálculo básico.", 
                        config.getCveConcepto(), e.getMessage());
                return config.calcularMonto(montoTotal);
            }
        }

        // 2. Si no, usar el método básico de la entidad
        return config.calcularMonto(montoTotal);
    }

    private String generarNotaConcepto(PfinCatOperacionConcepto config, BigDecimal importe, BigDecimal montoTotal) {
        if (config.tieneFormula()) {
            return String.format("Calculado con fórmula: %s = %s", 
                    config.getFormulaCalculo(), importe);
        } else if (config.tienePorcentaje()) {
            return String.format("Calculado como %s%% de %s = %s", 
                    config.getPorcentaje(), montoTotal, importe);
        } else if (config.tieneMontoFijo()) {
            return String.format("Monto fijo configurado: %s", importe);
        } else {
            return "Concepto generado automáticamente";
        }
    }

    private void validarCuadreConceptos(PfinPreMovimiento preMovimiento, List<PfinPreMovimientoDet> conceptos) {
        BigDecimal totalConceptos = conceptos.stream()
                .map(PfinPreMovimientoDet::getImpConcepto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (preMovimiento.getImpNeto().compareTo(totalConceptos) != 0) {
            throw new CoreFinancieroException(String.format(
                    "Descuadre en conceptos automáticos: Esperado %s, Calculado %s, Diferencia %s", 
                    preMovimiento.getImpNeto(), 
                    totalConceptos,
                    preMovimiento.getImpNeto().subtract(totalConceptos)));
        }
    }

    private ConfiguracionConcepto convertirAConfiguracionConcepto(PfinCatOperacionConcepto config) {
        return ConfiguracionConcepto.builder()
                .cveConcepto(config.getCveConcepto())
                .esObligatorio(config.esObligatorio())
                .porcentaje(config.getPorcentaje())
                .montoFijo(config.getMontoFijo())
                .orden(config.getOrden())
                .formulaCalculo(config.getFormulaCalculo())
                .esAutomatico(config.esAutomatico())
                .build();
    }

    // ============ CLASES DE DATOS ============

    /**
     * Representa la configuración de un concepto
     */
    @lombok.Builder
    @lombok.Data
    public static class ConfiguracionConcepto {
        private String cveConcepto;
        private boolean esObligatorio;
        private BigDecimal porcentaje;
        private BigDecimal montoFijo;
        private Integer orden;
        private String formulaCalculo;
        private boolean esAutomatico;
    }

    /**
     * Resultado de validación de configuración
     */
    @lombok.AllArgsConstructor
    @lombok.Data
    public static class ResultadoValidacion {
        private boolean esValido;
        private List<String> errores;
        private List<String> advertencias;
    }
}