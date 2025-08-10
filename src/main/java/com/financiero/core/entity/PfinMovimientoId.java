package com.financiero.core.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * Clase que representa la clave compuesta para PfinMovimiento.
 */
@Data
@EqualsAndHashCode
public class PfinMovimientoId implements Serializable {
    private String cveGpoEmpresa;
    private String cveEmpresa;
    private Long idMovimiento;
}