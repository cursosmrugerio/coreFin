package com.financiero.core.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST para gestión de operaciones financieras.
 * Proporciona endpoints para el catálogo de operaciones disponibles.
 */
@RestController
@RequestMapping("/api/operaciones")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Operaciones", description = "Gestión del catálogo de operaciones financieras")
public class OperacionController {

    @Operation(
        summary = "Obtener operaciones disponibles",
        description = "Retorna el catálogo completo de operaciones financieras disponibles en el sistema. " +
                     "Cada operación incluye su código, descripción y tipo de afectación al saldo."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Operaciones obtenidas exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public ResponseEntity<?> obtenerOperaciones() {
        try {
            // Datos demo de operaciones disponibles
            List<Map<String, Object>> operaciones = List.of(
                Map.of(
                    "cveOperacion", "FACTURA_VENTA",
                    "descripcion", "Facturación de Venta",
                    "cveAfectaSaldo", "D",
                    "descripcionAfectacion", "Débito - Disminuye el saldo"
                ),
                Map.of(
                    "cveOperacion", "PAGO_PRESTAMO",
                    "descripcion", "Pago de Préstamo",
                    "cveAfectaSaldo", "I",
                    "descripcionAfectacion", "Incremento - Aumenta el saldo"
                ),
                Map.of(
                    "cveOperacion", "CARGO_MORA",
                    "descripcion", "Cargo por Mora",
                    "cveAfectaSaldo", "D",
                    "descripcionAfectacion", "Débito - Disminuye el saldo"
                ),
                Map.of(
                    "cveOperacion", "ABONO_INTERES",
                    "descripcion", "Abono de Intereses",
                    "cveAfectaSaldo", "I",
                    "descripcionAfectacion", "Incremento - Aumenta el saldo"
                ),
                Map.of(
                    "cveOperacion", "COMISION_SERVICIO",
                    "descripcion", "Comisión por Servicio",
                    "cveAfectaSaldo", "D",
                    "descripcionAfectacion", "Débito - Disminuye el saldo"
                ),
                Map.of(
                    "cveOperacion", "DEPOSITO_GARANTIA",
                    "descripcion", "Depósito en Garantía",
                    "cveAfectaSaldo", "I",
                    "descripcionAfectacion", "Incremento - Aumenta el saldo"
                )
            );
            
            log.info("Operaciones disponibles consultadas: {} operaciones", operaciones.size());
            
            return ResponseEntity.ok(Map.of(
                "operaciones", operaciones,
                "total", operaciones.size(),
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo operaciones disponibles", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Obtener operación específica",
        description = "Retorna los detalles de una operación específica por su código."
    )
    @GetMapping("/{cveOperacion}")
    public ResponseEntity<?> obtenerOperacion(
            @Parameter(description = "Código de la operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion) {
        
        try {
            // Buscar operación específica (simulado)
            Map<String, Object> operaciones = Map.of(
                "FACTURA_VENTA", Map.of(
                    "cveOperacion", "FACTURA_VENTA",
                    "descripcion", "Facturación de Venta",
                    "cveAfectaSaldo", "D",
                    "cveMercado", "NORMAL",
                    "bAutomatico", true,
                    "descripcionCompleta", "Registro de ventas de productos o servicios con generación automática de IVA"
                ),
                "PAGO_PRESTAMO", Map.of(
                    "cveOperacion", "PAGO_PRESTAMO",
                    "descripcion", "Pago de Préstamo",
                    "cveAfectaSaldo", "I",
                    "cveMercado", "PRESTAMO",
                    "bAutomatico", true,
                    "descripcionCompleta", "Registro de pagos de préstamos con cálculo automático de capital, intereses y comisiones"
                ),
                "CARGO_MORA", Map.of(
                    "cveOperacion", "CARGO_MORA",
                    "descripcion", "Cargo por Mora",
                    "cveAfectaSaldo", "D",
                    "cveMercado", "NORMAL",
                    "bAutomatico", true,
                    "descripcionCompleta", "Aplicación automática de cargos por pagos tardíos o vencidos"
                )
            );
            
            Object operacion = operaciones.get(cveOperacion);
            
            if (operacion != null) {
                return ResponseEntity.ok(operacion);
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Error obteniendo operación {}", cveOperacion, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Validar operación",
        description = "Valida si una operación específica existe y está disponible para uso."
    )
    @GetMapping("/{cveOperacion}/validar")
    public ResponseEntity<?> validarOperacion(
            @Parameter(description = "Código de la operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion) {
        
        try {
            // Lista de operaciones válidas
            List<String> operacionesValidas = List.of(
                "FACTURA_VENTA", "PAGO_PRESTAMO", "CARGO_MORA", 
                "ABONO_INTERES", "COMISION_SERVICIO", "DEPOSITO_GARANTIA"
            );
            
            boolean esValida = operacionesValidas.contains(cveOperacion);
            
            return ResponseEntity.ok(Map.of(
                "cveOperacion", cveOperacion,
                "esValida", esValida,
                "mensaje", esValida ? "Operación válida y disponible" : "Operación no encontrada o no disponible",
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error validando operación {}", cveOperacion, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Health check específico para operaciones
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "OperacionController",
                "operacionesDisponibles", 6,
                "timestamp", LocalDateTime.now()
        ));
    }
}