package com.financiero.core.controller;

import com.financiero.core.entity.PfinSaldo;
import com.financiero.core.entity.PfinSaldoHistorico;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.SaldoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controlador REST para gestión de saldos y consultas financieras.
 * Proporciona endpoints para consultar saldos actuales, históricos y estadísticas.
 */
@RestController
@RequestMapping("/api/saldos")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Saldos", description = "Gestión y consulta de saldos, bloqueos y verificación de fondos")
public class SaldoController {

    private final SaldoService saldoService;

    @Operation(
        summary = "Obtener saldo actual",
        description = "Consulta el saldo actual de una cuenta para un concepto y divisa específicos. " +
                     "Este es el saldo que incluye todos los movimientos procesados reales (estado PR)."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Saldo obtenido exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{gpoEmpresa}/{empresa}/{idCuenta}/{divisa}/{concepto}/actual")
    public ResponseEntity<?> obtenerSaldoActual(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "ID de la cuenta", example = "12345")
            @PathVariable Long idCuenta,
            @Parameter(description = "Código de divisa", example = "MXN")
            @PathVariable String divisa,
            @Parameter(description = "Código del concepto", example = "PRINCIPAL")
            @PathVariable String concepto) {
        
        try {
            BigDecimal saldoActual = saldoService.obtenerSaldoActual(
                    gpoEmpresa, empresa, idCuenta, divisa, concepto);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "divisa", divisa,
                    "concepto", concepto,
                    "saldoActual", saldoActual,
                    "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo saldo actual para cuenta {}, concepto {}", idCuenta, concepto, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener saldo disponible (actual - bloqueado) de una cuenta
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idCuenta}/{divisa}/{concepto}/disponible")
    public ResponseEntity<?> obtenerSaldoDisponible(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta,
            @PathVariable String divisa,
            @PathVariable String concepto) {
        
        try {
            BigDecimal saldoDisponible = saldoService.obtenerSaldoDisponible(
                    gpoEmpresa, empresa, idCuenta, divisa, concepto);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "divisa", divisa,
                    "concepto", concepto,
                    "saldoDisponible", saldoDisponible,
                    "timestamp", System.currentTimeMillis()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo saldo disponible para cuenta {}, concepto {}", idCuenta, concepto, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener todos los saldos de una cuenta
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idCuenta}")
    public ResponseEntity<?> obtenerSaldosCuenta(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta) {
        
        try {
            List<PfinSaldo> saldos = saldoService.obtenerSaldosCuenta(gpoEmpresa, empresa, idCuenta);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "saldos", saldos,
                    "totalConceptos", saldos.size()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo saldos de cuenta {}", idCuenta, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Verificar fondos suficientes",
        description = "Valida si una cuenta tiene fondos suficientes para realizar una operación. " +
                     "Considera el saldo disponible (actual - bloqueado) más el límite de crédito autorizado."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Verificación realizada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos")
    })
    @PostMapping("/{gpoEmpresa}/{empresa}/verificar-fondos")
    public ResponseEntity<?> verificarFondosSuficientes(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "Datos: idCuenta, divisa, concepto, monto a verificar")
            @RequestBody Map<String, Object> request) {
        
        try {
            Long idCuenta = Long.parseLong(request.get("idCuenta").toString());
            String divisa = request.get("divisa").toString();
            String concepto = request.get("concepto").toString();
            BigDecimal monto = new BigDecimal(request.get("monto").toString());
            
            boolean tieneFondos = saldoService.verificarFondosSuficientes(
                    gpoEmpresa, empresa, idCuenta, divisa, concepto, monto);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "divisa", divisa,
                    "concepto", concepto,
                    "montoSolicitado", monto,
                    "tieneFondosSuficientes", tieneFondos,
                    "mensaje", tieneFondos ? "Fondos suficientes" : "Fondos insuficientes"
            ));
            
        } catch (Exception e) {
            log.error("Error verificando fondos suficientes", e);
            return ResponseEntity.badRequest().body(Map.of("error", "Parámetros inválidos o error interno"));
        }
    }

    @Operation(
        summary = "Bloquear saldo",
        description = "Bloquea una cantidad específica del saldo para reservar fondos. " +
                     "El saldo bloqueado no estará disponible para otras operaciones hasta desbloquearse. " +
                     "⚠️ Solo se puede bloquear si hay fondos suficientes."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Saldo bloqueado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Fondos insuficientes o parámetros inválidos")
    })
    @PostMapping("/{gpoEmpresa}/{empresa}/bloquear")
    public ResponseEntity<?> bloquearSaldo(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "Datos: idCuenta, divisa, concepto, monto, usuario")
            @RequestBody Map<String, Object> request) {
        
        try {
            Long idCuenta = Long.parseLong(request.get("idCuenta").toString());
            String divisa = request.get("divisa").toString();
            String concepto = request.get("concepto").toString();
            BigDecimal monto = new BigDecimal(request.get("monto").toString());
            String usuario = request.get("usuario").toString();
            
            boolean bloqueado = saldoService.bloquearSaldo(
                    gpoEmpresa, empresa, idCuenta, divisa, concepto, monto, usuario);
            
            if (bloqueado) {
                return ResponseEntity.ok(Map.of(
                        "mensaje", "Saldo bloqueado exitosamente",
                        "montoBloqueado", monto
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "No se pudo bloquear el saldo - fondos insuficientes"
                ));
            }
            
        } catch (Exception e) {
            log.error("Error bloqueando saldo", e);
            return ResponseEntity.badRequest().body(Map.of("error", "Parámetros inválidos o error interno"));
        }
    }

    /**
     * Desbloquear saldo
     */
    @PostMapping("/{gpoEmpresa}/{empresa}/desbloquear")
    public ResponseEntity<?> desbloquearSaldo(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestBody Map<String, Object> request) {
        
        try {
            Long idCuenta = Long.parseLong(request.get("idCuenta").toString());
            String divisa = request.get("divisa").toString();
            String concepto = request.get("concepto").toString();
            BigDecimal monto = new BigDecimal(request.get("monto").toString());
            String usuario = request.get("usuario").toString();
            
            saldoService.desbloquearSaldo(gpoEmpresa, empresa, idCuenta, divisa, concepto, monto, usuario);
            
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Saldo desbloqueado exitosamente",
                    "montoDesbloqueado", monto
            ));
            
        } catch (Exception e) {
            log.error("Error desbloqueando saldo", e);
            return ResponseEntity.badRequest().body(Map.of("error", "Parámetros inválidos o error interno"));
        }
    }

    /**
     * Obtener histórico de saldos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idCuenta}/{divisa}/{concepto}/historico")
    public ResponseEntity<?> obtenerHistoricoSaldo(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta,
            @PathVariable String divisa,
            @PathVariable String concepto) {
        
        try {
            List<PfinSaldoHistorico> historico = saldoService.obtenerHistoricoSaldo(
                    gpoEmpresa, empresa, idCuenta, divisa, concepto);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "divisa", divisa,
                    "concepto", concepto,
                    "historico", historico,
                    "totalRegistros", historico.size()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo histórico de saldo para cuenta {}, concepto {}", idCuenta, concepto, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener saldo en una fecha específica
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idCuenta}/{divisa}/{concepto}/fecha/{fecha}")
    public ResponseEntity<?> obtenerSaldoEnFecha(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta,
            @PathVariable String divisa,
            @PathVariable String concepto,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        
        try {
            BigDecimal saldoEnFecha = saldoService.obtenerSaldoEnFecha(
                    gpoEmpresa, empresa, idCuenta, divisa, concepto, fecha);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "divisa", divisa,
                    "concepto", concepto,
                    "fecha", fecha,
                    "saldoEnFecha", saldoEnFecha
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo saldo en fecha {} para cuenta {}, concepto {}", fecha, idCuenta, concepto, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Calcular saldo consolidado de una cuenta
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{idCuenta}/consolidado")
    public ResponseEntity<?> calcularSaldoConsolidado(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta) {
        
        try {
            BigDecimal saldoConsolidado = saldoService.calcularSaldoConsolidado(gpoEmpresa, empresa, idCuenta);
            
            return ResponseEntity.ok(Map.of(
                    "idCuenta", idCuenta,
                    "saldoConsolidado", saldoConsolidado,
                    "descripcion", "Suma de todos los conceptos de la cuenta"
            ));
            
        } catch (Exception e) {
            log.error("Error calculando saldo consolidado para cuenta {}", idCuenta, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener resumen de saldos por cuenta
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/resumen")
    public ResponseEntity<?> obtenerResumenSaldos(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            List<Object[]> resumen = saldoService.obtenerResumenSaldosPorCuenta(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "resumenSaldos", resumen,
                    "totalCuentas", resumen.size()
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo resumen de saldos", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtener saldos que requieren atención (alertas)
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/alertas")
    public ResponseEntity<?> obtenerSaldosConAlerta(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            List<PfinSaldo> saldosConAlerta = saldoService.obtenerSaldosConAlerta(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "saldosConAlerta", saldosConAlerta,
                    "totalAlertas", saldosConAlerta.size(),
                    "descripcion", "Saldos negativos, límites excedidos o inconsistencias"
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo saldos con alerta", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Recalcular saldos de una cuenta
     */
    @PostMapping("/{gpoEmpresa}/{empresa}/{idCuenta}/recalcular")
    public ResponseEntity<?> recalcularSaldosCuenta(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable Long idCuenta,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            saldoService.recalcularSaldosCuenta(gpoEmpresa, empresa, idCuenta, usuario);
            
            log.info("Saldos recalculados para cuenta {} por usuario {}", idCuenta, usuario);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Saldos recalculados exitosamente",
                    "idCuenta", idCuenta
            ));
            
        } catch (CoreFinancieroException e) {
            log.error("Error recalculando saldos de cuenta {}: {}", idCuenta, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno recalculando saldos de cuenta {}", idCuenta, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Health check específico para saldos
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "SaldoController",
                "timestamp", System.currentTimeMillis()
        ));
    }
}