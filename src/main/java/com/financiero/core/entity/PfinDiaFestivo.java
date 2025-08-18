package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que define los días festivos para el cálculo de días hábiles.
 * Esencial para determinar fechas de liquidación correctas.
 */
@Entity
@Table(name = "PFIN_DIA_FESTIVO")
@IdClass(PfinDiaFestivoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinDiaFestivo {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "CVE_PAIS", length = 2, nullable = false)
    private String cvePais;

    @Id
    @Column(name = "F_DIA_FESTIVO", nullable = false)
    private LocalDate fechaFestivo;

    /**
     * Descripción de la festividad
     */
    @Column(name = "DESC_FESTIVIDAD", length = 100)
    private String descripcionFestividad;

    /**
     * Indica si está activo para cálculos
     */
    @Column(name = "B_ACTIVO", length = 1, nullable = false)
    private String activo = "S";

    /**
     * Fecha de creación
     */
    @Column(name = "F_CREACION")
    private LocalDate fechaCreacion;

    /**
     * Usuario que creó el registro
     */
    @Column(name = "CVE_USUARIO_CREACION", length = 20)
    private String cveUsuarioCreacion;

    // Métodos de conveniencia

    /**
     * Verifica si está activo
     */
    public boolean isActivo() {
        return "S".equals(activo);
    }

    /**
     * Verifica si la fecha coincide con este festivo
     */
    public boolean coincideCon(LocalDate fechaConsulta) {
        if (fechaConsulta == null || !isActivo()) {
            return false;
        }
        return fechaConsulta.equals(fechaFestivo);
    }

    /**
     * Obtiene descripción completa del festivo
     */
    public String getDescripcionCompleta() {
        StringBuilder desc = new StringBuilder();
        
        if (descripcionFestividad != null) {
            desc.append(descripcionFestividad);
        } else {
            desc.append("Día festivo");
        }
        
        if (fechaFestivo != null) {
            desc.append(" (").append(fechaFestivo).append(")");
        }
        
        desc.append(" - País: ").append(cvePais);
        
        if (!isActivo()) {
            desc.append(" [INACTIVO]");
        }
        
        return desc.toString();
    }

    /**
     * Verifica si es un festivo del año actual
     */
    public boolean esDelAnioActual() {
        if (fechaFestivo == null) {
            return false;
        }
        int anioActual = LocalDate.now().getYear();
        return fechaFestivo.getYear() == anioActual;
    }
}