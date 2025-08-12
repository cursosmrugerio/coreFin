package com.financiero.core.service;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.PfinParametroRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestión de parámetros del sistema financiero.
 * Implementa las funciones equivalentes a PKG_PROCESOS para manejo de fechas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ParametroService {

    private final PfinParametroRepository parametroRepository;
    
    // Constantes para parámetros del sistema
    public static final String PARAMETRO_FECHA_SISTEMA = "SYSTEM";
    public static final String PARAMETRO_MODO_FECHA = "MODO_FECHA";
    public static final String PARAMETRO_DIAS_AVANCE = "DIAS_AVANCE";
    
    /**
     * Función equivalente a dameFechaSistema() del PL/SQL
     * Obtiene la fecha operativa del sistema desde la tabla de parámetros
     */
    @Transactional(readOnly = true)
    public LocalDate dameFechaSistema(String cveGpoEmpresa, String cveEmpresa) {
        log.debug("Obteniendo fecha del sistema para empresa: {}-{}", cveGpoEmpresa, cveEmpresa);
        
        Optional<LocalDate> fechaSistema = parametroRepository.findFechaSistema(cveGpoEmpresa, cveEmpresa);
        
        if (fechaSistema.isPresent()) {
            LocalDate fecha = fechaSistema.get();
            log.debug("Fecha del sistema obtenida: {}", fecha);
            return fecha;
        } else {
            // Si no está configurada, usar fecha actual como fallback
            LocalDate fechaActual = LocalDate.now();
            log.warn("Parámetro SYSTEM no configurado para empresa {}-{}, usando fecha actual: {}", 
                    cveGpoEmpresa, cveEmpresa, fechaActual);
            
            // Crear parámetro con fecha actual
            crearParametroFechaSistema(cveGpoEmpresa, cveEmpresa, fechaActual, "SYSTEM_AUTO");
            return fechaActual;
        }
    }
    
    /**
     * Función equivalente a RecorreFecha() del PL/SQL
     * Avanza la fecha del sistema en un día hábil
     */
    public LocalDate recorreFecha(String cveGpoEmpresa, String cveEmpresa, String usuario) {
        return recorreFecha(cveGpoEmpresa, cveEmpresa, 1, usuario);
    }
    
    /**
     * Función equivalente a RecorreFecha() del PL/SQL
     * Avanza la fecha del sistema en el número de días especificado
     */
    public LocalDate recorreFecha(String cveGpoEmpresa, String cveEmpresa, int dias, String usuario) {
        log.info("Recorriendo fecha del sistema {} días para empresa: {}-{}", dias, cveGpoEmpresa, cveEmpresa);
        
        // Obtener parámetro de fecha del sistema
        Optional<PfinParametro> parametroOpt = parametroRepository.findParametroFechaSistema(cveGpoEmpresa, cveEmpresa);
        
        if (!parametroOpt.isPresent()) {
            throw new CoreFinancieroException("No existe el parámetro de fecha del sistema para empresa: " + 
                                            cveGpoEmpresa + "-" + cveEmpresa);
        }
        
        PfinParametro parametro = parametroOpt.get();
        LocalDate fechaActual = parametro.getValorFecha();
        LocalDate nuevaFecha = fechaActual.plusDays(dias);
        
        // Actualizar parámetro
        parametro.setValorFecha(nuevaFecha, usuario);
        parametroRepository.save(parametro);
        
        log.info("Fecha del sistema actualizada de {} a {} por usuario: {}", fechaActual, nuevaFecha, usuario);
        return nuevaFecha;
    }
    
    /**
     * Establece una fecha específica como fecha del sistema
     */
    public LocalDate establecerFechaSistema(String cveGpoEmpresa, String cveEmpresa, LocalDate nuevaFecha, String usuario) {
        log.info("Estableciendo fecha del sistema a {} para empresa: {}-{}", nuevaFecha, cveGpoEmpresa, cveEmpresa);
        
        Optional<PfinParametro> parametroOpt = parametroRepository.findParametroFechaSistema(cveGpoEmpresa, cveEmpresa);
        
        PfinParametro parametro;
        if (parametroOpt.isPresent()) {
            parametro = parametroOpt.get();
            LocalDate fechaAnterior = parametro.getValorFecha();
            parametro.setValorFecha(nuevaFecha, usuario);
            log.info("Fecha del sistema cambiada de {} a {}", fechaAnterior, nuevaFecha);
        } else {
            // Crear nuevo parámetro
            parametro = crearParametroFechaSistema(cveGpoEmpresa, cveEmpresa, nuevaFecha, usuario);
            log.info("Creado parámetro de fecha del sistema con valor: {}", nuevaFecha);
        }
        
        parametroRepository.save(parametro);
        return nuevaFecha;
    }
    
    /**
     * Reinicia la fecha del sistema a la fecha actual
     */
    public LocalDate reiniciarFechaSistema(String cveGpoEmpresa, String cveEmpresa, String usuario) {
        LocalDate fechaActual = LocalDate.now();
        log.info("Reiniciando fecha del sistema a fecha actual: {}", fechaActual);
        return establecerFechaSistema(cveGpoEmpresa, cveEmpresa, fechaActual, usuario);
    }
    
    /**
     * Obtiene un parámetro específico
     */
    @Transactional(readOnly = true)
    public Optional<PfinParametro> obtenerParametro(String cveGpoEmpresa, String cveEmpresa, String cveMedio) {
        return parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(cveGpoEmpresa, cveEmpresa, cveMedio);
    }
    
    /**
     * Obtiene el valor de texto de un parámetro
     */
    @Transactional(readOnly = true)
    public Optional<String> obtenerParametroTexto(String cveGpoEmpresa, String cveEmpresa, String cveMedio) {
        return obtenerParametro(cveGpoEmpresa, cveEmpresa, cveMedio)
                .map(PfinParametro::getValorTexto);
    }
    
    /**
     * Obtiene el valor numérico de un parámetro
     */
    @Transactional(readOnly = true)
    public Optional<BigDecimal> obtenerParametroNumerico(String cveGpoEmpresa, String cveEmpresa, String cveMedio) {
        return obtenerParametro(cveGpoEmpresa, cveEmpresa, cveMedio)
                .map(PfinParametro::getValorNumerico);
    }
    
    /**
     * Obtiene el valor de fecha de un parámetro
     */
    @Transactional(readOnly = true)
    public Optional<LocalDate> obtenerParametroFecha(String cveGpoEmpresa, String cveEmpresa, String cveMedio) {
        return obtenerParametro(cveGpoEmpresa, cveEmpresa, cveMedio)
                .map(PfinParametro::getValorFecha);
    }
    
    /**
     * Crea o actualiza un parámetro de texto
     */
    public PfinParametro establecerParametroTexto(String cveGpoEmpresa, String cveEmpresa, String cveMedio, 
                                                 String valor, String usuario) {
        return crearOActualizarParametro(cveGpoEmpresa, cveEmpresa, cveMedio, null, valor, null, usuario);
    }
    
    /**
     * Crea o actualiza un parámetro numérico
     */
    public PfinParametro establecerParametroNumerico(String cveGpoEmpresa, String cveEmpresa, String cveMedio, 
                                                    BigDecimal valor, String usuario) {
        return crearOActualizarParametro(cveGpoEmpresa, cveEmpresa, cveMedio, null, null, valor, usuario);
    }
    
    /**
     * Crea o actualiza un parámetro de fecha
     */
    public PfinParametro establecerParametroFecha(String cveGpoEmpresa, String cveEmpresa, String cveMedio, 
                                                 LocalDate valor, String usuario) {
        return crearOActualizarParametro(cveGpoEmpresa, cveEmpresa, cveMedio, valor, null, null, usuario);
    }
    
    /**
     * Lista todos los parámetros de una empresa
     */
    @Transactional(readOnly = true)
    public List<PfinParametro> listarParametros(String cveGpoEmpresa, String cveEmpresa) {
        return parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndBActivo(cveGpoEmpresa, cveEmpresa, "S");
    }
    
    /**
     * Desactiva un parámetro
     */
    public void desactivarParametro(String cveGpoEmpresa, String cveEmpresa, String cveMedio, String usuario) {
        Optional<PfinParametro> parametroOpt = obtenerParametro(cveGpoEmpresa, cveEmpresa, cveMedio);
        
        if (parametroOpt.isPresent()) {
            PfinParametro parametro = parametroOpt.get();
            parametro.setBActivo("N");
            parametro.marcarActualizacion(usuario);
            parametroRepository.save(parametro);
            
            log.info("Parámetro {} desactivado por usuario: {}", cveMedio, usuario);
        } else {
            throw new CoreFinancieroException("Parámetro no encontrado: " + cveMedio);
        }
    }
    
    /**
     * Valida si el modo de fecha permite operaciones
     */
    @Transactional(readOnly = true)
    public boolean puedeOperar(String cveGpoEmpresa, String cveEmpresa) {
        Optional<String> modoFecha = obtenerParametroTexto(cveGpoEmpresa, cveEmpresa, PARAMETRO_MODO_FECHA);
        
        // Si no está configurado, permite operaciones por defecto
        if (!modoFecha.isPresent()) {
            return true;
        }
        
        // NORMAL = permite operaciones, MANTENIMIENTO = no permite
        return "NORMAL".equals(modoFecha.get());
    }
    
    /**
     * Obtiene información del estado operativo del sistema
     */
    @Transactional(readOnly = true)
    public EstadoSistema obtenerEstadoSistema(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        boolean puedeOperar = puedeOperar(cveGpoEmpresa, cveEmpresa);
        Optional<String> modoFecha = obtenerParametroTexto(cveGpoEmpresa, cveEmpresa, PARAMETRO_MODO_FECHA);
        
        return EstadoSistema.builder()
                .fechaSistema(fechaSistema)
                .fechaReal(LocalDate.now())
                .puedeOperar(puedeOperar)
                .modoOperacion(modoFecha.orElse("NORMAL"))
                .diferenciaDias((int) (fechaSistema.toEpochDay() - LocalDate.now().toEpochDay()))
                .build();
    }
    
    // ============ MÉTODOS PRIVADOS ============
    
    /**
     * Crea el parámetro de fecha del sistema
     */
    private PfinParametro crearParametroFechaSistema(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha, String usuario) {
        PfinParametro parametro = new PfinParametro();
        parametro.setCveGpoEmpresa(cveGpoEmpresa);
        parametro.setCveEmpresa(cveEmpresa);
        parametro.setCveMedio(PARAMETRO_FECHA_SISTEMA);
        parametro.setFMedio(fecha);
        parametro.setBActivo("S");
        parametro.setFCreacion(LocalDate.now());
        parametro.marcarActualizacion(usuario);
        
        return parametro;
    }
    
    /**
     * Crea o actualiza un parámetro con los valores proporcionados
     */
    private PfinParametro crearOActualizarParametro(String cveGpoEmpresa, String cveEmpresa, String cveMedio,
                                                   LocalDate valorFecha, String valorTexto, BigDecimal valorNumero,
                                                   String usuario) {
        Optional<PfinParametro> existente = obtenerParametro(cveGpoEmpresa, cveEmpresa, cveMedio);
        
        PfinParametro parametro;
        if (existente.isPresent()) {
            parametro = existente.get();
        } else {
            parametro = new PfinParametro();
            parametro.setCveGpoEmpresa(cveGpoEmpresa);
            parametro.setCveEmpresa(cveEmpresa);
            parametro.setCveMedio(cveMedio);
            parametro.setBActivo("S");
            parametro.setFCreacion(LocalDate.now());
        }
        
        // Limpiar valores anteriores y establecer el nuevo
        parametro.setFMedio(valorFecha);
        parametro.setTxMedio(valorTexto);
        parametro.setNumMedio(valorNumero);
        parametro.marcarActualizacion(usuario);
        
        return parametroRepository.save(parametro);
    }
    
    /**
     * Clase para representar el estado del sistema
     */
    @lombok.Builder
    @lombok.Data
    public static class EstadoSistema {
        private LocalDate fechaSistema;
        private LocalDate fechaReal;
        private boolean puedeOperar;
        private String modoOperacion;
        private int diferenciaDias;
    }
}