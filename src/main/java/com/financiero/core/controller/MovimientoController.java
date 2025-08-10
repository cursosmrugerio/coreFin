package com.financiero.core.controller;

import com.financiero.core.entity.PfinMovimiento;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para gestión de movimientos definitivos.
 * Maneja el procesamiento de pre-movimientos a movimientos que SÍ afectan saldos.
 */
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MovimientoController {

    private final MovimientoService movimientoService;

    /**
     * Procesar un pre-movimiento convirtiéndolo en movimiento definitivo
     */
    @PostMapping("/{gpoEmpresa}/{empresa}/procesar/{idPreMovimiento}")
    public ResponseEntity<?> procesarPreMovimiento(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idPreMovimiento,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinMovimiento resultado = movimientoService.procesarPreMovimiento(
                    gpoEmpresa, empresa, idPreMovimiento, usuario);
            
            log.info("Pre-movimiento {} procesado a movimiento {}", idPreMovimiento, resultado.getIdMovimiento());
            return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error procesando pre-movimiento {}: {}", idPreMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno procesando pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Confirmar un movimiento procesado virtual (PV → PR)
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}/confirmar")
    public ResponseEntity<?> confirmarMovimiento(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idMovimiento,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinMovimiento resultado = movimientoService.confirmarMovimiento(
                    gpoEmpresa, empresa, idMovimiento, usuario);
            
            log.info("Movimiento {} confirmado y saldos actualizados", idMovimiento);
            return ResponseEntity.ok(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error confirmando movimiento {}: {}", idMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno confirmando movimiento {}", idMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Reversar un movimiento procesado virtual (PV → CA)
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}/reversar")
    public ResponseEntity<?> reversarMovimiento(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idMovimiento,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            String motivo = request.get("motivo");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinMovimiento resultado = movimientoService.reversarMovimiento(
                    gpoEmpresa, empresa, idMovimiento, usuario, motivo);
            
            log.info("Movimiento {} reversado por usuario: {}", idMovimiento, usuario);
            return ResponseEntity.ok(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error reversando movimiento {}: {}", idMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno reversando movimiento {}", idMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Cancelar un movimiento procesado real (genera movimiento de reversa)
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}/cancelar")
    public ResponseEntity<?> cancelarMovimientoReal(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idMovimiento,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            String motivo = request.get("motivo");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinMovimiento movimientoReversa = movimientoService.cancelarMovimientoReal(
                    gpoEmpresa, empresa, idMovimiento, usuario, motivo);
            
            log.info("Movimiento real {} cancelado, creada reversa {}", idMovimiento, movimientoReversa.getIdMovimiento());
            return ResponseEntity.ok(Map.of(
                    "movimientoOriginal", idMovimiento,
                    "movimientoReversa", movimientoReversa,
                    "mensaje", "Movimiento cancelado exitosamente"
            ));
            
        } catch (CoreFinancieroException e) {
            log.error("Error cancelando movimiento real {}: {}", idMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno cancelando movimiento real {}", idMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener un movimiento por ID
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}")
    public ResponseEntity<?> obtenerMovimiento(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idMovimiento) {
        
        try {
            Optional<PfinMovimiento> movimiento = movimientoService
                    .obtenerMovimientoPorId(gpoEmpresa, empresa, idMovimiento);
            
            if (movimiento.isPresent()) {
                return ResponseEntity.ok(movimiento.get());
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Error obteniendo movimiento {}", idMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener un movimiento con sus conceptos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}/conceptos")
    public ResponseEntity<?> obtenerMovimientoConConceptos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idMovimiento) {
        
        try {
            Optional<PfinMovimiento> movimiento = movimientoService
                    .obtenerMovimientoConConceptos(gpoEmpresa, empresa, idMovimiento);
            
            if (movimiento.isPresent()) {
                return ResponseEntity.ok(movimiento.get());
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Error obteniendo movimiento con conceptos {}", idMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Listar movimientos con filtros y paginación
     */
    @GetMapping("/{gpoEmpresa}/{empresa}")
    public ResponseEntity<?> listarMovimientos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long idCuenta,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Pageable pageable) {
        
        try {
            Page<PfinMovimiento> resultados = movimientoService.listarMovimientos(
                    gpoEmpresa, empresa, estado, idCuenta, fechaInicio, fechaFin, pageable);
            
            return ResponseEntity.ok(resultados);
            
        } catch (Exception e) {
            log.error("Error listando movimientos", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener movimientos por cuenta
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/cuenta/{idCuenta}")
    public ResponseEntity<?> obtenerMovimientosPorCuenta(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta) {
        
        try {
            List<PfinMovimiento> movimientos = movimientoService
                    .obtenerMovimientosPorCuenta(gpoEmpresa, empresa, idCuenta);
            
            return ResponseEntity.ok(Map.of(
                    "movimientos", movimientos,
                    "total", movimientos.size(),
                    "idCuenta", idCuenta
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo movimientos de cuenta {}", idCuenta, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener estadísticas de movimientos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/estadisticas")
    public ResponseEntity<?> obtenerEstadisticas(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        
        try {
            Object[] estadisticas = movimientoService.obtenerEstadisticasPorFecha(
                    gpoEmpresa, empresa, fechaInicio, fechaFin);
            
            return ResponseEntity.ok(Map.of(
                    "estadisticasPorFecha", estadisticas[0],
                    "totalProcesadosVirtuales", estadisticas[1],
                    "totalProcesadosReales", estadisticas[2],
                    "importeProcesadoReal", estadisticas[3]
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo estadísticas de movimientos", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener resumen de estados de movimientos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/resumen-estados")
    public ResponseEntity<?> obtenerResumenEstados(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            // Aquí podrías agregar un método específico al servicio para obtener conteos por estado
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Endpoint para resumen de estados implementado",
                    "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo resumen de estados", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Health check específico para movimientos
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "MovimientoController",
                "timestamp", System.currentTimeMillis()
        ));
    }
}