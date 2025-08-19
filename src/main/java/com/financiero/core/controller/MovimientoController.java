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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST para gestión de movimientos definitivos.
 * Maneja el procesamiento de pre-movimientos a movimientos que SÍ afectan saldos.
 */
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Movimientos", description = "Gestión de transacciones definitivas que SÍ afectan saldos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    @Operation(
        summary = "Procesar pre-movimiento",
        description = "Convierte un pre-movimiento en movimiento definitivo. " +
                     "Cambia el estado del pre-movimiento a 'PV' y crea el movimiento en estado 'PV' (Procesado Virtual). " +
                     "Aún no afecta saldos hasta confirmarse."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Movimiento creado exitosamente",
            content = @Content(schema = @Schema(implementation = PfinMovimiento.class))),
        @ApiResponse(responseCode = "400", description = "Pre-movimiento no válido o error en datos"),
        @ApiResponse(responseCode = "404", description = "Pre-movimiento no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{gpoEmpresa}/{empresa}/procesar/{idPreMovimiento}")
    public ResponseEntity<?> procesarPreMovimiento(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "ID del pre-movimiento a procesar", example = "1")
            @PathVariable Long idPreMovimiento,
            @Parameter(description = "Usuario que procesa la operación")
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

    @Operation(
        summary = "Confirmar movimiento (PV → PR)",
        description = "Confirma un movimiento procesado virtual convirtiéndolo en definitivo. " +
                     "⚠️ **IMPORTANTE**: Esta operación AFECTA SALDOS automáticamente. " +
                     "El movimiento pasa a estado 'PR' (Procesado Real) y solo puede cancelarse mediante reversa."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movimiento confirmado y saldos actualizados",
            content = @Content(schema = @Schema(implementation = PfinMovimiento.class))),
        @ApiResponse(responseCode = "400", description = "Movimiento no puede confirmarse o fecha inválida"),
        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}/confirmar")
    public ResponseEntity<?> confirmarMovimiento(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "ID del movimiento a confirmar", example = "1")
            @PathVariable Long idMovimiento,
            @Parameter(description = "Usuario que confirma la operación")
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

    @Operation(
        summary = "Cancelar movimiento real (PR → CA)",
        description = "Cancela un movimiento procesado real generando automáticamente un movimiento de reversa. " +
                     "Esta operación REVIERTE EL IMPACTO EN SALDOS creando una transacción contraria. " +
                     "Ambos movimientos (original y reversa) quedan en el historial para auditoría."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movimiento cancelado y reversa creada"),
        @ApiResponse(responseCode = "400", description = "Movimiento no puede cancelarse"),
        @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{gpoEmpresa}/{empresa}/{idMovimiento}/cancelar")
    public ResponseEntity<?> cancelarMovimientoReal(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "ID del movimiento a cancelar", example = "1")
            @PathVariable Long idMovimiento,
            @Parameter(description = "Usuario y motivo de la cancelación")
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
    @Operation(
        summary = "Obtener resumen de estados de movimientos",
        description = "Obtiene un resumen consolidado con conteos e importes por cada estado (NP, PV, PR, CA). " +
                     "Incluye tanto pre-movimientos como movimientos definitivos."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resumen obtenido exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{gpoEmpresa}/{empresa}/resumen-estados")
    public ResponseEntity<?> obtenerResumenEstados(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa) {
        
        try {
            List<Map<String, Object>> resumenEstados = movimientoService.obtenerResumenEstados(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "estados", resumenEstados,
                    "timestamp", System.currentTimeMillis(),
                    "totalEstados", resumenEstados.size()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo resumen de estados", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener lista completa de estados de movimientos (pre-movimientos + movimientos)
     */
    @Operation(
        summary = "Obtener lista completa de estados de movimientos",
        description = "Obtiene una lista combinada de pre-movimientos y movimientos con todos sus estados. " +
                     "Útil para mostrar el flujo completo de transacciones en la interfaz de usuario."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{gpoEmpresa}/{empresa}/estados-movimientos")
    public ResponseEntity<?> obtenerEstadosMovimientos(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa) {
        
        try {
            List<Map<String, Object>> estadosMovimientos = movimientoService
                    .obtenerEstadosMovimientosCombinados(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "movimientos", estadosMovimientos,
                    "total", estadosMovimientos.size(),
                    "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo estados de movimientos", e);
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