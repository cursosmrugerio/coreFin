package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que define los límites de crédito por cuenta y divisa.
 * Controla los sobregiros permitidos y los límites operativos.
 */
@Entity
@Table(name = "PFIN_LIMITE_CREDITO")
@IdClass(PfinLimiteCreditoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinLimiteCredito {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "ID_CUENTA", nullable = false)
    private Long idCuenta;

    @Id
    @Column(name = "CVE_DIVISA", length = 3, nullable = false)
    private String cveDivisa = "MXN";

    /**
     * Límite de crédito autorizado
     */
    @Column(name = "LIMITE_AUTORIZADO", precision = 15, scale = 2, nullable = false)
    private BigDecimal limiteAutorizado = BigDecimal.ZERO;

    /**
     * Límite disponible (autorizado - utilizado)
     */
    @Column(name = "LIMITE_DISPONIBLE", precision = 15, scale = 2, nullable = false)
    private BigDecimal limiteDisponible = BigDecimal.ZERO;

    /**
     * Límite utilizado actualmente
     */
    @Column(name = "LIMITE_UTILIZADO", precision = 15, scale = 2, nullable = false)
    private BigDecimal limiteUtilizado = BigDecimal.ZERO;

    /**
     * Límite bloqueado por operaciones pendientes
     */
    @Column(name = "LIMITE_BLOQUEADO", precision = 15, scale = 2, nullable = false)
    private BigDecimal limiteBloqueado = BigDecimal.ZERO;

    /**
     * Línea de crédito temporal adicional
     */
    @Column(name = "LINEA_TEMPORAL", precision = 15, scale = 2)
    private BigDecimal lineaTemporal = BigDecimal.ZERO;

    /**
     * Fecha de vencimiento de la línea temporal
     */
    @Column(name = "F_VENCIMIENTO_TEMPORAL")
    private LocalDate fVencimientoTemporal;

    /**
     * Tipo de límite: 'P' = Permanente, 'T' = Temporal, 'E' = Emergencia
     */
    @Column(name = "TIPO_LIMITE", length = 1, nullable = false)
    private String tipoLimite = "P";

    /**
     * Fecha de inicio de vigencia
     */
    @Column(name = "F_INICIO_VIGENCIA", nullable = false)
    private LocalDate fInicioVigencia = LocalDate.now();

    /**
     * Fecha de fin de vigencia
     */
    @Column(name = "F_FIN_VIGENCIA")
    private LocalDate fFinVigencia;

    /**
     * Tasa de interés por sobregiro (anual)
     */
    @Column(name = "TASA_SOBREGIRO", precision = 8, scale = 4)
    private BigDecimal tasaSobregiro;

    /**
     * Comisión por uso de línea de crédito
     */
    @Column(name = "COMISION_USO", precision = 8, scale = 4)
    private BigDecimal comisionUso;

    /**
     * Días de gracia sin intereses
     */
    @Column(name = "DIAS_GRACIA")
    private Integer diasGracia = 0;

    /**
     * Límite diario de operaciones
     */
    @Column(name = "LIMITE_DIARIO", precision = 15, scale = 2)
    private BigDecimal limiteDiario;

    /**
     * Límite por operación individual
     */
    @Column(name = "LIMITE_POR_OPERACION", precision = 15, scale = 2)
    private BigDecimal limitePorOperacion;

    /**
     * Número máximo de operaciones por día
     */
    @Column(name = "MAX_OPERACIONES_DIA")
    private Integer maxOperacionesDia;

    /**
     * Estado del límite: 'A' = Activo, 'S' = Suspendido, 'C' = Cancelado
     */
    @Column(name = "ESTADO", length = 1, nullable = false)
    private String estado = "A";

    /**
     * Motivo de la última modificación
     */
    @Column(name = "MOTIVO_MODIFICACION", length = 200)
    private String motivoModificacion;

    /**
     * Observaciones adicionales
     */
    @Column(name = "OBSERVACIONES", length = 500)
    private String observaciones;

    // Campos de control de revisión

    /**
     * Fecha de última revisión del límite
     */
    @Column(name = "F_ULTIMA_REVISION")
    private LocalDate fUltimaRevision;

    /**
     * Fecha de próxima revisión
     */
    @Column(name = "F_PROXIMA_REVISION")
    private LocalDate fProximaRevision;

    /**
     * Usuario que autorizó el límite
     */
    @Column(name = "CVE_USUARIO_AUTORIZACION", length = 20)
    private String cveUsuarioAutorizacion;

    /**
     * Fecha de autorización
     */
    @Column(name = "F_AUTORIZACION")
    private LocalDate fAutorizacion;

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

    // Métodos de conveniencia para estados

    /**
     * Verifica si el límite está activo
     */
    public boolean estaActivo() {
        return "A".equals(estado) && estaVigente();
    }

    /**
     * Verifica si el límite está suspendido
     */
    public boolean estaSuspendido() {
        return "S".equals(estado);
    }

    /**
     * Verifica si el límite está cancelado
     */
    public boolean estaCancelado() {
        return "C".equals(estado);
    }

    /**
     * Verifica si el límite está vigente por fechas
     */
    public boolean estaVigente() {
        LocalDate hoy = LocalDate.now();
        
        if (fInicioVigencia != null && hoy.isBefore(fInicioVigencia)) {
            return false;
        }
        
        if (fFinVigencia != null && hoy.isAfter(fFinVigencia)) {
            return false;
        }
        
        return true;
    }

    /**
     * Verifica si la línea temporal está vigente
     */
    public boolean lineaTemporalVigente() {
        if (lineaTemporal == null || lineaTemporal.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        if (fVencimientoTemporal != null && LocalDate.now().isAfter(fVencimientoTemporal)) {
            return false;
        }
        
        return true;
    }

    // Métodos de cálculo

    /**
     * Calcula el límite total disponible (incluyendo temporal)
     */
    public BigDecimal calcularLimiteTotal() {
        BigDecimal total = limiteAutorizado != null ? limiteAutorizado : BigDecimal.ZERO;
        
        if (lineaTemporalVigente()) {
            total = total.add(lineaTemporal);
        }
        
        return total;
    }

    /**
     * Recalcula el límite disponible
     */
    public void recalcularDisponible() {
        BigDecimal total = calcularLimiteTotal();
        BigDecimal usado = limiteUtilizado != null ? limiteUtilizado : BigDecimal.ZERO;
        BigDecimal bloqueado = limiteBloqueado != null ? limiteBloqueado : BigDecimal.ZERO;
        
        limiteDisponible = total.subtract(usado).subtract(bloqueado);
    }

    /**
     * Verifica si hay límite disponible para el monto solicitado
     */
    public boolean hayLimiteDisponible(BigDecimal monto) {
        if (monto == null || !estaActivo()) {
            return false;
        }
        
        return limiteDisponible.compareTo(monto) >= 0;
    }

    /**
     * Utiliza una parte del límite
     */
    public boolean utilizarLimite(BigDecimal monto) {
        if (!hayLimiteDisponible(monto)) {
            return false;
        }
        
        if (limiteUtilizado == null) {
            limiteUtilizado = BigDecimal.ZERO;
        }
        
        limiteUtilizado = limiteUtilizado.add(monto);
        recalcularDisponible();
        
        return true;
    }

    /**
     * Libera una parte del límite utilizado
     */
    public void liberarLimite(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        
        if (limiteUtilizado == null) {
            limiteUtilizado = BigDecimal.ZERO;
        }
        
        limiteUtilizado = limiteUtilizado.subtract(monto).max(BigDecimal.ZERO);
        recalcularDisponible();
    }

    /**
     * Bloquea una parte del límite
     */
    public boolean bloquearLimite(BigDecimal monto) {
        if (!hayLimiteDisponible(monto)) {
            return false;
        }
        
        if (limiteBloqueado == null) {
            limiteBloqueado = BigDecimal.ZERO;
        }
        
        limiteBloqueado = limiteBloqueado.add(monto);
        recalcularDisponible();
        
        return true;
    }

    /**
     * Desbloquea una parte del límite
     */
    public void desbloquearLimite(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        
        if (limiteBloqueado == null) {
            limiteBloqueado = BigDecimal.ZERO;
        }
        
        limiteBloqueado = limiteBloqueado.subtract(monto).max(BigDecimal.ZERO);
        recalcularDisponible();
    }

    /**
     * Calcula el porcentaje de utilización del límite
     */
    public BigDecimal calcularPorcentajeUso() {
        BigDecimal total = calcularLimiteTotal();
        
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal usado = limiteUtilizado != null ? limiteUtilizado : BigDecimal.ZERO;
        
        return usado.multiply(new BigDecimal("100"))
                   .divide(total, 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Verifica si el límite necesita revisión
     */
    public boolean necesitaRevision() {
        return fProximaRevision != null && 
               LocalDate.now().isAfter(fProximaRevision);
    }

    /**
     * Obtiene descripción del estado del límite
     */
    public String getDescripcionEstado() {
        StringBuilder desc = new StringBuilder();
        
        desc.append("Límite: $").append(calcularLimiteTotal());
        desc.append(", Usado: $").append(limiteUtilizado);
        desc.append(", Disponible: $").append(limiteDisponible);
        desc.append(" (").append(calcularPorcentajeUso()).append("% usado)");
        
        switch (estado) {
            case "A":
                if (estaVigente()) {
                    desc.append(" [ACTIVO]");
                } else {
                    desc.append(" [VENCIDO]");
                }
                break;
            case "S":
                desc.append(" [SUSPENDIDO]");
                break;
            case "C":
                desc.append(" [CANCELADO]");
                break;
        }
        
        if (lineaTemporalVigente()) {
            desc.append(" + Temporal: $").append(lineaTemporal);
        }
        
        if (necesitaRevision()) {
            desc.append(" [REQUIERE REVISIÓN]");
        }
        
        return desc.toString();
    }

    /**
     * Actualiza información de modificación
     */
    public void marcarModificacion(String usuario, String motivo) {
        cveUsuarioModif = usuario;
        fhModificacion = LocalDateTime.now();
        motivoModificacion = motivo;
    }

    /**
     * Programa próxima revisión (por defecto 1 año)
     */
    public void programarProximaRevision(int mesesAdelante) {
        fUltimaRevision = LocalDate.now();
        fProximaRevision = fUltimaRevision.plusMonths(mesesAdelante);
    }
}