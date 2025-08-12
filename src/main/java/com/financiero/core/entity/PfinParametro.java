package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad para parámetros operativos del sistema financiero.
 * Almacena configuraciones clave como la fecha operativa del sistema (CVE_MEDIO = 'SYSTEM')
 */
@Entity
@Table(name = "PFIN_PARAMETRO")
@IdClass(PfinParametroId.class)
@Data
@EqualsAndHashCode(callSuper = false)
public class PfinParametro {

    @Id
    @Column(name = "CVE_GPO_EMPRESA", length = 3, nullable = false)
    private String cveGpoEmpresa;

    @Id
    @Column(name = "CVE_EMPRESA", length = 3, nullable = false)
    private String cveEmpresa;

    @Id
    @Column(name = "CVE_MEDIO", length = 10, nullable = false)
    private String cveMedio;

    /**
     * Valor de fecha del parámetro - usado para CVE_MEDIO = 'SYSTEM'
     */
    @Column(name = "F_MEDIO")
    private LocalDate fMedio;

    /**
     * Valor de texto del parámetro
     */
    @Column(name = "TX_MEDIO", length = 255)
    private String txMedio;

    /**
     * Valor numérico del parámetro
     */
    @Column(name = "NUM_MEDIO", precision = 15, scale = 2)
    private BigDecimal numMedio;

    /**
     * Estado del parámetro: 'S' = Activo, 'N' = Inactivo
     */
    @Column(name = "B_ACTIVO", length = 1, nullable = false)
    private String bActivo = "S";

    @Column(name = "F_CREACION")
    private LocalDate fCreacion = LocalDate.now();

    @Column(name = "F_ACTUALIZACION")
    private LocalDateTime fActualizacion = LocalDateTime.now();

    @Column(name = "CVE_USUARIO_ACTUALIZACION", length = 20)
    private String cveUsuarioActualizacion;

    // Métodos de conveniencia

    /**
     * Verifica si el parámetro está activo
     */
    public boolean isActivo() {
        return "S".equals(bActivo);
    }

    /**
     * Marca el parámetro como actualizado
     */
    public void marcarActualizacion(String usuario) {
        this.fActualizacion = LocalDateTime.now();
        this.cveUsuarioActualizacion = usuario;
    }

    /**
     * Verifica si este parámetro es la fecha del sistema
     */
    public boolean esFechaSistema() {
        return "SYSTEM".equals(cveMedio);
    }

    /**
     * Obtiene el valor como fecha (para parámetros de tipo fecha)
     */
    public LocalDate getValorFecha() {
        return fMedio;
    }

    /**
     * Obtiene el valor como texto
     */
    public String getValorTexto() {
        return txMedio;
    }

    /**
     * Obtiene el valor como número
     */
    public BigDecimal getValorNumerico() {
        return numMedio;
    }

    /**
     * Establece valor de fecha y marca como actualizado
     */
    public void setValorFecha(LocalDate fecha, String usuario) {
        this.fMedio = fecha;
        marcarActualizacion(usuario);
    }

    /**
     * Establece valor de texto y marca como actualizado
     */
    public void setValorTexto(String texto, String usuario) {
        this.txMedio = texto;
        marcarActualizacion(usuario);
    }

    /**
     * Establece valor numérico y marca como actualizado
     */
    public void setValorNumerico(BigDecimal numero, String usuario) {
        this.numMedio = numero;
        marcarActualizacion(usuario);
    }
}