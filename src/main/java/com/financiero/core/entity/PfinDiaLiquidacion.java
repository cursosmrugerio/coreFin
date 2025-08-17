package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que define los días hábiles de liquidación para el sistema financiero.
 * Complementa a PfinDiaFestivo para determinar fechas correctas de procesamiento.
 */
@Entity
@Table(name = "PFIN_DIA_LIQUIDACION")
@IdClass(PfinDiaLiquidacionId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinDiaLiquidacion {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "F_INFORMACION", nullable = false)
    private LocalDate fecha;

    /**
     * Indica si este día es hábil para liquidaciones
     */
    @Column(name = "ES_HABIL", nullable = false)
    private Boolean esHabil = true;

    /**
     * Día de la semana (1=Lunes, 7=Domingo)
     */
    @Column(name = "DIA_SEMANA", nullable = false)
    private Integer diaSemana;

    /**
     * Tipo de día: 'N' = Normal, 'F' = Festivo, 'S' = Sábado/Domingo, 'E' = Especial
     */
    @Column(name = "TIPO_DIA", length = 1, nullable = false)
    private String tipoDia = "N";

    /**
     * Horario de inicio de operaciones (formato HHMM)
     */
    @Column(name = "HORA_INICIO", length = 4)
    private String horaInicio = "0900";

    /**
     * Horario de fin de operaciones (formato HHMM)
     */
    @Column(name = "HORA_FIN", length = 4)
    private String horaFin = "1700";

    /**
     * Horario límite para operaciones del día (formato HHMM)
     */
    @Column(name = "HORA_LIMITE", length = 4)
    private String horaLimite = "1630";

    /**
     * Indica si permite operaciones fuera del horario normal
     */
    @Column(name = "PERMITE_FUERA_HORARIO", nullable = false)
    private Boolean permiteFueraHorario = false;

    /**
     * Capacidad máxima de procesamiento para el día (número de transacciones)
     */
    @Column(name = "CAPACIDAD_MAXIMA")
    private Integer capacidadMaxima;

    /**
     * Observaciones especiales para el día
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
     * Verifica si es un día normal de operaciones
     */
    public boolean esDiaNormal() {
        return "N".equals(tipoDia) && esHabil;
    }

    /**
     * Verifica si es festivo
     */
    public boolean esFestivo() {
        return "F".equals(tipoDia);
    }

    /**
     * Verifica si es fin de semana
     */
    public boolean esFinDeSemana() {
        return "S".equals(tipoDia) || diaSemana == 6 || diaSemana == 7;
    }

    /**
     * Verifica si es un día especial (horario diferente)
     */
    public boolean esDiaEspecial() {
        return "E".equals(tipoDia);
    }

    /**
     * Verifica si la hora dada está dentro del horario hábil
     */
    public boolean estaEnHorarioHabil(String hora) {
        if (hora == null || horaInicio == null || horaFin == null) {
            return false;
        }
        
        try {
            int horaNum = Integer.parseInt(hora);
            int inicioNum = Integer.parseInt(horaInicio);
            int finNum = Integer.parseInt(horaFin);
            
            return horaNum >= inicioNum && horaNum <= finNum;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Verifica si la hora dada está antes del límite de operaciones
     */
    public boolean estaAntesDelLimite(String hora) {
        if (hora == null || horaLimite == null) {
            return false;
        }
        
        try {
            int horaNum = Integer.parseInt(hora);
            int limiteNum = Integer.parseInt(horaLimite);
            
            return horaNum <= limiteNum;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Calcula las horas hábiles disponibles
     */
    public int calcularHorasHabiles() {
        if (horaInicio == null || horaFin == null || !esHabil) {
            return 0;
        }
        
        try {
            int inicio = Integer.parseInt(horaInicio);
            int fin = Integer.parseInt(horaFin);
            
            int horasInicio = inicio / 100;
            int minutosInicio = inicio % 100;
            int horasFin = fin / 100;
            int minutosFin = fin % 100;
            
            int totalMinutosInicio = horasInicio * 60 + minutosInicio;
            int totalMinutosFin = horasFin * 60 + minutosFin;
            
            return (totalMinutosFin - totalMinutosInicio) / 60;
        } catch (NumberFormatException e) {
            return 8; // Default: 8 horas
        }
    }

    /**
     * Obtiene descripción del día
     */
    public String getDescripcionDia() {
        StringBuilder desc = new StringBuilder();
        
        desc.append(fecha.toString()).append(" - ");
        
        switch (tipoDia) {
            case "N":
                desc.append("Normal");
                break;
            case "F":
                desc.append("Festivo");
                break;
            case "S":
                desc.append("Fin de semana");
                break;
            case "E":
                desc.append("Especial");
                break;
            default:
                desc.append("Desconocido");
        }
        
        if (esHabil) {
            desc.append(" (Hábil: ").append(horaInicio).append("-").append(horaFin).append(")");
        } else {
            desc.append(" (No hábil)");
        }
        
        if (!activo) {
            desc.append(" [INACTIVO]");
        }
        
        return desc.toString();
    }

    /**
     * Verifica si puede procesarse una operación ahora
     */
    public boolean puedeProcestarAhora() {
        if (!esHabil || !activo) {
            return false;
        }
        
        LocalDateTime ahora = LocalDateTime.now();
        if (!ahora.toLocalDate().equals(fecha)) {
            return false; // No es el día correcto
        }
        
        String horaActual = String.format("%02d%02d", ahora.getHour(), ahora.getMinute());
        
        if (permiteFueraHorario) {
            return true;
        } else {
            return estaEnHorarioHabil(horaActual);
        }
    }

    /**
     * Verifica si es el siguiente día hábil después de la fecha dada
     */
    public boolean esSiguienteDiaHabilDespuesDe(LocalDate fechaReferencia) {
        if (fechaReferencia == null || fecha == null) {
            return false;
        }
        
        return fecha.isAfter(fechaReferencia) && esHabil;
    }

    /**
     * Actualiza información de modificación
     */
    public void marcarModificacion(String usuario) {
        cveUsuarioModif = usuario;
        fhModificacion = LocalDateTime.now();
    }

    /**
     * Obtiene el nombre del día de la semana
     */
    public String getNombreDiaSemana() {
        if (diaSemana == null) {
            return "Desconocido";
        }
        
        switch (diaSemana) {
            case 1: return "Lunes";
            case 2: return "Martes";
            case 3: return "Miércoles";
            case 4: return "Jueves";
            case 5: return "Viernes";
            case 6: return "Sábado";
            case 7: return "Domingo";
            default: return "Desconocido";
        }
    }
}