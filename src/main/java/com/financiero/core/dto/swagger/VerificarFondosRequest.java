package com.financiero.core.dto.swagger;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO para documentar las peticiones de verificación de fondos en Swagger
 */
@Data
@Schema(description = "Petición para verificar si hay fondos suficientes")
public class VerificarFondosRequest {

    @Schema(
        description = "ID de la cuenta a verificar",
        example = "12345",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long idCuenta;

    @Schema(
        description = "Código de divisa",
        example = "MXN",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String divisa;

    @Schema(
        description = "Código del concepto",
        example = "PRINCIPAL",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String concepto;

    @Schema(
        description = "Monto a verificar",
        example = "15000.50",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private BigDecimal monto;
}