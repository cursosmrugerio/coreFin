package com.financiero.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad de configuración del sistema que almacena parámetros operativos.
 * Permite personalizar comportamientos del Core Financiero por empresa.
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
    @Column(name = "CVE_PARAMETRO", length = 50, nullable = false)
    private String cveParametro;

    /**
     * Nombre descriptivo del parámetro
     */
    @Column(name = "NOMBRE", length = 100, nullable = false)
    private String nombre;

    /**
     * Descripción detallada del parámetro
     */
    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    /**
     * Tipo de dato: 'S' = String, 'N' = Numeric, 'D' = Date, 'B' = Boolean
     */
    @Column(name = "TIPO_DATO", length = 1, nullable = false)
    private String tipoDato = "S";

    /**
     * Valor como texto (usado para todos los tipos)
     */
    @Column(name = "VALOR_TEXTO", length = 200)
    private String valorTexto;

    /**
     * Valor numérico (para parámetros numéricos)
     */
    @Column(name = "VALOR_NUMERICO", precision = 15, scale = 4)
    private BigDecimal valorNumerico;

    /**
     * Valor de fecha (para parámetros de fecha)
     */
    @Column(name = "VALOR_FECHA")
    private LocalDate valorFecha;

    /**
     * Valor booleano (para parámetros de tipo flag)
     */
    @Column(name = "VALOR_BOOLEAN")
    private Boolean valorBoolean;

    /**
     * Valor por defecto del parámetro
     */
    @Column(name = "VALOR_DEFECTO", length = 200)
    private String valorDefecto;

    /**
     * Valores permitidos separados por comas (para validación)
     */
    @Column(name = "VALORES_PERMITIDOS", length = 1000)
    private String valoresPermitidos;

    /**
     * Valor mínimo permitido (para parámetros numéricos)
     */
    @Column(name = "VALOR_MINIMO", precision = 15, scale = 4)
    private BigDecimal valorMinimo;

    /**
     * Valor máximo permitido (para parámetros numéricos)
     */
    @Column(name = "VALOR_MAXIMO", precision = 15, scale = 4)
    private BigDecimal valorMaximo;

    /**
     * Categoría o grupo del parámetro
     */
    @Column(name = "CATEGORIA", length = 50)
    private String categoria;

    /**
     * Nivel de acceso requerido: 'S' = Sistema, 'A' = Admin, 'U' = Usuario
     */
    @Column(name = "NIVEL_ACCESO", length = 1, nullable = false)
    private String nivelAcceso = "A";

    /**
     * Indica si puede ser modificado en tiempo de ejecución
     */
    @Column(name = "MODIFICABLE_RUNTIME", nullable = false)
    private Boolean modificableRuntime = true;

    /**
     * Indica si requiere reinicio del sistema al cambiar
     */
    @Column(name = "REQUIERE_REINICIO", nullable = false)
    private Boolean requiereReinicio = false;

    /**
     * Indica si está activo
     */
    @Column(name = "ACTIVO", nullable = false)
    private Boolean activo = true;

    /**
     * Orden de visualización
     */
    @Column(name = "ORDEN", nullable = false)
    private Integer orden = 0;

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

    // Métodos de conveniencia para tipos de datos

    /**
     * Verifica si es un parámetro de texto
     */
    public boolean esTexto() {
        return "S".equals(tipoDato);
    }

    /**
     * Verifica si es un parámetro numérico
     */
    public boolean esNumerico() {
        return "N".equals(tipoDato);
    }

    /**
     * Verifica si es un parámetro de fecha
     */
    public boolean esFecha() {
        return "D".equals(tipoDato);
    }

    /**
     * Verifica si es un parámetro booleano
     */
    public boolean esBooleano() {
        return "B".equals(tipoDato);
    }

    // Métodos de obtención de valores tipificados

    /**
     * Obtiene el valor como texto
     */
    public String getValorComoTexto() {
        switch (tipoDato) {
            case "S":
                return valorTexto;
            case "N":
                return valorNumerico != null ? valorNumerico.toString() : null;
            case "D":
                return valorFecha != null ? valorFecha.toString() : null;
            case "B":
                return valorBoolean != null ? valorBoolean.toString() : null;
            default:
                return valorTexto;
        }
    }

    /**
     * Obtiene el valor como número
     */
    public BigDecimal getValorComoNumero() {
        if ("N".equals(tipoDato)) {
            return valorNumerico;
        } else if (valorTexto != null) {
            try {
                return new BigDecimal(valorTexto);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Obtiene el valor como fecha
     */
    public LocalDate getValorComoFecha() {
        if ("D".equals(tipoDato)) {
            return valorFecha;
        } else if (valorTexto != null) {
            try {
                return LocalDate.parse(valorTexto);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Obtiene el valor como booleano
     */
    public Boolean getValorComoBooleano() {
        if ("B".equals(tipoDato)) {
            return valorBoolean;
        } else if (valorTexto != null) {
            return "true".equalsIgnoreCase(valorTexto) || 
                   "1".equals(valorTexto) || 
                   "S".equalsIgnoreCase(valorTexto) ||
                   "Y".equalsIgnoreCase(valorTexto);
        }
        return false;
    }

    // Métodos de asignación de valores

    /**
     * Establece el valor desde un texto
     */
    public void setValorDesdeTexto(String valor) {
        valorTexto = valor;
        
        switch (tipoDato) {
            case "N":
                try {
                    valorNumerico = valor != null ? new BigDecimal(valor) : null;
                } catch (NumberFormatException e) {
                    valorNumerico = null;
                }
                break;
            case "D":
                try {
                    valorFecha = valor != null ? LocalDate.parse(valor) : null;
                } catch (Exception e) {
                    valorFecha = null;
                }
                break;
            case "B":
                valorBoolean = valor != null && 
                              ("true".equalsIgnoreCase(valor) || 
                               "1".equals(valor) || 
                               "S".equalsIgnoreCase(valor) ||
                               "Y".equalsIgnoreCase(valor));
                break;
        }
    }

    /**
     * Valida si el valor está dentro de los rangos permitidos
     */
    public boolean esValorValido(String valor) {
        if (valor == null) {
            return true; // Null es válido si no es requerido
        }

        // Validar valores permitidos
        if (valoresPermitidos != null && !valoresPermitidos.isEmpty()) {
            String[] permitidos = valoresPermitidos.split(",");
            boolean encontrado = false;
            for (String permitido : permitidos) {
                if (permitido.trim().equals(valor.trim())) {
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) {
                return false;
            }
        }

        // Validar rangos numéricos
        if ("N".equals(tipoDato)) {
            try {
                BigDecimal numValor = new BigDecimal(valor);
                if (valorMinimo != null && numValor.compareTo(valorMinimo) < 0) {
                    return false;
                }
                if (valorMaximo != null && numValor.compareTo(valorMaximo) > 0) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return true;
    }

    /**
     * Verifica si el parámetro necesita nivel de sistema
     */
    public boolean requiereNivelSistema() {
        return "S".equals(nivelAcceso);
    }

    /**
     * Verifica si el parámetro necesita nivel de administrador
     */
    public boolean requiereNivelAdmin() {
        return "A".equals(nivelAcceso) || requiereNivelSistema();
    }

    /**
     * Obtiene descripción completa del parámetro
     */
    public String getDescripcionCompleta() {
        StringBuilder desc = new StringBuilder();
        
        desc.append(nombre).append(" (").append(cveParametro).append(")");
        
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            desc.append(": ").append(descripcion);
        }
        
        desc.append(" - Valor: ").append(getValorComoTexto());
        
        if (!activo) {
            desc.append(" [INACTIVO]");
        }
        
        if (requiereReinicio) {
            desc.append(" [REQUIERE REINICIO]");
        }
        
        return desc.toString();
    }

    /**
     * Restablece el valor al default
     */
    public void restablecerDefault() {
        if (valorDefecto != null) {
            setValorDesdeTexto(valorDefecto);
        }
    }

    /**
     * Actualiza información de modificación
     */
    public void marcarModificacion(String usuario) {
        cveUsuarioModif = usuario;
        fhModificacion = LocalDateTime.now();
    }

    /**
     * Obtiene el tipo de dato en texto legible
     */
    public String getTipoDatoDescripcion() {
        switch (tipoDato) {
            case "S": return "Texto";
            case "N": return "Numérico";
            case "D": return "Fecha";
            case "B": return "Booleano";
            default: return "Desconocido";
        }
    }
}