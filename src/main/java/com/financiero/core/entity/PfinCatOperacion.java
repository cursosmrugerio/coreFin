package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

/**
 * Entidad que representa el catálogo de operaciones financieras.
 * Define los tipos de transacciones que puede realizar el sistema.
 */
@Entity
@Table(name = "PFIN_CAT_OPERACION")
@IdClass(PfinCatOperacionId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinCatOperacion {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "CVE_OPERACION", length = 20, nullable = false)
    private String cveOperacion;

    @Column(name = "DESC_OPERACION", length = 100, nullable = false)
    private String descOperacion;

    /**
     * Tipo de operación: 'I' = Ingreso, 'D' = Débito, 'N' = No afecta saldo
     */
    @Column(name = "CVE_TIP_OPERACION", length = 1, nullable = false)
    private String cveTipOperacion;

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
     * Configuraciones de conceptos automáticos para esta operación
     */
    @OneToMany(mappedBy = "operacion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PfinCatOperacionConcepto> conceptosConfiguracion;

    /**
     * Pre-movimientos que usan esta operación
     */
    @OneToMany(mappedBy = "operacion", fetch = FetchType.LAZY)
    private List<PfinPreMovimiento> preMovimientos;

    /**
     * Movimientos que usan esta operación
     */
    @OneToMany(mappedBy = "operacion", fetch = FetchType.LAZY)
    private List<PfinMovimiento> movimientos;

    // Métodos de conveniencia

    public boolean esIngreso() {
        return "I".equals(cveTipOperacion);
    }

    public boolean esDebito() {
        return "D".equals(cveTipOperacion);
    }

    public boolean noAfectaSaldo() {
        return "N".equals(cveTipOperacion);
    }

    public boolean isActivo() {
        return "S".equals(bActivo);
    }
}