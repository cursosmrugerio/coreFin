package com.financiero.core.controller;

import com.financiero.core.service.ParametroService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST específico para el Dashboard del Frontend.
 * Proporciona datos consolidados para la visualización del dashboard.
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Dashboard", description = "Endpoints específicos para el Dashboard del Frontend")
public class DashboardController {

    private final ParametroService parametroService;
    private final Random random = new Random();

    @Operation(
        summary = "Obtener datos completos del dashboard",
        description = "Retorna todos los datos necesarios para el dashboard del frontend: " +
                     "fecha del sistema, saldos consolidados, KPIs y alertas."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Datos del dashboard obtenidos exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<?> getDashboardData() {
        try {
            // Obtener fecha del sistema
            LocalDate fechaSistema = parametroService.dameFechaSistema("001", "001");
            
            // Simular datos del dashboard (en producción vendrían de servicios reales)
            Map<String, Object> dashboardData = Map.of(
                "fechaSistema", Map.of(
                    "fechaSistema", fechaSistema,
                    "fechaReal", LocalDate.now(),
                    "diaHabil", calcularDiaHabil(fechaSistema),
                    "proximoCierre", calcularFinMes(fechaSistema),
                    "finMesAnterior", calcularFinMesAnterior(fechaSistema),
                    "finMesSiguiente", calcularFinMesSiguiente(fechaSistema)
                ),
                "saldos", generarSaldosDemo(),
                "kpis", generarKPIsDemo(),
                "alertas", generarAlertasDemo()
            );
            
            log.info("Datos del dashboard generados para fecha sistema: {}", fechaSistema);
            return ResponseEntity.ok(dashboardData);
            
        } catch (Exception e) {
            log.error("Error obteniendo datos del dashboard", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Obtener solo la fecha del sistema",
        description = "Endpoint específico para obtener solo la información de fecha del sistema"
    )
    @GetMapping("/fecha-sistema")
    public ResponseEntity<?> getFechaSistema() {
        try {
            LocalDate fechaSistema = parametroService.dameFechaSistema("001", "001");
            
            return ResponseEntity.ok(Map.of(
                "fechaSistema", fechaSistema,
                "fechaReal", LocalDate.now(),
                "diaHabil", calcularDiaHabil(fechaSistema),
                "proximoCierre", calcularFinMes(fechaSistema),
                "finMesAnterior", calcularFinMesAnterior(fechaSistema),
                "finMesSiguiente", calcularFinMesSiguiente(fechaSistema),
                "diferenciaDias", fechaSistema.toEpochDay() - LocalDate.now().toEpochDay()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo fecha del sistema", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Obtener saldos consolidados",
        description = "Retorna saldos consolidados para el dashboard"
    )
    @GetMapping("/saldos")
    public ResponseEntity<?> getSaldos() {
        try {
            Map<String, Object> saldos = generarSaldosDemo();
            
            return ResponseEntity.ok(Map.of(
                "saldos", saldos,
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo saldos del dashboard", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Obtener KPIs del sistema",
        description = "Retorna indicadores clave de rendimiento para el dashboard"
    )
    @GetMapping("/kpis")
    public ResponseEntity<?> getKPIs() {
        try {
            Map<String, Object> kpis = generarKPIsDemo();
            
            return ResponseEntity.ok(Map.of(
                "kpis", kpis,
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo KPIs del dashboard", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Obtener alertas del sistema",
        description = "Retorna alertas y notificaciones para el dashboard"
    )
    @GetMapping("/alertas")
    public ResponseEntity<?> getAlertas() {
        try {
            List<Map<String, Object>> alertas = generarAlertasDemo();
            
            return ResponseEntity.ok(Map.of(
                "alertas", alertas,
                "total", alertas.size(),
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo alertas del dashboard", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Health check específico para dashboard
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        try {
            LocalDate fechaSistema = parametroService.dameFechaSistema("001", "001");
            
            return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "DashboardController",
                "fechaSistema", fechaSistema,
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "status", "DOWN",
                "service", "DashboardController",
                "error", e.getMessage(),
                "timestamp", LocalDateTime.now()
            ));
        }
    }

    // ========================================
    // MÉTODOS PRIVADOS PARA GENERAR DATOS DEMO
    // ========================================

    private Map<String, Object> generarSaldosDemo() {
        // Generar saldos realistas con variación
        int baseEfectivo = 100000 + random.nextInt(50000);
        int baseBloqueado = 10000 + random.nextInt(20000);
        int baseDisponible = baseEfectivo - baseBloqueado;
        int limitCredito = 200000;
        
        return Map.of(
            "efectivo", baseEfectivo,
            "bloqueado", baseBloqueado,
            "disponible", baseDisponible,
            "limiteCredito", limitCredito
        );
    }

    private Map<String, Object> generarKPIsDemo() {
        return Map.of(
            "pendientes", 5 + random.nextInt(10),
            "procesados", 30 + random.nextInt(20),
            "t0", 8 + random.nextInt(10),
            "t1", 20 + random.nextInt(15),
            "t2", 5 + random.nextInt(8)
        );
    }

    private List<Map<String, Object>> generarAlertasDemo() {
        LocalDateTime now = LocalDateTime.now();
        
        return List.of(
            Map.of(
                "tipo", "info",
                "mensaje", "Sistema operativo normal",
                "tiempo", now.minusMinutes(1).toString()
            ),
            Map.of(
                "tipo", "success",
                "mensaje", "3 movimientos procesados exitosamente",
                "tiempo", now.minusMinutes(5).toString()
            ),
            Map.of(
                "tipo", "warning",
                "mensaje", "Revisión de límites de crédito programada",
                "tiempo", now.minusMinutes(15).toString()
            )
        );
    }

    private int calcularDiaHabil(LocalDate fecha) {
        LocalDate inicioMes = fecha.withDayOfMonth(1);
        int diasHabiles = 0;
        
        LocalDate actual = inicioMes;
        while (!actual.isAfter(fecha)) {
            // Asumir lunes a viernes como días hábiles (simplificado)
            if (actual.getDayOfWeek().getValue() <= 5) {
                diasHabiles++;
            }
            actual = actual.plusDays(1);
        }
        
        return diasHabiles;
    }

    private LocalDate calcularFinMes(LocalDate fecha) {
        return fecha.withDayOfMonth(fecha.lengthOfMonth());
    }

    private LocalDate calcularFinMesAnterior(LocalDate fecha) {
        return fecha.minusMonths(1).withDayOfMonth(fecha.minusMonths(1).lengthOfMonth());
    }

    private LocalDate calcularFinMesSiguiente(LocalDate fecha) {
        return fecha.plusMonths(1).withDayOfMonth(fecha.plusMonths(1).lengthOfMonth());
    }
}