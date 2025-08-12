package com.financiero.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Sistema", description = "Monitoreo de salud y estado del sistema")
public class HealthController {
    
    @Operation(
        summary = "Health Check General",
        description = "Verifica el estado general del sistema Core Financiero. " +
                     "Retorna información básica del servicio y timestamp actual."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Sistema operativo correctamente")
    })
    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "timestamp", LocalDateTime.now(),
            "service", "Core Financiero",
            "version", "1.0.0-SNAPSHOT"
        ));
    }
}