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
    @Column(name = "FECHA", nullable = false)
    private LocalDate fecha;

    /**
     * Nombre descriptivo del día festivo
     */
    @Column(name = "NOMBRE_FESTIVO", length = 100, nullable = false)
    private String nombreFestivo;

    /**
     * Tipo de día festivo: 'N' = Nacional, 'L' = Local, 'B' = Bancario
     */
    @Column(name = "TIPO_FESTIVO", length = 1, nullable = false)
    private String tipoFestivo = "N";

    /**
     * Indica si es un festivo fijo (misma fecha cada año) o móvil
     */
    @Column(name = "ES_FIJO", nullable = false)
    private Boolean esFijo = true;

    /**
     * Año al que aplica este festivo (para festivos móviles)
     */
    @Column(name = "ANIO", nullable = false)
    private Integer anio;

    /**
     * Mes del año (1-12)
     */
    @Column(name = "MES", nullable = false)
    private Integer mes;

    /**
     * Día del mes
     */
    @Column(name = "DIA", nullable = false)
    private Integer dia;

    /**
     * Observaciones adicionales
     */
    @Column(name = "OBSERVACIONES", length = 200)
    private String observaciones;

    /**
     * Indica si está activo para cálculos
     */
    @Column(name = "ACTIVO", nullable = false)
    private Boolean activo = true;

    // Campos de auditoría

    @Column(name = "CVE_USUARIO_CREACION", length = 20, nullable = false)
    private String cveUsuarioCreacion;

    @Column(name = "FH_CREACION", nullable = false)
    private LocalDateTime fhCreacion = LocalDateTime.now();

    @Column(name = "CVE_USUARIO_MODIF", length = 20)
    private String cveUsuarioModif;

    @Column(name = "FH_MODIFICACION")
    private LocalDateTime fhModificacion;

    @Column(name = "LOG_IP_ADDRESS", length = 45)
    private String logIpAddress;

    @Column(name = "LOG_OS_USER", length = 50)
    private String logOsUser;

    @Column(name = "LOG_HOST", length = 100)
    private String logHost;

    // Métodos de conveniencia

    /**
     * Verifica si es un día festivo nacional
     */
    public boolean esNacional() {
        return "N".equals(tipoFestivo);
    }

    /**
     * Verifica si es un día festivo local
     */
    public boolean esLocal() {
        return "L".equals(tipoFestivo);
    }

    /**
     * Verifica si es un día festivo bancario
     */
    public boolean esBancario() {
        return "B".equals(tipoFestivo);
    }

    /**
     * Verifica si este festivo aplica al año dado
     */
    public boolean aplicaAlAnio(int anioConsulta) {
        if (esFijo != null && esFijo) {
            return true; // Los festivos fijos aplican a todos los años
        } else {
            return anio != null && anio.equals(anioConsulta);
        }
    }

    /**
     * Obtiene la fecha del festivo para un año específico
     */
    public LocalDate getFechaParaAnio(int anioConsulta) {
        if (esFijo != null && esFijo && mes != null && dia != null) {
            return LocalDate.of(anioConsulta, mes, dia);
        } else if (anio != null && anio.equals(anioConsulta)) {
            return fecha;
        } else {
            return null;
        }
    }

    /**
     * Verifica si la fecha coincide con este festivo en el año dado
     */
    public boolean coincideCon(LocalDate fechaConsulta) {
        if (fechaConsulta == null || !activo) {
            return false;
        }

        if (esFijo != null && esFijo) {
            return fechaConsulta.getMonthValue() == mes && fechaConsulta.getDayOfMonth() == dia;
        } else {
            return fechaConsulta.equals(fecha);
        }
    }

    /**
     * Obtiene descripción completa del festivo
     */
    public String getDescripcionCompleta() {
        StringBuilder desc = new StringBuilder();
        
        desc.append(nombreFestivo);
        
        if (fecha != null) {
            desc.append(" (").append(fecha).append(")");
        } else if (mes != null && dia != null) {
            desc.append(String.format(" (%d/%d)", dia, mes));
        }
        
        switch (tipoFestivo) {
            case "N":
                desc.append(" - Nacional");
                break;
            case "L":
                desc.append(" - Local");
                break;
            case "B":
                desc.append(" - Bancario");
                break;
        }
        
        if (!activo) {
            desc.append(" [INACTIVO]");
        }
        
        return desc.toString();
    }

    /**
     * Verifica si es un festivo del año actual
     */
    public boolean esDelAnioActual() {
        int anioActual = LocalDate.now().getYear();
        return aplicaAlAnio(anioActual);
    }

    /**
     * Actualiza información de modificación
     */
    public void marcarModificacion(String usuario) {
        cveUsuarioModif = usuario;
        fhModificacion = LocalDateTime.now();
    }
}