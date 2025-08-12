package com.financiero.core.service;

import com.financiero.core.entity.PfinDiaFestivo;
import com.financiero.core.entity.PfinDiaLiquidacion;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.PfinDiaFestivoRepository;
import com.financiero.core.repository.PfinDiaLiquidacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestión de calendario financiero, días hábiles y fechas de liquidación.
 * Maneja la lógica de días festivos, días hábiles y cálculo de fechas de liquidación.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CalendarioService {

    private final PfinDiaFestivoRepository diaFestivoRepository;
    private final PfinDiaLiquidacionRepository diaLiquidacionRepository;
    private final ParametroService parametroService;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmm");

    /**
     * Verifica si una fecha es día hábil
     */
    @Transactional(readOnly = true)
    public boolean esDiaHabil(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        // Verificar si está en el calendario de liquidación
        Optional<PfinDiaLiquidacion> diaLiquidacion = diaLiquidacionRepository
                .findByCveGpoEmpresaAndCveEmpresaAndFecha(cveGpoEmpresa, cveEmpresa, fecha);
        
        if (diaLiquidacion.isPresent()) {
            return diaLiquidacion.get().getEsHabil() && diaLiquidacion.get().getActivo();
        }

        // Si no está configurado específicamente, aplicar reglas por defecto
        return esDiaHabilPorDefecto(cveGpoEmpresa, cveEmpresa, fecha);
    }

    /**
     * Verifica si una fecha es festiva
     */
    @Transactional(readOnly = true)
    public boolean esDiaFestivo(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        return diaFestivoRepository.esFechaFestiva(cveGpoEmpresa, cveEmpresa, fecha);
    }

    /**
     * Calcula la próxima fecha de liquidación hábil
     */
    @Transactional(readOnly = true)
    public LocalDate calcularProximaFechaLiquidacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaBase) {
        LocalDate fechaBusqueda = fechaBase;
        int maxIntentos = 30; // Evitar bucle infinito
        int intentos = 0;

        while (intentos < maxIntentos) {
            if (esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaBusqueda)) {
                return fechaBusqueda;
            }
            fechaBusqueda = fechaBusqueda.plusDays(1);
            intentos++;
        }

        throw new CoreFinancieroException("No se pudo encontrar una fecha hábil en los próximos " + maxIntentos + " días");
    }

    /**
     * Calcula fecha de liquidación agregando días hábiles
     */
    @Transactional(readOnly = true)
    public LocalDate agregarDiasHabiles(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaBase, int diasHabiles) {
        if (diasHabiles <= 0) {
            return fechaBase;
        }

        LocalDate fechaResultado = fechaBase;
        int diasAgregados = 0;
        int maxIntentos = diasHabiles * 3; // Buffer para días festivos y fines de semana
        int intentos = 0;

        while (diasAgregados < diasHabiles && intentos < maxIntentos) {
            fechaResultado = fechaResultado.plusDays(1);
            if (esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaResultado)) {
                diasAgregados++;
            }
            intentos++;
        }

        if (diasAgregados < diasHabiles) {
            throw new CoreFinancieroException("No se pudieron agregar todos los días hábiles solicitados");
        }

        return fechaResultado;
    }

    /**
     * Calcula días hábiles entre dos fechas
     */
    @Transactional(readOnly = true)
    public long calcularDiasHabilesEntre(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio.isAfter(fechaFin)) {
            return 0;
        }

        long diasHabiles = 0;
        LocalDate fechaActual = fechaInicio;

        while (!fechaActual.isAfter(fechaFin)) {
            if (esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaActual)) {
                diasHabiles++;
            }
            fechaActual = fechaActual.plusDays(1);
        }

        return diasHabiles;
    }

    /**
     * Verifica si se puede operar en el horario actual usando la fecha del sistema
     */
    @Transactional(readOnly = true)
    public boolean puedeOperar(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        return puedeOperar(cveGpoEmpresa, cveEmpresa, fechaSistema, LocalDateTime.now());
    }
    
    /**
     * Verifica si se puede operar en el horario actual
     */
    @Transactional(readOnly = true)
    public boolean puedeOperar(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        return puedeOperar(cveGpoEmpresa, cveEmpresa, fecha, LocalDateTime.now());
    }

    /**
     * Verifica si se puede operar en una fecha y hora específica
     */
    @Transactional(readOnly = true)
    public boolean puedeOperar(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha, LocalDateTime fechaHora) {
        Optional<PfinDiaLiquidacion> diaLiquidacion = diaLiquidacionRepository
                .findByCveGpoEmpresaAndCveEmpresaAndFecha(cveGpoEmpresa, cveEmpresa, fecha);

        if (!diaLiquidacion.isPresent()) {
            // Si no está configurado, usar reglas por defecto
            return esDiaHabilPorDefecto(cveGpoEmpresa, cveEmpresa, fecha) && 
                   estaEnHorarioHabilPorDefecto(fechaHora);
        }

        PfinDiaLiquidacion dia = diaLiquidacion.get();
        
        if (!dia.getEsHabil() || !dia.getActivo()) {
            return false;
        }

        // Verificar horario si es el mismo día
        if (fecha.equals(fechaHora.toLocalDate())) {
            String horaActual = fechaHora.format(TIME_FORMATTER);
            return dia.estaEnHorarioHabil(horaActual) || dia.getPermiteFueraHorario();
        }

        return true; // Para fechas futuras, se asume que se puede operar
    }

    /**
     * Obtiene el horario de operación para una fecha
     */
    @Transactional(readOnly = true)
    public Optional<String[]> obtenerHorarioOperacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        Optional<PfinDiaLiquidacion> diaLiquidacion = diaLiquidacionRepository
                .findByCveGpoEmpresaAndCveEmpresaAndFecha(cveGpoEmpresa, cveEmpresa, fecha);

        if (diaLiquidacion.isPresent() && diaLiquidacion.get().getEsHabil()) {
            PfinDiaLiquidacion dia = diaLiquidacion.get();
            return Optional.of(new String[]{
                dia.getHoraInicio(),
                dia.getHoraFin(),
                dia.getHoraLimite()
            });
        }

        return Optional.empty();
    }

    /**
     * Registra un nuevo día festivo
     */
    public PfinDiaFestivo registrarDiaFestivo(String cveGpoEmpresa, String cveEmpresa, 
                                             LocalDate fecha, String nombreFestivo, String tipoFestivo,
                                             boolean esFijo, String usuario) {
        
        // Verificar si ya existe
        if (diaFestivoRepository.existsByCveGpoEmpresaAndCveEmpresaAndFecha(cveGpoEmpresa, cveEmpresa, fecha)) {
            throw new CoreFinancieroException("Ya existe un día festivo en la fecha: " + fecha);
        }

        PfinDiaFestivo diaFestivo = new PfinDiaFestivo();
        diaFestivo.setCveGpoEmpresa(cveGpoEmpresa);
        diaFestivo.setCveEmpresa(cveEmpresa);
        diaFestivo.setFecha(fecha);
        diaFestivo.setNombreFestivo(nombreFestivo);
        diaFestivo.setTipoFestivo(tipoFestivo);
        diaFestivo.setEsFijo(esFijo);
        diaFestivo.setAnio(fecha.getYear());
        diaFestivo.setMes(fecha.getMonthValue());
        diaFestivo.setDia(fecha.getDayOfMonth());
        diaFestivo.setCveUsuarioCreacion(usuario);
        diaFestivo.setActivo(true);

        PfinDiaFestivo savedFestivo = diaFestivoRepository.save(diaFestivo);

        // Actualizar calendario de liquidación si existe
        actualizarCalendarioLiquidacion(cveGpoEmpresa, cveEmpresa, fecha, false, "F", usuario);

        log.info("Día festivo registrado: {} - {}", fecha, nombreFestivo);
        return savedFestivo;
    }

    /**
     * Configura un día específico en el calendario de liquidación
     */
    public PfinDiaLiquidacion configurarDiaLiquidacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha,
                                                      boolean esHabil, String tipoDia, String horaInicio, 
                                                      String horaFin, String horaLimite, String usuario) {
        
        Optional<PfinDiaLiquidacion> existente = diaLiquidacionRepository
                .findByCveGpoEmpresaAndCveEmpresaAndFecha(cveGpoEmpresa, cveEmpresa, fecha);

        PfinDiaLiquidacion diaLiquidacion;
        
        if (existente.isPresent()) {
            diaLiquidacion = existente.get();
            diaLiquidacion.marcarModificacion(usuario);
        } else {
            diaLiquidacion = new PfinDiaLiquidacion();
            diaLiquidacion.setCveGpoEmpresa(cveGpoEmpresa);
            diaLiquidacion.setCveEmpresa(cveEmpresa);
            diaLiquidacion.setFecha(fecha);
            diaLiquidacion.setCveUsuarioCreacion(usuario);
        }

        diaLiquidacion.setEsHabil(esHabil);
        diaLiquidacion.setTipoDia(tipoDia);
        diaLiquidacion.setDiaSemana(fecha.getDayOfWeek().getValue());
        diaLiquidacion.setHoraInicio(horaInicio != null ? horaInicio : "0900");
        diaLiquidacion.setHoraFin(horaFin != null ? horaFin : "1700");
        diaLiquidacion.setHoraLimite(horaLimite != null ? horaLimite : "1630");
        diaLiquidacion.setActivo(true);

        return diaLiquidacionRepository.save(diaLiquidacion);
    }

    /**
     * Genera calendario para un año completo
     */
    public List<PfinDiaLiquidacion> generarCalendarioAnio(String cveGpoEmpresa, String cveEmpresa, 
                                                         int anio, String usuario) {
        
        log.info("Generando calendario para año: {}", anio);
        
        List<PfinDiaLiquidacion> diasGenerados = new ArrayList<>();
        LocalDate fechaInicio = LocalDate.of(anio, 1, 1);
        LocalDate fechaFin = LocalDate.of(anio, 12, 31);
        LocalDate fechaActual = fechaInicio;

        // Obtener días festivos fijos para el año
        List<PfinDiaFestivo> festivosFijos = diaFestivoRepository.findFestivosParaGenerarAnio(cveGpoEmpresa, cveEmpresa);
        List<LocalDate> fechasFestivas = new ArrayList<>();
        
        for (PfinDiaFestivo festivo : festivosFijos) {
            fechasFestivas.add(LocalDate.of(anio, festivo.getMes(), festivo.getDia()));
        }

        // También obtener festivos móviles específicos del año
        List<PfinDiaFestivo> festivosAnio = diaFestivoRepository.findByAnio(cveGpoEmpresa, cveEmpresa, anio);
        for (PfinDiaFestivo festivo : festivosAnio) {
            if (!fechasFestivas.contains(festivo.getFecha())) {
                fechasFestivas.add(festivo.getFecha());
            }
        }

        while (!fechaActual.isAfter(fechaFin)) {
            // Verificar si ya existe
            if (!diaLiquidacionRepository.existsByCveGpoEmpresaAndCveEmpresaAndFecha(cveGpoEmpresa, cveEmpresa, fechaActual)) {
                
                boolean esHabil = true;
                String tipoDia = "N"; // Normal por defecto
                
                // Verificar si es fin de semana
                DayOfWeek diaSemana = fechaActual.getDayOfWeek();
                if (diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY) {
                    esHabil = false;
                    tipoDia = "S";
                }
                
                // Verificar si es festivo
                if (fechasFestivas.contains(fechaActual)) {
                    esHabil = false;
                    tipoDia = "F";
                }

                PfinDiaLiquidacion dia = configurarDiaLiquidacion(
                    cveGpoEmpresa, cveEmpresa, fechaActual, esHabil, tipoDia,
                    "0900", "1700", "1630", usuario);
                
                diasGenerados.add(dia);
            }
            
            fechaActual = fechaActual.plusDays(1);
        }

        log.info("Calendario generado para año {}: {} días configurados", anio, diasGenerados.size());
        return diasGenerados;
    }

    /**
     * Obtiene resumen de días hábiles en un período
     */
    @Transactional(readOnly = true)
    public Object[] obtenerResumenPeriodo(String cveGpoEmpresa, String cveEmpresa, 
                                         LocalDate fechaInicio, LocalDate fechaFin) {
        
        List<PfinDiaLiquidacion> diasPeriodo = diaLiquidacionRepository
                .findByRangoFechas(cveGpoEmpresa, cveEmpresa, fechaInicio, fechaFin);
        
        long totalDias = fechaInicio.datesUntil(fechaFin.plusDays(1)).count();
        long diasHabiles = diasPeriodo.stream().mapToLong(d -> d.getEsHabil() ? 1L : 0L).sum();
        long diasFestivos = diaFestivoRepository.findByRangoFechas(cveGpoEmpresa, cveEmpresa, fechaInicio, fechaFin).size();
        
        return new Object[]{
            totalDias,
            diasHabiles,
            totalDias - diasHabiles,
            diasFestivos
        };
    }

    // ============ MÉTODOS PRIVADOS ============

    private boolean esDiaHabilPorDefecto(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        // Verificar si es fin de semana
        DayOfWeek diaSemana = fecha.getDayOfWeek();
        if (diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY) {
            return false;
        }

        // Verificar si es día festivo
        return !esDiaFestivo(cveGpoEmpresa, cveEmpresa, fecha);
    }

    private boolean estaEnHorarioHabilPorDefecto(LocalDateTime fechaHora) {
        int hora = fechaHora.getHour();
        int minuto = fechaHora.getMinute();
        int horaMinuto = hora * 100 + minuto;
        
        // Horario por defecto: 9:00 AM a 5:00 PM
        return horaMinuto >= 900 && horaMinuto <= 1700;
    }

    private void actualizarCalendarioLiquidacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha, 
                                               boolean esHabil, String tipoDia, String usuario) {
        try {
            configurarDiaLiquidacion(cveGpoEmpresa, cveEmpresa, fecha, esHabil, tipoDia, 
                                   "0900", "1700", "1630", usuario);
        } catch (Exception e) {
            log.warn("No se pudo actualizar calendario de liquidación para fecha {}: {}", fecha, e.getMessage());
        }
    }

    /**
     * Obtiene próximo día hábil
     */
    @Transactional(readOnly = true)
    public LocalDate obtenerProximoDiaHabil(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        LocalDate proximaFecha = fecha.plusDays(1);
        while (!esDiaHabil(cveGpoEmpresa, cveEmpresa, proximaFecha)) {
            proximaFecha = proximaFecha.plusDays(1);
        }
        return proximaFecha;
    }

    /**
     * Obtiene anterior día hábil
     */
    @Transactional(readOnly = true)
    public LocalDate obtenerAnteriorDiaHabil(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        LocalDate anteriorFecha = fecha.minusDays(1);
        while (!esDiaHabil(cveGpoEmpresa, cveEmpresa, anteriorFecha)) {
            anteriorFecha = anteriorFecha.minusDays(1);
        }
        return anteriorFecha;
    }

    /**
     * Obtiene días festivos del año
     */
    @Transactional(readOnly = true)
    public List<PfinDiaFestivo> obtenerDiasFestivos(String cveGpoEmpresa, String cveEmpresa, Integer anio) {
        return diaFestivoRepository.findByAnio(cveGpoEmpresa, cveEmpresa, anio);
    }

    /**
     * Agregar día festivo
     */
    public PfinDiaFestivo agregarDiaFestivo(PfinDiaFestivo diaFestivo) {
        return diaFestivoRepository.save(diaFestivo);
    }

    /**
     * Obtener días de liquidación
     */
    @Transactional(readOnly = true)
    public List<PfinDiaLiquidacion> obtenerDiasLiquidacion(String cveGpoEmpresa, String cveEmpresa, Integer anio, Integer mes) {
        return diaLiquidacionRepository.findByAnioYMes(cveGpoEmpresa, cveEmpresa, anio, mes);
    }

    /**
     * Calcular días hábiles entre fechas
     */
    @Transactional(readOnly = true)
    public int calcularDiasHabiles(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaInicio, LocalDate fechaFin) {
        int diasHabiles = 0;
        LocalDate fechaActual = fechaInicio;
        while (!fechaActual.isAfter(fechaFin)) {
            if (esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaActual)) {
                diasHabiles++;
            }
            fechaActual = fechaActual.plusDays(1);
        }
        return diasHabiles;
    }

    /**
     * Obtiene la fecha del sistema
     */
    @Transactional(readOnly = true)
    public LocalDate obtenerFechaSistema(String cveGpoEmpresa, String cveEmpresa) {
        return parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
    }
    
    /**
     * Verifica si la fecha del sistema es día hábil
     */
    @Transactional(readOnly = true)
    public boolean fechaSistemaEsDiaHabil(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        return esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema);
    }
    
    /**
     * Obtiene el próximo día hábil desde la fecha del sistema
     */
    @Transactional(readOnly = true)
    public LocalDate obtenerProximoDiaHabilDesdeSistema(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        return obtenerProximoDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema);
    }
    
    /**
     * Calcula fecha de liquidación desde la fecha del sistema
     */
    @Transactional(readOnly = true)
    public LocalDate calcularFechaLiquidacionDesdeSistema(String cveGpoEmpresa, String cveEmpresa, int diasHabiles) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        return agregarDiasHabiles(cveGpoEmpresa, cveEmpresa, fechaSistema, diasHabiles);
    }
    
    /**
     * Valida que una fecha de operación sea válida respecto a la fecha del sistema
     */
    @Transactional(readOnly = true)
    public boolean validarFechaOperacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaOperacion) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        
        // La fecha de operación no puede ser futura respecto a la fecha del sistema
        if (fechaOperacion.isAfter(fechaSistema)) {
            return false;
        }
        
        // No puede ser más de 30 días atrás (regla de negocio)
        LocalDate fechaMinima = fechaSistema.minusDays(30);
        return !fechaOperacion.isBefore(fechaMinima);
    }
    
    /**
     * Obtiene información completa del calendario del sistema
     */
    @Transactional(readOnly = true)
    public InformacionCalendario obtenerInformacionCalendario(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        LocalDate fechaReal = LocalDate.now();
        boolean esDiaHabil = esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema);
        LocalDate proximoDiaHabil = esDiaHabil ? fechaSistema : obtenerProximoDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema);
        boolean puedeOperar = puedeOperar(cveGpoEmpresa, cveEmpresa);
        
        return InformacionCalendario.builder()
                .fechaSistema(fechaSistema)
                .fechaReal(fechaReal)
                .diferenciaDias((int) (fechaSistema.toEpochDay() - fechaReal.toEpochDay()))
                .esDiaHabil(esDiaHabil)
                .proximoDiaHabil(proximoDiaHabil)
                .puedeOperar(puedeOperar)
                .build();
    }
    
    /**
     * Generar calendario del mes
     */
    @Transactional(readOnly = true)
    public java.util.Map<String, Object> generarCalendarioMes(String cveGpoEmpresa, String cveEmpresa, Integer anio, Integer mes) {
        java.util.Map<String, Object> calendario = new java.util.HashMap<>();
        
        LocalDate primerDia = LocalDate.of(anio, mes, 1);
        LocalDate ultimoDia = primerDia.withDayOfMonth(primerDia.lengthOfMonth());
        
        List<java.util.Map<String, Object>> dias = new ArrayList<>();
        LocalDate fechaActual = primerDia;
        
        while (!fechaActual.isAfter(ultimoDia)) {
            java.util.Map<String, Object> dia = new java.util.HashMap<>();
            dia.put("fecha", fechaActual);
            dia.put("dia", fechaActual.getDayOfMonth());
            dia.put("esHabil", esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaActual));
            dia.put("diaSemana", fechaActual.getDayOfWeek());
            
            dias.add(dia);
            fechaActual = fechaActual.plusDays(1);
        }
        
        calendario.put("anio", anio);
        calendario.put("mes", mes);
        calendario.put("dias", dias);
        calendario.put("totalDias", dias.size());
        
        return calendario;
    }
    
    /**
     * Clase para representar información completa del calendario del sistema
     */
    @lombok.Builder
    @lombok.Data
    public static class InformacionCalendario {
        private LocalDate fechaSistema;
        private LocalDate fechaReal;
        private int diferenciaDias;
        private boolean esDiaHabil;
        private LocalDate proximoDiaHabil;
        private boolean puedeOperar;
    }
}

