package com.financiero.core.controller;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.service.ParametroService;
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
 * Controlador REST para gestión de parámetros del sistema financiero.
 * Incluye funcionalidades equivalentes a PKG_PROCESOS (dameFechaSistema, RecorreFecha).
 */
@RestController
@RequestMapping("/api/parametros")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Parámetros", description = "Gestión de parámetros del sistema y funciones equivalentes a PKG_PROCESOS")
public class ParametroController {

    private final ParametroService parametroService;

    @Operation(
        summary = "Dame Fecha Sistema",
        description = "**Función equivalente a PKG_PROCESOS.dameFechaSistema()** \n\n" +
                     "Obtiene la fecha operativa actual del sistema financiero. Esta fecha puede ser diferente " +
                     "a la fecha real del servidor para propósitos de simulación o procesamiento histórico."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Fecha del sistema obtenida exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error obteniendo fecha del sistema")
    })
    @GetMapping("/{gpoEmpresa}/{empresa}/fecha-sistema")
    public ResponseEntity<?> obtenerFechaSistema(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa) {
        
        try {
            LocalDate fechaSistema = parametroService.dameFechaSistema(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "fechaSistema", fechaSistema,
                    "fechaReal", LocalDate.now(),
                    "diferenciaDias", fechaSistema.toEpochDay() - LocalDate.now().toEpochDay(),
                    "mensaje", "Fecha del sistema obtenida exitosamente"
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo fecha del sistema para empresa {}-{}", gpoEmpresa, empresa, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error obteniendo fecha del sistema"));
        }
    }

    @Operation(
        summary = "Recorrer Fecha",
        description = "**Función equivalente a PKG_PROCESOS.RecorreFecha()** \n\n" +
                     "Avanza la fecha operativa del sistema el número de días especificado (por defecto 1). " +
                     "⚠️ **IMPORTANTE**: Esta operación afecta todos los procesos que dependen de la fecha del sistema."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Fecha avanzada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o restricción de negocio"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{gpoEmpresa}/{empresa}/recorrer-fecha")
    public ResponseEntity<?> recorreFecha(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa,
            @Parameter(description = "Usuario y días a avanzar (por defecto 1)")
            @RequestBody Map<String, Object> request) {
        
        try {
            String usuario = (String) request.get("usuario");
            Integer dias = (Integer) request.getOrDefault("dias", 1);
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            LocalDate fechaAnterior = parametroService.dameFechaSistema(gpoEmpresa, empresa);
            LocalDate nuevaFecha = parametroService.recorreFecha(gpoEmpresa, empresa, dias, usuario);
            
            log.info("Fecha del sistema recorrida de {} a {} por usuario: {}", fechaAnterior, nuevaFecha, usuario);
            
            return ResponseEntity.ok(Map.of(
                    "fechaAnterior", fechaAnterior,
                    "fechaNueva", nuevaFecha,
                    "diasAvanzados", dias,
                    "usuario", usuario,
                    "mensaje", "Fecha del sistema avanzada exitosamente"
            ));
            
        } catch (CoreFinancieroException e) {
            log.error("Error recorriendo fecha del sistema: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno recorriendo fecha del sistema", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Establece una fecha específica como fecha del sistema
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/establecer-fecha-sistema")
    public ResponseEntity<?> establecerFechaSistema(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestBody Map<String, String> request) {
        
        try {
            String fechaStr = request.get("fecha");
            String usuario = request.get("usuario");
            
            if (fechaStr == null || usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Fecha y usuario son requeridos"));
            }
            
            LocalDate nuevaFecha = LocalDate.parse(fechaStr);
            LocalDate fechaAnterior = parametroService.dameFechaSistema(gpoEmpresa, empresa);
            
            parametroService.establecerFechaSistema(gpoEmpresa, empresa, nuevaFecha, usuario);
            
            log.info("Fecha del sistema establecida a {} por usuario: {}", nuevaFecha, usuario);
            
            return ResponseEntity.ok(Map.of(
                    "fechaAnterior", fechaAnterior,
                    "fechaNueva", nuevaFecha,
                    "usuario", usuario,
                    "mensaje", "Fecha del sistema establecida exitosamente"
            ));
            
        } catch (CoreFinancieroException e) {
            log.error("Error estableciendo fecha del sistema: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno estableciendo fecha del sistema", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Reinicia la fecha del sistema a la fecha actual
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/reiniciar-fecha-sistema")
    public ResponseEntity<?> reiniciarFechaSistema(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            LocalDate fechaAnterior = parametroService.dameFechaSistema(gpoEmpresa, empresa);
            LocalDate fechaActual = parametroService.reiniciarFechaSistema(gpoEmpresa, empresa, usuario);
            
            log.info("Fecha del sistema reiniciada a {} por usuario: {}", fechaActual, usuario);
            
            return ResponseEntity.ok(Map.of(
                    "fechaAnterior", fechaAnterior,
                    "fechaActual", fechaActual,
                    "usuario", usuario,
                    "mensaje", "Fecha del sistema reiniciada a fecha actual"
            ));
            
        } catch (Exception e) {
            log.error("Error reiniciando fecha del sistema", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    @Operation(
        summary = "Estado completo del sistema",
        description = "Obtiene el estado operativo completo del sistema incluyendo: " +
                     "fecha del sistema vs fecha real, diferencia en días, modo de operación y disponibilidad."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado del sistema obtenido exitosamente"),
        @ApiResponse(responseCode = "500", description = "Error obteniendo estado del sistema")
    })
    @GetMapping("/{gpoEmpresa}/{empresa}/estado-sistema")
    public ResponseEntity<?> obtenerEstadoSistema(
            @Parameter(description = "Código del grupo de empresa", example = "001")
            @PathVariable String gpoEmpresa,
            @Parameter(description = "Código de la empresa", example = "001")
            @PathVariable String empresa) {
        
        try {
            ParametroService.EstadoSistema estado = parametroService.obtenerEstadoSistema(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "fechaSistema", estado.getFechaSistema(),
                    "fechaReal", estado.getFechaReal(),
                    "diferenciaDias", estado.getDiferenciaDias(),
                    "puedeOperar", estado.isPuedeOperar(),
                    "modoOperacion", estado.getModoOperacion(),
                    "estado", estado.isPuedeOperar() ? "OPERATIVO" : "MANTENIMIENTO"
            ));
            
        } catch (Exception e) {
            log.error("Error obteniendo estado del sistema", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Lista todos los parámetros activos
     */
    @GetMapping("/{gpoEmpresa}/{empresa}")
    public ResponseEntity<?> listarParametros(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa) {
        
        try {
            List<PfinParametro> parametros = parametroService.listarParametros(gpoEmpresa, empresa);
            
            return ResponseEntity.ok(Map.of(
                    "parametros", parametros,
                    "total", parametros.size()
            ));
            
        } catch (Exception e) {
            log.error("Error listando parámetros para empresa {}-{}", gpoEmpresa, empresa, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Obtiene un parámetro específico
     */
    @GetMapping("/{gpoEmpresa}/{empresa}/{cveMedio}")
    public ResponseEntity<?> obtenerParametro(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable String cveMedio) {
        
        try {
            return parametroService.obtenerParametro(gpoEmpresa, empresa, cveMedio)
                    .map(parametro -> ResponseEntity.ok(parametro))
                    .orElse(ResponseEntity.notFound().build());
            
        } catch (Exception e) {
            log.error("Error obteniendo parámetro {} para empresa {}-{}", cveMedio, gpoEmpresa, empresa, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Establece un parámetro de texto
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{cveMedio}/texto")
    public ResponseEntity<?> establecerParametroTexto(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable String cveMedio,
            @RequestBody Map<String, String> request) {
        
        try {
            String valor = request.get("valor");
            String usuario = request.get("usuario");
            
            if (valor == null || usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Valor y usuario son requeridos"));
            }
            
            PfinParametro parametro = parametroService.establecerParametroTexto(gpoEmpresa, empresa, cveMedio, valor, usuario);
            
            log.info("Parámetro de texto {} establecido por usuario: {}", cveMedio, usuario);
            return ResponseEntity.ok(parametro);
            
        } catch (Exception e) {
            log.error("Error estableciendo parámetro de texto {}", cveMedio, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Establece un parámetro numérico
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{cveMedio}/numero")
    public ResponseEntity<?> establecerParametroNumerico(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable String cveMedio,
            @RequestBody Map<String, Object> request) {
        
        try {
            BigDecimal valor = new BigDecimal(request.get("valor").toString());
            String usuario = (String) request.get("usuario");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinParametro parametro = parametroService.establecerParametroNumerico(gpoEmpresa, empresa, cveMedio, valor, usuario);
            
            log.info("Parámetro numérico {} establecido por usuario: {}", cveMedio, usuario);
            return ResponseEntity.ok(parametro);
            
        } catch (Exception e) {
            log.error("Error estableciendo parámetro numérico {}", cveMedio, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Establece un parámetro de fecha
     */
    @PutMapping("/{gpoEmpresa}/{empresa}/{cveMedio}/fecha")
    public ResponseEntity<?> establecerParametroFecha(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable String cveMedio,
            @RequestBody Map<String, String> request) {
        
        try {
            LocalDate valor = LocalDate.parse(request.get("valor"));
            String usuario = request.get("usuario");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            PfinParametro parametro = parametroService.establecerParametroFecha(gpoEmpresa, empresa, cveMedio, valor, usuario);
            
            log.info("Parámetro de fecha {} establecido por usuario: {}", cveMedio, usuario);
            return ResponseEntity.ok(parametro);
            
        } catch (Exception e) {
            log.error("Error estableciendo parámetro de fecha {}", cveMedio, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Desactiva un parámetro
     */
    @DeleteMapping("/{gpoEmpresa}/{empresa}/{cveMedio}")
    public ResponseEntity<?> desactivarParametro(
            @PathVariable String gpoEmpresa,
            @PathVariable String empresa,
            @PathVariable String cveMedio,
            @RequestBody Map<String, String> request) {
        
        try {
            String usuario = request.get("usuario");
            
            if (usuario == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Usuario es requerido"));
            }
            
            parametroService.desactivarParametro(gpoEmpresa, empresa, cveMedio, usuario);
            
            log.info("Parámetro {} desactivado por usuario: {}", cveMedio, usuario);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Parámetro desactivado exitosamente",
                    "parametro", cveMedio,
                    "usuario", usuario
            ));
            
        } catch (CoreFinancieroException e) {
            log.error("Error desactivando parámetro {}: {}", cveMedio, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error interno desactivando parámetro {}", cveMedio, e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno del servidor"));
        }
    }

    /**
     * Health check específico para parámetros
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "ParametroController",
                "timestamp", System.currentTimeMillis(),
                "funciones", Map.of(
                        "dameFechaSistema", "/api/parametros/{gpo}/{emp}/fecha-sistema",
                        "recorreFecha", "/api/parametros/{gpo}/{emp}/recorrer-fecha",
                        "establecerFecha", "/api/parametros/{gpo}/{emp}/establecer-fecha-sistema"
                )
        ));
    }
}