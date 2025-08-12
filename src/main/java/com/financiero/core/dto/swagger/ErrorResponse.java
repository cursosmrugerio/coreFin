package com.financiero.core.dto.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO para documentar las respuestas de error en Swagger
 */
@Data
@Schema(description = "Respuesta de error estándar del sistema")
public class ErrorResponse {

    @Schema(
        description = "Mensaje de error descriptivo",
        example = "El pre-movimiento no puede modificarse en estado: PR"
    )
    private String error;

    @Schema(
        description = "Código de error interno (opcional)",
        example = "INVALID_STATE_TRANSITION"
    )
    private String codigo;

    @Schema(
        description = "Timestamp del error",
        example = "1703765123456"
    )
    private Long timestamp;

    @Schema(
        description = "Información adicional para debugging (opcional)",
        example = "Estado actual: PR, Estado solicitado: NP"
    )
    private String detalles;
}