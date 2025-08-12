package com.financiero.core.dto.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO para documentar las peticiones de cambio de estado en Swagger
 */
@Data
@Schema(description = "Petición para cambiar el estado de un pre-movimiento o movimiento")
public class EstadoTransicionRequest {

    @Schema(
        description = "Nuevo estado a asignar", 
        example = "PV",
        allowableValues = {"PV", "PR", "CA"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String estado;

    @Schema(
        description = "Usuario que realiza el cambio de estado",
        example = "usuario123",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String usuario;
}