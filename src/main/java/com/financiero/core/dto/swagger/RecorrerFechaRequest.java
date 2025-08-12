package com.financiero.core.dto.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO para documentar las peticiones de recorrer fecha en Swagger
 */
@Data
@Schema(description = "Petición para avanzar la fecha del sistema")
public class RecorrerFechaRequest {

    @Schema(
        description = "Usuario que ejecuta la operación",
        example = "admin123",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String usuario;

    @Schema(
        description = "Número de días a avanzar",
        example = "1",
        defaultValue = "1",
        minimum = "1",
        maximum = "30"
    )
    private Integer dias;

    @Schema(
        description = "Razón del cambio de fecha",
        example = "Procesamiento de fin de día"
    )
    private String motivo;
}