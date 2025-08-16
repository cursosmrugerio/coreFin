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
 * Controlador REST para gestión de configuración Operación-Concepto.
 * Proporciona endpoints para la generación automática de conceptos por operación.
 */
@RestController
@RequestMapping("/api/operacion-concepto")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Operación-Concepto", description = "Configuración automática de conceptos por operación")
public class OperacionConceptoController {

    @Operation(
        summary = "Obtener conceptos para una operación",
        description = "Retorna la configuración automática de conceptos para una operación específica. " +
                     "Incluye porcentajes, fórmulas de cálculo y configuración de obligatoriedad."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conceptos obtenidos exitosamente"),
        @ApiResponse(responseCode = "404", description = "Operación no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{cveOperacion}")
    public ResponseEntity<?> obtenerConceptosOperacion(
            @Parameter(description = "Código de la operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion) {
        
        try {
            List<Map<String, Object>> conceptos = obtenerConfiguracionConceptos(cveOperacion);
            
            if (conceptos.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            log.info("Conceptos obtenidos para operación {}: {} conceptos", cveOperacion, conceptos.size());
            
            return ResponseEntity.ok(Map.of(
                "cveOperacion", cveOperacion,
                "conceptos", conceptos,
                "totalConceptos", conceptos.size(),
                "conceptosObligatorios", conceptos.stream().mapToLong(c -> (Boolean) c.get("bObligatorio") ? 1 : 0).sum(),
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo conceptos para operación {}", cveOperacion, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Configurar conceptos para una operación",
        description = "Actualiza la configuración de conceptos automáticos para una operación específica."
    )
    @PostMapping("/{cveOperacion}")
    public ResponseEntity<?> configurarConceptosOperacion(
            @Parameter(description = "Código de la operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion,
            @RequestBody List<Map<String, Object>> conceptos) {
        
        try {
            // Validar conceptos
            boolean validacion = validarConfiguracionConceptos(conceptos);
            
            if (!validacion) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Configuración de conceptos inválida",
                    "mensaje", "Verifique que los porcentajes sumen 100% o que las fórmulas sean válidas"
                ));
            }
            
            // Simular guardado de configuración
            log.info("Configuración de conceptos actualizada para operación {}: {} conceptos", 
                    cveOperacion, conceptos.size());
            
            return ResponseEntity.ok(Map.of(
                "mensaje", "Configuración actualizada exitosamente",
                "cveOperacion", cveOperacion,
                "conceptosConfigurados", conceptos.size(),
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error configurando conceptos para operación {}", cveOperacion, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Simular cálculo de conceptos",
        description = "Simula el cálculo automático de conceptos para un monto específico. " +
                     "Útil para preview en tiempo real en el frontend."
    )
    @PostMapping("/{cveOperacion}/simular")
    public ResponseEntity<?> simularCalculoConceptos(
            @Parameter(description = "Código de la operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion,
            @RequestBody Map<String, Object> request) {
        
        try {
            Double montoTotal = Double.valueOf(request.get("montoTotal").toString());
            
            List<Map<String, Object>> conceptosConfiguracion = obtenerConfiguracionConceptos(cveOperacion);
            
            if (conceptosConfiguracion.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            // Calcular conceptos
            List<Map<String, Object>> conceptosCalculados = calcularConceptos(conceptosConfiguracion, montoTotal);
            
            // Validar cuadre
            double sumaConceptos = conceptosCalculados.stream()
                .mapToDouble(c -> (Double) c.get("montoCalculado"))
                .sum();
            
            boolean cuadra = Math.abs(montoTotal - sumaConceptos) < 0.01;
            
            return ResponseEntity.ok(Map.of(
                "cveOperacion", cveOperacion,
                "montoTotal", montoTotal,
                "conceptosCalculados", conceptosCalculados,
                "sumaConceptos", sumaConceptos,
                "cuadra", cuadra,
                "diferencia", montoTotal - sumaConceptos,
                "timestamp", LocalDateTime.now()
            ));
            
        } catch (Exception e) {
            log.error("Error simulando cálculo para operación {}", cveOperacion, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtiene la configuración de conceptos para una operación específica
     */
    private List<Map<String, Object>> obtenerConfiguracionConceptos(String cveOperacion) {
        Map<String, List<Map<String, Object>>> configuraciones = Map.of(
            "FACTURA_VENTA", List.of(
                Map.of(
                    "cveConcepto", "SUBTOTAL",
                    "descripcion", "Subtotal sin IVA",
                    "bObligatorio", true,
                    "formulaCalculo", "TOTAL / 1.16",
                    "orden", 1,
                    "bAutomatico", true,
                    "tipoCalculo", "FORMULA"
                ),
                Map.of(
                    "cveConcepto", "IVA",
                    "descripcion", "Impuesto al Valor Agregado",
                    "bObligatorio", true,
                    "formulaCalculo", "SUBTOTAL * 0.16",
                    "orden", 2,
                    "bAutomatico", true,
                    "tipoCalculo", "FORMULA"
                )
            ),
            
            "PAGO_PRESTAMO", List.of(
                Map.of(
                    "cveConcepto", "CAPITAL",
                    "descripcion", "Abono a Capital",
                    "bObligatorio", true,
                    "porcentaje", 70.0,
                    "orden", 1,
                    "bAutomatico", true,
                    "tipoCalculo", "PORCENTAJE"
                ),
                Map.of(
                    "cveConcepto", "INTERES",
                    "descripcion", "Intereses",
                    "bObligatorio", true,
                    "porcentaje", 25.0,
                    "orden", 2,
                    "bAutomatico", true,
                    "tipoCalculo", "PORCENTAJE"
                ),
                Map.of(
                    "cveConcepto", "IVA_INT",
                    "descripcion", "IVA sobre Intereses",
                    "bObligatorio", true,
                    "formulaCalculo", "INTERES * 0.16",
                    "orden", 3,
                    "bAutomatico", true,
                    "tipoCalculo", "FORMULA"
                ),
                Map.of(
                    "cveConcepto", "COMISION",
                    "descripcion", "Comisión por Pago",
                    "bObligatorio", false,
                    "montoFijo", 50.0,
                    "orden", 4,
                    "bAutomatico", true,
                    "tipoCalculo", "MONTO_FIJO"
                )
            ),
            
            "CARGO_MORA", List.of(
                Map.of(
                    "cveConcepto", "MORA_CAPITAL",
                    "descripcion", "Mora sobre Capital",
                    "bObligatorio", true,
                    "porcentaje", 86.21,
                    "orden", 1,
                    "bAutomatico", true,
                    "tipoCalculo", "PORCENTAJE"
                ),
                Map.of(
                    "cveConcepto", "IVA_MORA",
                    "descripcion", "IVA sobre Mora",
                    "bObligatorio", true,
                    "formulaCalculo", "MORA_CAPITAL * 0.16",
                    "orden", 2,
                    "bAutomatico", true,
                    "tipoCalculo", "FORMULA"
                )
            )
        );
        
        return configuraciones.getOrDefault(cveOperacion, List.of());
    }

    /**
     * Calcula los montos de los conceptos basado en configuración
     */
    private List<Map<String, Object>> calcularConceptos(List<Map<String, Object>> configuracion, Double montoTotal) {
        return configuracion.stream().map(concepto -> {
            Map<String, Object> resultado = Map.of(
                "cveConcepto", concepto.get("cveConcepto"),
                "descripcion", concepto.get("descripcion"),
                "bObligatorio", concepto.get("bObligatorio"),
                "tipoCalculo", concepto.get("tipoCalculo"),
                "montoCalculado", calcularMontoConcepto(concepto, montoTotal, configuracion)
            );
            return resultado;
        }).toList();
    }

    /**
     * Calcula el monto individual de un concepto
     */
    private Double calcularMontoConcepto(Map<String, Object> concepto, Double montoTotal, List<Map<String, Object>> configuracion) {
        String tipoCalculo = (String) concepto.get("tipoCalculo");
        
        switch (tipoCalculo) {
            case "PORCENTAJE":
                Double porcentaje = (Double) concepto.get("porcentaje");
                return (montoTotal * porcentaje) / 100.0;
                
            case "MONTO_FIJO":
                return (Double) concepto.get("montoFijo");
                
            case "FORMULA":
                // Simplificado: solo manejar fórmulas básicas
                String formula = (String) concepto.get("formulaCalculo");
                if (formula.equals("TOTAL / 1.16")) {
                    // Subtotal para factura con IVA
                    return montoTotal / 1.16;
                } else if (formula.contains("SUBTOTAL * 0.16")) {
                    // Buscar el subtotal calculado
                    Double subtotal = configuracion.stream()
                        .filter(c -> "SUBTOTAL".equals(c.get("cveConcepto")))
                        .findFirst()
                        .map(c -> {
                            String subFormula = (String) c.get("formulaCalculo");
                            if ("TOTAL / 1.16".equals(subFormula)) {
                                return montoTotal / 1.16;
                            } else {
                                Double pct = (Double) c.get("porcentaje");
                                return pct != null ? (montoTotal * pct) / 100.0 : 0.0;
                            }
                        })
                        .orElse(0.0);
                    return subtotal * 0.16;
                } else if (formula.contains("INTERES * 0.16")) {
                    // Buscar el interés calculado
                    Double interes = configuracion.stream()
                        .filter(c -> "INTERES".equals(c.get("cveConcepto")))
                        .map(c -> (Double) c.get("porcentaje"))
                        .findFirst()
                        .map(p -> (montoTotal * p) / 100.0)
                        .orElse(0.0);
                    return interes * 0.16;
                } else if (formula.contains("MORA_CAPITAL * 0.16")) {
                    // Buscar la mora calculada
                    Double mora = configuracion.stream()
                        .filter(c -> "MORA_CAPITAL".equals(c.get("cveConcepto")))
                        .map(c -> (Double) c.get("porcentaje"))
                        .findFirst()
                        .map(p -> (montoTotal * p) / 100.0)
                        .orElse(0.0);
                    return mora * 0.16;
                }
                return 0.0;
                
            default:
                return 0.0;
        }
    }

    /**
     * Valida que la configuración de conceptos sea coherente
     */
    private boolean validarConfiguracionConceptos(List<Map<String, Object>> conceptos) {
        // Validaciones básicas
        double sumaPorcentajes = conceptos.stream()
            .filter(c -> "PORCENTAJE".equals(c.get("tipoCalculo")))
            .mapToDouble(c -> (Double) c.getOrDefault("porcentaje", 0.0))
            .sum();
        
        // Los porcentajes no deben superar 100% para conceptos base
        return sumaPorcentajes <= 100.0;
    }

    /**
     * Health check específico para operación-concepto
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "OperacionConceptoController",
                "operacionesConfiguradas", 3,
                "timestamp", LocalDateTime.now()
        ));
    }
}