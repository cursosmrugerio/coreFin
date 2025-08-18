package com.financiero.core.service;

import com.financiero.core.entity.PfinDiaFestivo;
import com.financiero.core.entity.PfinDiaLiquidacion;
import com.financiero.core.repository.FestivoRepository;
import com.financiero.core.repository.CalendarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

/**
 * Servicio para calendario financiero usando la nueva estructura de BD
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CalendarioService {

    private final FestivoRepository festivoRepository;
    private final CalendarioRepository calendarioRepository;
    private final ParametroService parametroService;

    /**
     * Verifica si una fecha es día hábil
     */
    @Transactional(readOnly = true)
    public boolean esDiaHabil(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        // Verificar si tiene liquidación T+0 (mismo día)
        boolean tieneT0 = calendarioRepository.esDiaHabil(cveGpoEmpresa, cveEmpresa, fecha);
            
        if (tieneT0) {
            return true;
        }

        // Si no está configurado específicamente, aplicar reglas por defecto
        return esDiaHabilPorDefecto(cveGpoEmpresa, cveEmpresa, fecha);
    }

    /**
     * Verifica si una fecha es festiva
     */
    @Transactional(readOnly = true)
    public boolean esDiaFestivo(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        return festivoRepository.esFechaFestiva(cveGpoEmpresa, cveEmpresa, fecha);
    }

    /**
     * Calcula la próxima fecha de liquidación hábil
     */
    @Transactional(readOnly = true)
    public LocalDate calcularProximaFechaLiquidacion(String cveGpoEmpresa, String cveEmpresa, LocalDate fechaBase) {
        LocalDate fechaBusqueda = fechaBase.plusDays(1);
        int maxIntentos = 30;
        int intentos = 0;

        while (intentos < maxIntentos) {
            if (esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaBusqueda)) {
                return fechaBusqueda;
            }
            fechaBusqueda = fechaBusqueda.plusDays(1);
            intentos++;
        }

        return fechaBase.plusDays(1); // Fallback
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
        int maxIntentos = diasHabiles * 3;
        int intentos = 0;

        while (diasAgregados < diasHabiles && intentos < maxIntentos) {
            fechaResultado = fechaResultado.plusDays(1);
            if (esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaResultado)) {
                diasAgregados++;
            }
            intentos++;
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
     * Verifica si se puede operar en el horario actual
     */
    @Transactional(readOnly = true)
    public boolean puedeOperar(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        return esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema) && 
               estaEnHorarioHabilPorDefecto(LocalDateTime.now());
    }

    /**
     * Obtiene los días festivos de un año específico
     */
    @Transactional(readOnly = true)
    public List<PfinDiaFestivo> obtenerDiasFestivos(String cveGpoEmpresa, String cveEmpresa, int anio) {
        return festivoRepository.findByAnio(cveGpoEmpresa, cveEmpresa, anio);
    }

    /**
     * Genera calendario para un mes específico
     */
    @Transactional(readOnly = true)
    public Map<String, Object> generarCalendarioMes(String cveGpoEmpresa, String cveEmpresa, Integer anio, Integer mes) {
        Map<String, Object> calendario = new HashMap<>();
        
        LocalDate primerDia = LocalDate.of(anio, mes, 1);
        LocalDate ultimoDia = primerDia.withDayOfMonth(primerDia.lengthOfMonth());
        
        List<Map<String, Object>> dias = new ArrayList<>();
        LocalDate fechaActual = primerDia;
        
        while (!fechaActual.isAfter(ultimoDia)) {
            Map<String, Object> dia = new HashMap<>();
            dia.put("fecha", fechaActual);
            dia.put("dia", fechaActual.getDayOfMonth());
            dia.put("esHabil", esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaActual));
            dia.put("esFestivo", esDiaFestivo(cveGpoEmpresa, cveEmpresa, fechaActual));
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
     * Obtiene información completa del calendario del sistema
     */
    @Transactional(readOnly = true)
    public InformacionCalendario obtenerInformacionCalendario(String cveGpoEmpresa, String cveEmpresa) {
        LocalDate fechaSistema = parametroService.dameFechaSistema(cveGpoEmpresa, cveEmpresa);
        LocalDate fechaReal = LocalDate.now();
        boolean esDiaHabil = esDiaHabil(cveGpoEmpresa, cveEmpresa, fechaSistema);
        LocalDate proximoDiaHabil = esDiaHabil ? fechaSistema : calcularProximaFechaLiquidacion(cveGpoEmpresa, cveEmpresa, fechaSistema);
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

    /**
     * Obtiene próximo día hábil después de una fecha (compatible con API existente)
     */
    @Transactional(readOnly = true)
    public LocalDate obtenerProximoDiaHabil(String cveGpoEmpresa, String cveEmpresa, LocalDate fecha) {
        return calcularProximaFechaLiquidacion(cveGpoEmpresa, cveEmpresa, fecha);
    }

    /**
     * Valida que una fecha de operación sea válida (compatible con API existente)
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
     * Clase interna para información del calendario (compatible con API existente)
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