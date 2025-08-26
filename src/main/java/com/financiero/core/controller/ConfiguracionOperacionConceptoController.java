package com.financiero.core.controller;

import com.financiero.core.dto.swagger.ErrorResponse;
import com.financiero.core.entity.PfinPreMovimiento;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.PreMovimientoAutomaticoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la funcionalidad de configuración automática
 * de operación-concepto según documento mejora-relacion-operacion-concepto.md
 */
@RestController
@RequestMapping("/api/v1/configuracion-automatica")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Configuración Automática", 
     description = "APIs para generación automática de pre-movimientos con conceptos configurados")
public class ConfiguracionOperacionConceptoController {

    private final PreMovimientoAutomaticoService preMovimientoAutomaticoService;

    @Operation(
        summary = "Crear pre-movimiento automático completo",
        description = "Crea un pre-movimiento con todos sus conceptos generados automáticamente " +
                     "según la configuración de la operación. Implementa el pGeneraPreMovtoAutomatico del documento.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Pre-movimiento creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", 
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Configuración no encontrada",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    @PostMapping("/pre-movimiento")
    public ResponseEntity<?> crearPreMovimientoAutomatico(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001") 
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa,
            
            @Valid @RequestBody PreMovimientoAutomaticoRequest request) {
        
        try {
            log.info("Solicitud de pre-movimiento automático - Operación: {}, Importe: {}", 
                    request.getCveOperacion(), request.getImpTotal());

            PfinPreMovimiento preMovimiento = preMovimientoAutomaticoService.pGeneraPreMovtoAutomatico(
                    cveGpoEmpresa,
                    cveEmpresa,
                    request.getCveOperacion(),
                    request.getIdCuenta(),
                    request.getImpTotal(),
                    request.getFLiquidacion(),
                    request.getCveUsuario()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(PreMovimientoAutomaticoResponse.fromEntity(preMovimiento));

        } catch (CoreFinancieroException e) {
            log.error("Error de negocio creando pre-movimiento automático: {}", e.getMessage());
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("NEGOCIO_ERROR");
            errorResponse.setError(e.getMessage());
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            log.error("Error inesperado creando pre-movimiento automático", e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error interno del servidor");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
        summary = "Obtener configuración de operación",
        description = "Obtiene la configuración completa de conceptos para un tipo de operación",
        responses = {
            @ApiResponse(responseCode = "200", description = "Configuración obtenida exitosamente"),
            @ApiResponse(responseCode = "404", description = "Operación no encontrada o sin configuración",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    @GetMapping("/operacion/{cveOperacion}/conceptos")
    public ResponseEntity<?> obtenerConfiguracionOperacion(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001")
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa,
            
            @Parameter(description = "Clave de operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion) {
        
        try {
            List<PreMovimientoAutomaticoService.ConfiguracionConcepto> configuracion = 
                    preMovimientoAutomaticoService.obtenerConfiguracionOperacionDTO(
                            cveGpoEmpresa, cveEmpresa, cveOperacion);

            if (configuracion.isEmpty()) {
                ErrorResponse errorResponse = new ErrorResponse();
                errorResponse.setCodigo("CONFIG_NOT_FOUND");
                errorResponse.setError("No existe configuración automática para la operación: " + cveOperacion);
                errorResponse.setTimestamp(System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }

            return ResponseEntity.ok(configuracion);

        } catch (Exception e) {
            log.error("Error obteniendo configuración de operación {}", cveOperacion, e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error obteniendo configuración");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
        summary = "Validar configuración de operación",
        description = "Valida que la configuración de una operación sea correcta y completa",
        responses = {
            @ApiResponse(responseCode = "200", description = "Validación completada"),
            @ApiResponse(responseCode = "400", description = "Configuración inválida",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    @GetMapping("/operacion/{cveOperacion}/validar")
    public ResponseEntity<?> validarConfiguracionOperacion(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001")
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa,
            
            @Parameter(description = "Clave de operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion) {
        
        try {
            PreMovimientoAutomaticoService.ResultadoValidacion resultado = 
                    preMovimientoAutomaticoService.validarConfiguracionOperacion(
                            cveGpoEmpresa, cveEmpresa, cveOperacion);

            if (!resultado.isEsValido()) {
                return ResponseEntity.badRequest().body(resultado);
            }

            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            log.error("Error validando configuración de operación {}", cveOperacion, e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error validando configuración");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
        summary = "Verificar si operación tiene configuración automática",
        description = "Verifica si una operación tiene configurada generación automática de conceptos",
        responses = {
            @ApiResponse(responseCode = "200", description = "Verificación completada")
        }
    )
    @GetMapping("/operacion/{cveOperacion}/tiene-configuracion")
    public ResponseEntity<Boolean> tieneConfiguracionAutomatica(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001")
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa,
            
            @Parameter(description = "Clave de operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion) {
        
        boolean tieneConfiguracion = preMovimientoAutomaticoService.tieneConfiguracionAutomatica(
                cveGpoEmpresa, cveEmpresa, cveOperacion);
        
        return ResponseEntity.ok(tieneConfiguracion);
    }

    @Operation(
        summary = "Obtener conceptos disponibles",
        description = "Obtiene la lista de conceptos disponibles para configurar en operaciones",
        responses = {
            @ApiResponse(responseCode = "200", description = "Conceptos obtenidos exitosamente")
        }
    )
    @GetMapping("/conceptos-disponibles")
    public ResponseEntity<?> obtenerConceptosDisponibles(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001")
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa) {
        
        try {
            List<PreMovimientoAutomaticoService.ConceptoDisponibleDTO> conceptos = preMovimientoAutomaticoService.obtenerConceptosDisponibles(
                    cveGpoEmpresa, cveEmpresa);
            return ResponseEntity.ok(conceptos);
        } catch (Exception e) {
            log.error("Error obteniendo conceptos disponibles", e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error obteniendo conceptos disponibles");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
        summary = "Guardar configuración de operación",
        description = "Guarda la configuración automática de conceptos para una operación",
        responses = {
            @ApiResponse(responseCode = "200", description = "Configuración guardada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Configuración inválida",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    @PutMapping("/operacion/{cveOperacion}/conceptos")
    public ResponseEntity<?> guardarConfiguracionOperacion(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001")
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa,
            
            @Parameter(description = "Clave de operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion,
            
            @Valid @RequestBody List<PreMovimientoAutomaticoService.ConfiguracionConceptoRequestDTO> configuracion) {
        
        try {
            log.info("Guardando configuración para operación: {} con {} conceptos", 
                    cveOperacion, configuracion.size());

            preMovimientoAutomaticoService.guardarConfiguracionOperacion(
                    cveGpoEmpresa, cveEmpresa, cveOperacion, configuracion);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Configuración guardada exitosamente",
                    "operacion", cveOperacion,
                    "conceptosConfigurados", configuracion.size()
            ));

        } catch (CoreFinancieroException e) {
            log.error("Error de negocio guardando configuración: {}", e.getMessage());
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("NEGOCIO_ERROR");
            errorResponse.setError(e.getMessage());
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            log.error("Error inesperado guardando configuración", e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error guardando configuración");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
        summary = "Probar configuración de operación",
        description = "Prueba una configuración de conceptos con un importe de ejemplo",
        responses = {
            @ApiResponse(responseCode = "200", description = "Prueba completada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Configuración inválida",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    @PostMapping("/operacion/{cveOperacion}/probar")
    public ResponseEntity<?> probarConfiguracionOperacion(
            @Parameter(description = "Grupo de empresa", example = "001")
            @RequestHeader(value = "X-Grupo-Empresa", defaultValue = "001") String cveGpoEmpresa,
            
            @Parameter(description = "Empresa", example = "001")
            @RequestHeader(value = "X-Empresa", defaultValue = "001") String cveEmpresa,
            
            @Parameter(description = "Clave de operación", example = "FACTURA_VENTA")
            @PathVariable String cveOperacion,
            
            @Valid @RequestBody PruebaConfiguracionRequest request) {
        
        try {
            log.info("Probando configuración para operación: {} con importe: {}", 
                    cveOperacion, request.getImportePrueba());

            PreMovimientoAutomaticoService.PruebaConfiguracionResponseDTO resultado = preMovimientoAutomaticoService.probarConfiguracionOperacion(
                    cveGpoEmpresa, cveEmpresa, cveOperacion, request.getImportePrueba(), request.getConfiguracion());

            return ResponseEntity.ok(resultado);

        } catch (CoreFinancieroException e) {
            log.error("Error de negocio probando configuración: {}", e.getMessage());
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("NEGOCIO_ERROR");
            errorResponse.setError(e.getMessage());
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            log.error("Error inesperado probando configuración", e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error probando configuración");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @Operation(
        summary = "Validar fórmula de cálculo",
        description = "Valida que una fórmula de cálculo sea correcta sintáctica y semánticamente",
        responses = {
            @ApiResponse(responseCode = "200", description = "Fórmula válida"),
            @ApiResponse(responseCode = "400", description = "Fórmula inválida",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        }
    )
    @PostMapping("/validar-formula")
    public ResponseEntity<?> validarFormula(
            @Valid @RequestBody ValidarFormulaRequest request) {
        
        try {
            PreMovimientoAutomaticoService.ValidarFormulaResponseDTO resultado = preMovimientoAutomaticoService.validarFormula(
                    request.getFormula(), request.getConceptosDisponibles());

            if (!resultado.isEsValida()) {
                return ResponseEntity.badRequest().body(resultado);
            }

            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            log.error("Error validando fórmula: {}", request.getFormula(), e);
            ErrorResponse errorResponse = new ErrorResponse();
            errorResponse.setCodigo("INTERNAL_ERROR");
            errorResponse.setError("Error validando fórmula");
            errorResponse.setTimestamp(System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // ============ CLASES DTO ============

    /**
     * Request para crear pre-movimiento automático
     */
    @lombok.Data
    @Schema(description = "Datos para crear un pre-movimiento automático")
    public static class PreMovimientoAutomaticoRequest {
        
        @NotBlank(message = "Clave de operación es requerida")
        @Schema(description = "Tipo de operación", example = "FACTURA_VENTA", required = true)
        private String cveOperacion;
        
        @NotNull(message = "ID de cuenta es requerido")
        @Schema(description = "Identificador de la cuenta", example = "100001", required = true)
        private Long idCuenta;
        
        @NotNull(message = "Importe total es requerido")
        @DecimalMin(value = "0.01", message = "Importe debe ser mayor a cero")
        @Schema(description = "Importe total de la operación", example = "11600.00", required = true)
        private BigDecimal impTotal;
        
        @NotNull(message = "Fecha de liquidación es requerida")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        @Schema(description = "Fecha de liquidación", example = "2025-08-15", required = true)
        private LocalDate fLiquidacion;
        
        @NotBlank(message = "Usuario es requerido")
        @Schema(description = "Usuario que crea la operación", example = "USER01", required = true)
        private String cveUsuario;
        
        @Schema(description = "Divisa", example = "MXN")
        private String cveDivisa = "MXN";
        
        @Schema(description = "Notas adicionales", example = "Factura automática generada")
        private String txNota;
        
        @Schema(description = "Referencia externa", example = "FAC-2025-001")
        private String txReferencia;
    }

    /**
     * Response de pre-movimiento automático creado
     */
    @lombok.Data
    @lombok.Builder
    @Schema(description = "Pre-movimiento automático creado")
    public static class PreMovimientoAutomaticoResponse {
        
        @Schema(description = "ID del pre-movimiento generado", example = "12345")
        private Long idPreMovimiento;
        
        @Schema(description = "Tipo de operación", example = "FACTURA_VENTA")
        private String cveOperacion;
        
        @Schema(description = "ID de cuenta", example = "100001")
        private Long idCuenta;
        
        @Schema(description = "Importe total", example = "11600.00")
        private BigDecimal impTotal;
        
        @Schema(description = "Fecha de operación", example = "2025-08-12")
        private LocalDate fOperacion;
        
        @Schema(description = "Fecha de liquidación", example = "2025-08-15")
        private LocalDate fLiquidacion;
        
        @Schema(description = "Estado", example = "NP")
        private String estado;
        
        @Schema(description = "Mensaje informativo")
        private String mensaje;
        
        public static PreMovimientoAutomaticoResponse fromEntity(PfinPreMovimiento preMovimiento) {
            return PreMovimientoAutomaticoResponse.builder()
                    .idPreMovimiento(preMovimiento.getIdPreMovimiento())
                    .cveOperacion(preMovimiento.getCveOperacion())
                    .idCuenta(preMovimiento.getIdCuenta())
                    .impTotal(preMovimiento.getImpNeto())
                    .fOperacion(preMovimiento.getFOperacion())
                    .fLiquidacion(preMovimiento.getFLiquidacion())
                    .estado(preMovimiento.getSitPreMovimiento())
                    .mensaje("Pre-movimiento creado automáticamente con conceptos configurados")
                    .build();
        }
    }

    /**
     * DTO para conceptos disponibles
     */
    @lombok.Data
    @lombok.Builder
    @Schema(description = "Concepto disponible para configuración")
    public static class ConceptoDisponible {
        @Schema(description = "Clave del concepto", example = "SUBTOTAL")
        private String cveConcepto;
        
        @Schema(description = "Descripción del concepto", example = "Subtotal de la operación")
        private String descripcion;
        
        @Schema(description = "Indica si el concepto está activo", example = "true")
        private boolean activo;
        
        @Schema(description = "Tipo de concepto", example = "CALCULADO")
        private String tipoConcepto;
    }

    /**
     * Request para configurar un concepto
     */
    @lombok.Data
    @Schema(description = "Configuración de un concepto para operación")
    public static class ConfiguracionConceptoRequest {
        @NotBlank(message = "Clave de concepto es requerida")
        @Schema(description = "Clave del concepto", example = "SUBTOTAL", required = true)
        private String cveConcepto;
        
        @NotNull(message = "Orden es requerido")
        @Schema(description = "Orden de procesamiento", example = "1", required = true)
        private Integer orden;
        
        @NotBlank(message = "Tipo de cálculo es requerido")
        @Schema(description = "Tipo de cálculo", example = "PORCENTAJE", required = true, 
                allowableValues = {"PORCENTAJE", "MONTO_FIJO", "FORMULA"})
        private String tipoCalculo;
        
        @NotBlank(message = "Valor es requerido")
        @Schema(description = "Valor para el cálculo", example = "86.21", required = true)
        private String valor;
        
        @Schema(description = "Indica si el concepto es obligatorio", example = "true")
        private boolean bObligatorio = false;
        
        @Schema(description = "Indica si se aplica automáticamente", example = "true")
        private boolean bAutomatico = true;
        
        @Schema(description = "Fórmula de cálculo (solo para tipo FORMULA)", example = "SUBTOTAL * 0.16")
        private String formulaCalculo;
        
        @Schema(description = "Descripción opcional del concepto", example = "Subtotal sin impuestos")
        private String descripcion;
    }

    /**
     * Request para probar configuración
     */
    @lombok.Data
    @Schema(description = "Request para probar configuración de conceptos")
    public static class PruebaConfiguracionRequest {
        @NotNull(message = "Importe de prueba es requerido")
        @DecimalMin(value = "0.01", message = "Importe debe ser mayor a cero")
        @Schema(description = "Importe total para la prueba", example = "11600.00", required = true)
        private BigDecimal importePrueba;
        
        @NotNull(message = "Configuración es requerida")
        @Schema(description = "Configuración de conceptos a probar", required = true)
        private List<PreMovimientoAutomaticoService.ConfiguracionConceptoRequestDTO> configuracion;
    }

    /**
     * Response de prueba de configuración
     */
    @lombok.Data
    @lombok.Builder
    @Schema(description = "Resultado de prueba de configuración")
    public static class PruebaConfiguracionResponse {
        @Schema(description = "Lista de conceptos calculados")
        private List<ConceptoCalculado> conceptos;
        
        @Schema(description = "Total calculado", example = "11600.00")
        private BigDecimal totalCalculado;
        
        @Schema(description = "Indica si la configuración es válida")
        private boolean esValido;
        
        @Schema(description = "Mensajes de validación")
        private List<String> mensajes;
        
        @Schema(description = "Importe original usado para la prueba")
        private BigDecimal importeOriginal;
    }

    /**
     * DTO para concepto calculado en prueba
     */
    @lombok.Data
    @lombok.Builder
    @Schema(description = "Concepto calculado en prueba")
    public static class ConceptoCalculado {
        @Schema(description = "Clave del concepto", example = "SUBTOTAL")
        private String cveConcepto;
        
        @Schema(description = "Descripción del concepto", example = "Subtotal")
        private String descripcion;
        
        @Schema(description = "Orden de procesamiento", example = "1")
        private Integer orden;
        
        @Schema(description = "Tipo de cálculo", example = "PORCENTAJE")
        private String tipoCalculo;
        
        @Schema(description = "Valor configurado", example = "86.21")
        private String valor;
        
        @Schema(description = "Cálculo realizado", example = "11600.00 * 86.21%")
        private String calculoRealizado;
        
        @Schema(description = "Importe calculado", example = "10000.00")
        private BigDecimal importeCalculado;
        
        @Schema(description = "Indica si el cálculo fue exitoso")
        private boolean calculoExitoso;
        
        @Schema(description = "Mensaje de error si lo hay")
        private String mensajeError;
    }

    /**
     * Request para validar fórmula
     */
    @lombok.Data
    @Schema(description = "Request para validar fórmula de cálculo")
    public static class ValidarFormulaRequest {
        @NotBlank(message = "Fórmula es requerida")
        @Schema(description = "Fórmula a validar", example = "SUBTOTAL * 0.16", required = true)
        private String formula;
        
        @Schema(description = "Conceptos disponibles para la fórmula")
        private List<String> conceptosDisponibles;
    }

    /**
     * Response de validación de fórmula
     */
    @lombok.Data
    @lombok.Builder
    @Schema(description = "Resultado de validación de fórmula")
    public static class ValidarFormulaResponse {
        @Schema(description = "Indica si la fórmula es válida")
        private boolean esValida;
        
        @Schema(description = "Mensaje descriptivo del resultado")
        private String mensaje;
        
        @Schema(description = "Errores encontrados en la fórmula")
        private List<String> errores;
        
        @Schema(description = "Conceptos referenciados en la fórmula")
        private List<String> conceptosReferenciados;
        
        @Schema(description = "Fórmula analizada")
        private String formula;
    }
}