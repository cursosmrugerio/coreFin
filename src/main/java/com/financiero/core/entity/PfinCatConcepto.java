package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

/**
 * Entidad que representa el catálogo de conceptos financieros.
 * Define los tipos de conceptos en los que se pueden desglosar las operaciones.
 */
@Entity
@Table(name = "PFIN_CAT_CONCEPTO")
@IdClass(PfinCatConceptoId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinCatConcepto {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "CVE_CONCEPTO", length = 20, nullable = false)
    private String cveConcepto;

    @Column(name = "DESC_CONCEPTO", length = 100, nullable = false)
    private String descConcepto;

    /**
     * Tipo de concepto: 'PRINCIPAL', 'ACCESORIO', 'IMPUESTO'
     */
    @Column(name = "TIPO_CONCEPTO", length = 20, nullable = false)
    private String tipoConcepto;

    /**
     * Estado activo/inactivo
     */
    @Column(name = "B_ACTIVO", length = 1, nullable = false)
    private String bActivo = "S";

    @Column(name = "F_CREACION", nullable = false)
    private LocalDate fCreacion;

    @Column(name = "CVE_USUARIO_CREACION", length = 20, nullable = false)
    private String cveUsuarioCreacion;

    // Relaciones

    /**
     * Configuraciones de operación que usan este concepto
     */
    @OneToMany(mappedBy = "concepto", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PfinCatOperacionConcepto> operacionesConfiguracion;

    /**
     * Detalles de pre-movimientos que usan este concepto
     */
    @OneToMany(mappedBy = "concepto", fetch = FetchType.LAZY)
    private List<PfinPreMovimientoDet> preMovimientosDetalle;

    /**
     * Detalles de movimientos que usan este concepto
     */
    @OneToMany(mappedBy = "concepto", fetch = FetchType.LAZY)
    private List<PfinMovimientoDet> movimientosDetalle;

    /**
     * Plantillas de concepto que usan este concepto
     */
    @OneToMany(mappedBy = "concepto", fetch = FetchType.LAZY)
    private List<PfinPlantillaConcepto> plantillas;

    // Métodos de conveniencia

    public boolean esPrincipal() {
        return "PRINCIPAL".equals(tipoConcepto);
    }

    public boolean esAccesorio() {
        return "ACCESORIO".equals(tipoConcepto);
    }

    public boolean esImpuesto() {
        return "IMPUESTO".equals(tipoConcepto);
    }

    public boolean isActivo() {
        return "S".equals(bActivo);
    }
}