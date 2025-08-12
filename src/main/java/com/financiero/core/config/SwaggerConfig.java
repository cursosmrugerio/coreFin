package com.financiero.core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de Swagger/OpenAPI para documentación de la API del Core Financiero.
 * 
 * La documentación estará disponible en:
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI coreFinancieroOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Core Financiero API")
                        .version("1.0.0")
                        .description("""
                                **Sistema de Core Financiero** desarrollado en Java/Spring Boot
                                
                                Este sistema proporciona funcionalidades completas para:
                                
                                ### 🏦 **Funcionalidades Principales**
                                - **Pre-movimientos**: Intenciones de transacción que no afectan saldos
                                - **Movimientos**: Transacciones definitivas que SÍ afectan saldos
                                - **Saldos**: Consulta, bloqueo y gestión de saldos por cuenta
                                - **Parámetros**: Gestión del sistema (fechas, configuraciones)
                                
                                ### 🔄 **Estados de Transacciones**
                                - **NP**: No Procesado (modificable)
                                - **PV**: Procesado Virtual (reversible, no afecta saldos)
                                - **PR**: Procesado Real (definitivo, afecta saldos)
                                - **CA**: Cancelado (irreversible)
                                
                                ### 📊 **Características del Sistema**
                                - Trazabilidad completa de todas las operaciones
                                - Validaciones de negocio en tiempo real
                                - Gestión de días hábiles y fechas del sistema
                                - Conceptos automáticos por tipo de operación
                                - Auditoria completa de cambios
                                
                                ### 🚀 **Para Desarrolladores Frontend**
                                - Todas las respuestas incluyen códigos HTTP estándar
                                - Manejo consistente de errores con mensajes descriptivos
                                - CORS habilitado para desarrollo local
                                - Paginación estándar con Spring Data
                                - Filtros flexibles en consultas
                                """)
                        .termsOfService("Uso interno - Sistema Core Financiero")
                        .contact(new Contact()
                                .name("Equipo Core Financiero")
                                .email("core.financiero@empresa.com")
                                .url("https://empresa.com/core-financiero"))
                        .license(new License()
                                .name("Licencia Propietaria")
                                .url("https://empresa.com/licencia")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor de Desarrollo"),
                        new Server()
                                .url("https://api.empresa.com/core-financiero")
                                .description("Servidor de Producción")))
                .tags(List.of(
                        new Tag()
                                .name("Pre-movimientos")
                                .description("📝 **Intenciones de transacción** - Operaciones que NO afectan saldos hasta procesarse"),
                        new Tag()
                                .name("Movimientos")
                                .description("💰 **Transacciones definitivas** - Operaciones que SÍ afectan saldos automáticamente"),
                        new Tag()
                                .name("Saldos")
                                .description("💳 **Gestión de saldos** - Consultas, bloqueos y verificación de fondos"),
                        new Tag()
                                .name("Parámetros")
                                .description("⚙️ **Configuración del sistema** - Fechas operativas y parámetros generales"),
                        new Tag()
                                .name("Sistema")
                                .description("🔧 **Herramientas del sistema** - Health checks y validación de base de datos"),
                        new Tag()
                                .name("Utilidades")
                                .description("🛠️ **Funciones auxiliares** - Validaciones y herramientas de soporte")
                ));
    }
}