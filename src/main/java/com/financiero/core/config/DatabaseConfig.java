package com.financiero.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configuración de base de datos para el Core Financiero
 * 
 * Configura:
 * - Repositorios JPA
 * - Gestión de transacciones
 * - Auditoría de entidades (futuro)
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.financiero.core.repository")
@EnableTransactionManagement
public class DatabaseConfig {
    
    // Configuraciones adicionales de base de datos se agregarán aquí
    // Por ejemplo: auditoría, configuraciones específicas de Hibernate, etc.
}