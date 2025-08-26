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
     * Obtiene los conceptos disponibles para configurar
     */
    public List<ConceptoDisponibleDTO> obtenerConceptosDisponibles(String cveGpoEmpresa, String cveEmpresa) {
        log.debug("Obteniendo conceptos disponibles para grupo: {}, empresa: {}", cveGpoEmpresa, cveEmpresa);
        
        List<PfinCatConcepto> conceptos = conceptoRepository.findConceptosActivos(cveGpoEmpresa, cveEmpresa);
        
        return conceptos.stream()
                .map(concepto -> ConceptoDisponibleDTO.builder()
                        .cveConcepto(concepto.getCveConcepto())
                        .descripcion(concepto.getDescConcepto() != null ? concepto.getDescConcepto() : "Sin descripción")
                        .activo("S".equals(concepto.getBActivo()))
                        .tipoConcepto(concepto.getTipoConcepto())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Guarda la configuración de conceptos para una operación
     */
    public void guardarConfiguracionOperacion(String cveGpoEmpresa, String cveEmpresa, String cveOperacion, 
            List<ConfiguracionConceptoRequestDTO> configuraciones) {
        
        log.info("Guardando configuración para operación: {} con {} conceptos", cveOperacion, configuraciones.size());
        
        // Validar que la operación existe
        Optional<PfinCatOperacion> operacion = operacionRepository.findById(
                new PfinCatOperacionId(cveGpoEmpresa, cveEmpresa, cveOperacion));
        
        if (operacion.isEmpty()) {
            throw new CoreFinancieroException("Operación no encontrada: " + cveOperacion);
        }
        
        // Validar configuraciones
        validarConfiguraciones(cveGpoEmpresa, cveEmpresa, configuraciones);
        
        // Eliminar configuraciones existentes
        List<PfinCatOperacionConcepto> existentes = operacionConceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(
                cveGpoEmpresa, cveEmpresa, cveOperacion);
        
        if (!existentes.isEmpty()) {
            operacionConceptoRepository.deleteAll(existentes);
            log.info("Eliminadas {} configuraciones existentes para {}", existentes.size(), cveOperacion);
        }
        
        // Crear nuevas configuraciones
        List<PfinCatOperacionConcepto> nuevasConfiguraciones = configuraciones.stream()
                .map(config -> crearConfiguracionConcepto(cveGpoEmpresa, cveEmpresa, cveOperacion, config))
                .collect(Collectors.toList());
        
        operacionConceptoRepository.saveAll(nuevasConfiguraciones);
        log.info("Guardadas {} nuevas configuraciones para {}", nuevasConfiguraciones.size(), cveOperacion);
    }

    /**
     * Prueba una configuración con un importe de ejemplo
     */
    public PruebaConfiguracionResponseDTO probarConfiguracionOperacion(String cveGpoEmpresa, String cveEmpresa, 
            String cveOperacion, BigDecimal importePrueba, List<ConfiguracionConceptoRequestDTO> configuraciones) {
        
        log.info("Probando configuración para {}: importe={}, conceptos={}", cveOperacion, importePrueba, configuraciones.size());
        
        List<ConceptoCalculadoDTO> conceptosCalculados = new ArrayList<>();
        BigDecimal totalCalculado = BigDecimal.ZERO;
        boolean esValido = true;
        List<String> mensajes = new ArrayList<>();
        
        // Ordenar configuraciones por orden
        List<ConfiguracionConceptoRequestDTO> configuracionesOrdenadas = configuraciones.stream()
                .sorted(Comparator.comparing(ConfiguracionConceptoRequestDTO::getOrden))
                .collect(Collectors.toList());
        
        // Mapa para almacenar valores calculados para uso en fórmulas
        Map<String, BigDecimal> valoresCalculados = new HashMap<>();
        valoresCalculados.put("TOTAL", importePrueba);
        
        for (ConfiguracionConceptoRequestDTO config : configuracionesOrdenadas) {
            try {
                ConceptoCalculadoDTO calculado = calcularConceptoPrueba(config, importePrueba, valoresCalculados);
                conceptosCalculados.add(calculado);
                
                if (calculado.isCalculoExitoso()) {
                    valoresCalculados.put(calculado.getCveConcepto(), calculado.getImporteCalculado());
                    totalCalculado = totalCalculado.add(calculado.getImporteCalculado());
                } else {
                    esValido = false;
                    mensajes.add("Error en " + calculado.getCveConcepto() + ": " + calculado.getMensajeError());
                }
                
            } catch (Exception e) {
                esValido = false;
                String error = "Error calculando " + config.getCveConcepto() + ": " + e.getMessage();
                mensajes.add(error);
                
                conceptosCalculados.add(ConceptoCalculadoDTO.builder()
                        .cveConcepto(config.getCveConcepto())
                        .orden(config.getOrden())
                        .tipoCalculo(config.getTipoCalculo())
                        .valor(config.getValor())
                        .calculoExitoso(false)
                        .mensajeError(error)
                        .importeCalculado(BigDecimal.ZERO)
                        .build());
            }
        }
        
        if (esValido) {
            mensajes.add("Configuración válida - Total calculado: $" + totalCalculado);
        }
        
        return PruebaConfiguracionResponseDTO.builder()
                .conceptos(conceptosCalculados)
                .totalCalculado(totalCalculado)
                .esValido(esValido)
                .mensajes(mensajes)
                .importeOriginal(importePrueba)
                .build();
    }

    /**
     * Valida una fórmula de cálculo
     */
    public ValidarFormulaResponseDTO validarFormula(String formula, List<String> conceptosDisponibles) {
        log.debug("Validando fórmula: {}", formula);
        
        try {
            boolean esValida = formulaValidator.validarSintaxisFormula(formula);
            java.util.Set<String> conceptosReferenciadosSet = formulaValidator.extraerConceptosReferenciados(formula);
            List<String> conceptosReferenciados = new ArrayList<>(conceptosReferenciadosSet);
            List<String> errores = new ArrayList<>();
            
            // Verificar que todos los conceptos referenciados estén disponibles
            for (String concepto : conceptosReferenciados) {
                if (!conceptosDisponibles.contains(concepto) && !"TOTAL".equals(concepto)) {
                    errores.add("Concepto no disponible: " + concepto);
                    esValida = false;
                }
            }
            
            String mensaje = esValida ? "Fórmula válida" : "Fórmula contiene errores";
            
            return ValidarFormulaResponseDTO.builder()
                    .esValida(esValida)
                    .mensaje(mensaje)
                    .errores(errores)
                    .conceptosReferenciados(conceptosReferenciados)
                    .formula(formula)
                    .build();
                    
        } catch (Exception e) {
            return ValidarFormulaResponseDTO.builder()
                    .esValida(false)
                    .mensaje("Error validando fórmula: " + e.getMessage())
                    .errores(Arrays.asList(e.getMessage()))
                    .conceptosReferenciados(new ArrayList<>())
                    .formula(formula)
                    .build();
        }
    }

    // ============ MÉTODOS PRIVADOS DE APOYO ============
    
    private void validarConfiguraciones(String cveGpoEmpresa, String cveEmpresa, 
            List<ConfiguracionConceptoRequestDTO> configuraciones) {
        
        Set<String> conceptosUsados = new HashSet<>();
        Set<Integer> ordenesUsados = new HashSet<>();
        
        for (ConfiguracionConceptoRequestDTO config : configuraciones) {
            // Validar concepto único
            if (conceptosUsados.contains(config.getCveConcepto())) {
                throw new CoreFinancieroException("Concepto duplicado: " + config.getCveConcepto());
            }
            conceptosUsados.add(config.getCveConcepto());
            
            // Validar orden único
            if (ordenesUsados.contains(config.getOrden())) {
                throw new CoreFinancieroException("Orden duplicado: " + config.getOrden());
            }
            ordenesUsados.add(config.getOrden());
            
            // Validar que el concepto existe
            Optional<PfinCatConcepto> concepto = conceptoRepository.findById(
                    new PfinCatConceptoId(cveGpoEmpresa, cveEmpresa, config.getCveConcepto()));
            
            if (concepto.isEmpty()) {
                throw new CoreFinancieroException("Concepto no encontrado: " + config.getCveConcepto());
            }
            
            // Validar tipo de cálculo y valor
            validarTipoCalculoYValor(config);
        }
    }
    
    private void validarTipoCalculoYValor(ConfiguracionConceptoRequestDTO config) {
        switch (config.getTipoCalculo().toUpperCase()) {
            case "PORCENTAJE":
                try {
                    BigDecimal porcentaje = new BigDecimal(config.getValor());
                    if (porcentaje.compareTo(BigDecimal.ZERO) < 0 || porcentaje.compareTo(new BigDecimal("100")) > 0) {
                        throw new CoreFinancieroException("Porcentaje debe estar entre 0 y 100 para concepto: " + config.getCveConcepto());
                    }
                } catch (NumberFormatException e) {
                    throw new CoreFinancieroException("Valor inválido para porcentaje en concepto: " + config.getCveConcepto());
                }
                break;
                
            case "MONTO_FIJO":
                try {
                    BigDecimal monto = new BigDecimal(config.getValor());
                    if (monto.compareTo(BigDecimal.ZERO) < 0) {
                        throw new CoreFinancieroException("Monto fijo no puede ser negativo para concepto: " + config.getCveConcepto());
                    }
                } catch (NumberFormatException e) {
                    throw new CoreFinancieroException("Valor inválido para monto fijo en concepto: " + config.getCveConcepto());
                }
                break;
                
            case "FORMULA":
                if (config.getFormulaCalculo() == null || config.getFormulaCalculo().trim().isEmpty()) {
                    throw new CoreFinancieroException("Fórmula de cálculo requerida para concepto: " + config.getCveConcepto());
                }
                break;
                
            default:
                throw new CoreFinancieroException("Tipo de cálculo inválido: " + config.getTipoCalculo());
        }
    }
    
    private PfinCatOperacionConcepto crearConfiguracionConcepto(String cveGpoEmpresa, String cveEmpresa, 
            String cveOperacion, ConfiguracionConceptoRequestDTO config) {
        
        PfinCatOperacionConcepto concepto = new PfinCatOperacionConcepto();
        
        // Configurar los campos de la clave primaria directamente
        concepto.setCveGpoEmpresa(cveGpoEmpresa);
        concepto.setCveEmpresa(cveEmpresa);
        concepto.setCveOperacion(cveOperacion);
        concepto.setCveConcepto(config.getCveConcepto());
        
        // Configuración según tipo de cálculo
        switch (config.getTipoCalculo().toUpperCase()) {
            case "PORCENTAJE":
                concepto.setPorcentaje(new BigDecimal(config.getValor()));
                break;
            case "MONTO_FIJO":
                concepto.setMontoFijo(new BigDecimal(config.getValor()));
                break;
            case "FORMULA":
                concepto.setFormulaCalculo(config.getFormulaCalculo());
                break;
        }
        
        concepto.setBObligatorio(config.isBObligatorio() ? "S" : "N");
        concepto.setBAutomatico(config.isBAutomatico() ? "S" : "N");
        concepto.setOrden(config.getOrden());
        concepto.setBActivo("S");
        concepto.setFCreacion(java.time.LocalDate.now());
        concepto.setCveUsuarioCreacion("SISTEMA");
        
        return concepto;
    }
    
    private ConceptoCalculadoDTO calcularConceptoPrueba(ConfiguracionConceptoRequestDTO config, 
            BigDecimal importeTotal, Map<String, BigDecimal> valoresCalculados) {
        
        BigDecimal importeCalculado = BigDecimal.ZERO;
        String calculoRealizado = "";
        boolean calculoExitoso = true;
        String mensajeError = null;
        
        try {
            switch (config.getTipoCalculo().toUpperCase()) {
                case "PORCENTAJE":
                    BigDecimal porcentaje = new BigDecimal(config.getValor());
                    importeCalculado = importeTotal.multiply(porcentaje).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
                    calculoRealizado = String.format("$%s * %s%% = $%s", importeTotal, porcentaje, importeCalculado);
                    break;
                    
                case "MONTO_FIJO":
                    importeCalculado = new BigDecimal(config.getValor());
                    calculoRealizado = String.format("Monto fijo: $%s", importeCalculado);
                    break;
                    
                case "FORMULA":
                    importeCalculado = formulaValidator.evaluarFormula(config.getFormulaCalculo(), valoresCalculados);
                    calculoRealizado = String.format("Fórmula: %s = $%s", config.getFormulaCalculo(), importeCalculado);
                    break;
                    
                default:
                    calculoExitoso = false;
                    mensajeError = "Tipo de cálculo no soportado: " + config.getTipoCalculo();
            }
            
        } catch (Exception e) {
            calculoExitoso = false;
            mensajeError = e.getMessage();
        }
        
        return ConceptoCalculadoDTO.builder()
                .cveConcepto(config.getCveConcepto())
                .descripcion(config.getDescripcion() != null ? config.getDescripcion() : config.getCveConcepto())
                .orden(config.getOrden())
                .tipoCalculo(config.getTipoCalculo())
                .valor(config.getValor())
                .calculoRealizado(calculoRealizado)
                .importeCalculado(importeCalculado)
                .calculoExitoso(calculoExitoso)
                .mensajeError(mensajeError)
                .build();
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
    
    // ============ CLASES DTO PARA NUEVAS FUNCIONALIDADES ============
    
    @lombok.Data
    @lombok.Builder
    public static class ConceptoDisponibleDTO {
        private String cveConcepto;
        private String descripcion;
        private boolean activo;
        private String tipoConcepto;
    }
    
    @lombok.Data
    public static class ConfiguracionConceptoRequestDTO {
        private String cveConcepto;
        private Integer orden;
        private String tipoCalculo;
        private String valor;
        private boolean bObligatorio;
        private boolean bAutomatico;
        private String formulaCalculo;
        private String descripcion;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class PruebaConfiguracionResponseDTO {
        private List<ConceptoCalculadoDTO> conceptos;
        private BigDecimal totalCalculado;
        private boolean esValido;
        private List<String> mensajes;
        private BigDecimal importeOriginal;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class ConceptoCalculadoDTO {
        private String cveConcepto;
        private String descripcion;
        private Integer orden;
        private String tipoCalculo;
        private String valor;
        private String calculoRealizado;
        private BigDecimal importeCalculado;
        private boolean calculoExitoso;
        private String mensajeError;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class ValidarFormulaResponseDTO {
        private boolean esValida;
        private String mensaje;
        private List<String> errores;
        private List<String> conceptosReferenciados;
        private String formula;
    }
}