package com.financiero.core.exception;

/**
 * Excepción base del sistema Core Financiero
 * 
 * Todas las excepciones de negocio del sistema deben heredar de esta clase
 * para mantener consistencia en el manejo de errores.
 */
public class CoreFinancieroException extends RuntimeException {
    
    private final String codigoError;
    
    public CoreFinancieroException(String mensaje) {
        super(mensaje);
        this.codigoError = "CORE_ERROR";
    }
    
    public CoreFinancieroException(String codigoError, String mensaje) {
        super(mensaje);
        this.codigoError = codigoError;
    }
    
    public CoreFinancieroException(String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoError = "CORE_ERROR";
    }
    
    public CoreFinancieroException(String codigoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoError = codigoError;
    }
    
    public String getCodigoError() {
        return codigoError;
    }
}