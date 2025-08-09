package com.financiero.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Aplicación principal del Core Financiero
 * 
 * Sistema de gestión de transacciones financieras con control de estados,
 * fechas y conceptos detallados, migrado desde Oracle PL/SQL a Java/Spring Boot.
 * 
 * Características principales:
 * - Gestión de pre-movimientos y movimientos
 * - Control de estados (NP -> PV -> PR / CA)
 * - Sistema complejo de fechas y días hábiles
 * - Procesamiento transaccional de operaciones financieras
 * 
 * @author Core Financiero Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableTransactionManagement
public class CoreFinancieroApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoreFinancieroApplication.class, args);
    }
}