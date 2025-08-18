package com.financiero.core.controller;

import com.financiero.core.service.CalendarioService;
import com.financiero.core.entity.PfinDiaFestivo;
import com.financiero.core.entity.PfinDiaLiquidacion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestión de calendario y días hábiles
 */
@RestController
@RequestMapping("/api/calendario")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CalendarioController {

    private final CalendarioService calendarioService;

    /**
     * Verifica si una fecha es día hábil
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/es-dia-habil/{fecha}")
    public ResponseEntity<Map<String, Object>> esDiaHabil(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        
        log.debug("Verificando si {} es día hábil para empresa {}/{}", fecha, gpoEmpresa, empresa);
        
        try {
            boolean esHabil = calendarioService.esDiaHabil(gpoEmpresa, empresa, fecha);
            boolean esFestivo = calendarioService.esDiaFestivo(gpoEmpresa, empresa, fecha);
            
            Map<String, Object> response = new HashMap<>();
            response.put("fecha", fecha);
            response.put("esHabil", esHabil);
            response.put("esFestivo", esFestivo);
            response.put("diaSemana", fecha.getDayOfWeek().getValue());
            response.put("nombreDia", fecha.getDayOfWeek().name());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error verificando día hábil para fecha {}: {}", fecha, e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al verificar día hábil");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Calcula la próxima fecha hábil desde una fecha base
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/proxima-fecha-habil/{fechaBase}")
    public ResponseEntity<Map<String, Object>> proximaFechaHabil(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaBase) {
        
        try {
            LocalDate proximaFecha = calendarioService.calcularProximaFechaLiquidacion(gpoEmpresa, empresa, fechaBase);
            
            Map<String, Object> response = new HashMap<>();
            response.put("fechaBase", fechaBase);
            response.put("proximaFechaHabil", proximaFecha);
            response.put("diasDiferencia", fechaBase.until(proximaFecha).getDays());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error calculando próxima fecha hábil: {}", e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al calcular próxima fecha hábil");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Agrega días hábiles a una fecha base
     */
    @PostMapping("/{gpoEmpresa}/{empresa}/agregar-dias-habiles")
    public ResponseEntity<Map<String, Object>> agregarDiasHabiles(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestBody Map<String, Object> request) {
        
        try {
            LocalDate fechaBase = LocalDate.parse(request.get("fechaBase").toString());
            int diasHabiles = Integer.parseInt(request.get("diasHabiles").toString());
            
            LocalDate fechaResultado = calendarioService.agregarDiasHabiles(
                gpoEmpresa, empresa, fechaBase, diasHabiles);
            
            Map<String, Object> response = new HashMap<>();
            response.put("fechaBase", fechaBase);
            response.put("diasHabilesAgregados", diasHabiles);
            response.put("fechaResultado", fechaResultado);
            response.put("diasCalendario", fechaBase.until(fechaResultado).getDays());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error agregando días hábiles: {}", e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al agregar días hábiles");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Obtiene los días festivos de un año específico
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/dias-festivos/{anio}")
    public ResponseEntity<Map<String, Object>> diasFestivos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable int anio) {
        
        try {
            List<PfinDiaFestivo> diasFestivos = calendarioService.obtenerDiasFestivos(gpoEmpresa, empresa, anio);
            
            Map<String, Object> response = new HashMap<>();
            response.put("anio", anio);
            response.put("totalDiasFestivos", diasFestivos.size());
            response.put("diasFestivos", diasFestivos);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error obteniendo días festivos del año {}: {}", anio, e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al obtener días festivos");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Obtiene el calendario de días hábiles de un mes específico
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/calendario-mes/{anio}/{mes}")
    public ResponseEntity<Map<String, Object>> calendarioMes(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Integer anio,
            @PathVariable Integer mes) {
        
        try {
            Map<String, Object> calendarioMes = calendarioService.generarCalendarioMes(
                gpoEmpresa, empresa, anio, mes);
            
            return ResponseEntity.ok(calendarioMes);
            
        } catch (Exception e) {
            log.error("Error obteniendo calendario del mes {}/{}: {}", mes, anio, e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al obtener calendario del mes");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Verifica si el sistema puede operar en la fecha y hora actual
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/puede-operar")
    public ResponseEntity<Map<String, Object>> puedeOperar(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            boolean puedeOperar = calendarioService.puedeOperar(gpoEmpresa, empresa);
            
            Map<String, Object> response = new HashMap<>();
            response.put("puedeOperar", puedeOperar);
            response.put("fechaVerificacion", LocalDate.now());
            response.put("horaVerificacion", java.time.LocalTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error verificando si puede operar: {}", e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al verificar operatividad");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Obtiene información completa del calendario del sistema
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/informacion-completa")
    public ResponseEntity<Object> informacionCompleta(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            CalendarioService.InformacionCalendario info = calendarioService.obtenerInformacionCalendario(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(info);
            
        } catch (Exception e) {
            log.error("Error obteniendo información completa del calendario: {}", e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al obtener información del calendario");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Calcula días hábiles entre dos fechas
     */
    @PostMapping("/{gpoEmpresa}/{empresa}/calcular-dias-habiles")
    public ResponseEntity<Map<String, Object>> calcularDiasHabiles(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestBody Map<String, Object> request) {
        
        try {
            LocalDate fechaInicio = LocalDate.parse(request.get("fechaInicio").toString());
            LocalDate fechaFin = LocalDate.parse(request.get("fechaFin").toString());
            
            long diasHabiles = calendarioService.calcularDiasHabilesEntre(
                gpoEmpresa, empresa, fechaInicio, fechaFin);
            
            Map<String, Object> response = new HashMap<>();
            response.put("fechaInicio", fechaInicio);
            response.put("fechaFin", fechaFin);
            response.put("diasHabiles", diasHabiles);
            response.put("diasCalendario", fechaInicio.until(fechaFin).getDays());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error calculando días hábiles entre fechas: {}", e.getMessage());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al calcular días hábiles");
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}