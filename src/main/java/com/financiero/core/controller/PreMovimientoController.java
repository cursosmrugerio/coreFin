package com.financiero.core.controller;

import com.financiero.core.entity.PfinPreMovimiento;
import com.financiero.core.entity.PfinPreMovimientoDet;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.PreMovimientoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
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
 * Controlador REST para gestión de pre-movimientos (intenciones de transacción).
 * Expone endpoints para el manejo completo del ciclo de vida de pre-movimientos.
 */
@RestController
@RequestMapping("/api/pre-movimientos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Pre-movimientos", description = "Gestión de intenciones de transacción que NO afectan saldos")
public class PreMovimientoController {

    private final PreMovimientoService preMovimientoService;

    @Operation(
        summary = "Crear nuevo pre-movimiento",
        description = "Crea una nueva intención de transacción en estado 'NP' (No Procesado). " +
                     "Genera automáticamente los conceptos según la configuración de la operación."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Pre-movimiento creado exitosamente",
            content = @Content(schema = @Schema(implementation = PfinPreMovimiento.class))),
        @ApiResponse(responseCode = "400", description = "Error en los datos de entrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/{gpoEmpresa}/{empresa}")
    public ResponseEntity<?> crearPreMovimiento(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001") 
            @PathVariable String empresa,
            @Parameter(description = "Datos del pre-movimiento a crear")
            @Valid @RequestBody PfinPreMovimiento preMovimiento) {
        
        try {
            PfinPreMovimiento resultado = preMovimientoService.crearPreMovimiento(gpoEmpresa, empresa, preMovimiento);
            
            log.info("Pre-movimiento creado: {}", resultado.getIdPreMovimiento());
            return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error creando pre-movimiento: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno creando pre-movimiento", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Obtener pre-movimiento por ID",
        description = "Consulta un pre-movimiento específico por su identificador único."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pre-movimiento encontrado",
            content = @Content(schema = @Schema(implementation = PfinPreMovimiento.class))),
        @ApiResponse(responseCode = "404", description = "Pre-movimiento no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}")
    public ResponseEntity<?> obtenerPreMovimiento(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "ID único del pre-movimiento", example = "1")
            @PathVariable Long idPreMovimiento) {
        
        try {
            Optional<PfinPreMovimiento> preMovimiento = preMovimientoService
                    .obtenerPreMovimientoPorId(gpoEmpresa, empresa, idPreMovimiento);
            
            if (preMovimiento.isPresent()) {
                return ResponseEntity.ok(preMovimiento.get());
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Error obteniendo pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener un pre-movimiento con sus conceptos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}/conceptos")
    public ResponseEntity<?> obtenerPreMovimientoConConceptos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idPreMovimiento) {
        
        try {
            Optional<PfinPreMovimiento> preMovimiento = preMovimientoService
                    .obtenerPreMovimientoConConceptos(gpoEmpresa, empresa, idPreMovimiento);
            
            if (preMovimiento.isPresent()) {
                return ResponseEntity.ok(preMovimiento.get());
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Error obteniendo pre-movimiento con conceptos {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Listar pre-movimientos con filtros y paginación
     */
    @GetMapping("/{gpoEmpresa}/{empresa}")
    public ResponseEntity<?> listarPreMovimientos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long idCuenta,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Pageable pageable) {
        
        try {
            Page<PfinPreMovimiento> resultados = preMovimientoService.listarPreMovimientos(
                    gpoEmpresa, empresa, estado, idCuenta, fechaInicio, fechaFin, pageable);
            
            return ResponseEntity.ok(resultados);
            
        } catch (Exception e) {
            log.error("Error listando pre-movimientos", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Actualizar un pre-movimiento
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}")
    public ResponseEntity<?> actualizarPreMovimiento(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idPreMovimiento,
            @Valid @RequestBody PfinPreMovimiento preMovimientoActualizado) {
        
        try {
            PfinPreMovimiento resultado = preMovimientoService.actualizarPreMovimiento(
                    gpoEmpresa, empresa, idPreMovimiento, preMovimientoActualizado);
            
            log.info("Pre-movimiento actualizado: {}", idPreMovimiento);
            return ResponseEntity.ok(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error actualizando pre-movimiento {}: {}", idPreMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno actualizando pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Agregar concepto a un pre-movimiento
     */
    @PostMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}/conceptos")
    public ResponseEntity<?> agregarConcepto(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idPreMovimiento,
            @Valid @RequestBody PfinPreMovimientoDet concepto) {
        
        try {
            PfinPreMovimientoDet resultado = preMovimientoService.agregarConcepto(
                    gpoEmpresa, empresa, idPreMovimiento, concepto);
            
            log.info("Concepto agregado al pre-movimiento {}: {}", idPreMovimiento, concepto.getCveConcepto());
            return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error agregando concepto a pre-movimiento {}: {}", idPreMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno agregando concepto a pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Cambiar estado del pre-movimiento",
        description = "Cambia el estado del pre-movimiento siguiendo las reglas de transición: " +
                     "NP → PV, NP → PR, NP → CA, PV → PR, PV → CA, PR → CA. " +
                     "Un estado CA (Cancelado) es irreversible."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado cambiado exitosamente",
            content = @Content(schema = @Schema(implementation = PfinPreMovimiento.class))),
        @ApiResponse(responseCode = "400", description = "Transición de estado no válida"),
        @ApiResponse(responseCode = "404", description = "Pre-movimiento no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}/estado")
    public ResponseEntity<?> cambiarEstado(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "ID único del pre-movimiento", example = "1")
            @PathVariable Long idPreMovimiento,
            @Parameter(description = "Estado: 'PV' (Procesado Virtual), 'PR' (Procesado Real), 'CA' (Cancelado) y usuario")
            @RequestBody Map<String, String> request) {
        
        try {
            String nuevoEstado = request.get("estado");
            String usuario = request.get("usuario");
            
            if (nuevoEstado == null || usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Estado y usuario son requeridos"));
            }
            
            PfinPreMovimiento resultado = preMovimientoService.cambiarEstado(
                    gpoEmpresa, empresa, idPreMovimiento, nuevoEstado, usuario);
            
            log.info("Estado cambiado para pre-movimiento {}: {}", idPreMovimiento, nuevoEstado);
            return ResponseEntity.ok(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error cambiando estado de pre-movimiento {}: {}", idPreMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno cambiando estado de pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Cancelar pre-movimiento
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}/cancelar")
    public ResponseEntity<?> cancelarPreMovimiento(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idPreMovimiento,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            String motivo = request.get("motivo");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinPreMovimiento resultado = preMovimientoService.cancelarPreMovimiento(
                    gpoEmpresa, empresa, idPreMovimiento, usuario, motivo);
            
            log.info("Pre-movimiento {} cancelado por: {}", idPreMovimiento, usuario);
            return ResponseEntity.ok(resultado);
            
        } catch (CoreFinancieroException e) {
            log.error("Error cancelando pre-movimiento {}: {}", idPreMovimiento, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno cancelando pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener pre-movimientos pendientes de procesamiento
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/pendientes")
    public ResponseEntity<?> obtenerPendientes(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            List<PfinPreMovimiento> pendientes = preMovimientoService
                    .obtenerPendientesDeProcesamientos(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "pendientes", pendientes,
                    "total", pendientes.size()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo pre-movimientos pendientes", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Validar consistencia de conceptos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idPreMovimiento}/validar-conceptos")
    public ResponseEntity<?> validarConsistenciaConceptos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idPreMovimiento) {
        
        try {
            boolean esConsistente = preMovimientoService.validarConsistenciaConceptos(
                    gpoEmpresa, empresa, idPreMovimiento);
            
            return ResponseEntity.ok(Map.of(
                    "esConsistente", esConsistente,
                    "mensaje", esConsistente ? "Conceptos cuadran correctamente" : "Conceptos no cuadran"
            ));
            
        } catch (CoreFinancieroException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error validando consistencia de conceptos para pre-movimiento {}", idPreMovimiento, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener estadísticas de pre-movimientos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/estadisticas")
    public ResponseEntity<?> obtenerEstadisticas(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        
        try {
            Object[] estadisticas = preMovimientoService.obtenerEstadisticasPorFecha(
                    gpoEmpresa, empresa, fechaInicio, fechaFin);
            
            return ResponseEntity.ok(Map.of(
                    "estadisticasPorFecha", estadisticas[0],
                    "totalNoProcesados", estadisticas[1],
                    "totalProcesadosVirtuales", estadisticas[2],
                    "importeNoProcesados", estadisticas[3]
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo estadísticas de pre-movimientos", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Health check específico para pre-movimientos
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "PreMovimientoController",
                "timestamp", System.currentTimeMillis()
        ));
    }
}