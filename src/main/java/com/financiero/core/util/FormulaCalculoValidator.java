package com.financiero.core.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validador y evaluador seguro de fórmulas de cálculo para conceptos automáticos.
 * 
 * Permite evaluar fórmulas simples como:
 * - "SUBTOTAL * 0.16" (para cálculo de IVA)
 * - "INTERES * 0.16" (para IVA sobre intereses)
 * - "CAPITAL + INTERES" (suma de conceptos)
 * - "1000.50" (valor fijo)
 * 
 * IMPORTANTE: Solo permite operaciones aritméticas básicas y referencias a conceptos
 * para garantizar seguridad.
 */
@Component
@Slf4j
public class FormulaCalculoValidator {

    // Patrones para validar fórmulas seguras
    private static final Pattern PATRON_CONCEPTO = Pattern.compile("[A-Z_][A-Z0-9_]*");
    private static final Pattern PATRON_NUMERO = Pattern.compile("\\d+(\\.\\d+)?");
    private static final Pattern PATRON_OPERADOR = Pattern.compile("[+\\-*/()]");
    private static final Pattern PATRON_FORMULA_COMPLETA = Pattern.compile("^[A-Z_0-9+\\-*/.()\\s]+$");
    
    // Operadores permitidos
    private static final String OPERADORES_PERMITIDOS = "+-*/()";
    
    /**
     * Valida que una fórmula sea sintácticamente correcta y segura
     * @param formula la fórmula a validar
     * @return true si la fórmula es válida
     */
    public boolean validarSintaxisFormula(String formula) {
        if (formula == null || formula.trim().isEmpty()) {
            return false;
        }
        
        String formulaLimpia = formula.trim().toUpperCase();
        
        try {
            // 1. Validar que solo contenga caracteres permitidos
            if (!PATRON_FORMULA_COMPLETA.matcher(formulaLimpia).matches()) {
                log.warn("Fórmula contiene caracteres no permitidos: {}", formula);
                return false;
            }
            
            // 2. Validar balance de paréntesis
            if (!validarBalanceParentesis(formulaLimpia)) {
                log.warn("Fórmula con paréntesis desbalanceados: {}", formula);
                return false;
            }
            
            // 3. Validar que no tenga palabras reservadas peligrosas
            if (contienePalabrasPeligrosas(formulaLimpia)) {
                log.warn("Fórmula contiene palabras peligrosas: {}", formula);
                return false;
            }
            
            // 4. Intentar parsear la fórmula con valores dummy
            Map<String, BigDecimal> contextoDummy = crearContextoDummy(formulaLimpia);
            evaluarFormula(formula, contextoDummy);
            
            log.debug("Fórmula válida: {}", formula);
            return true;
            
        } catch (Exception e) {
            log.warn("Error validando fórmula '{}': {}", formula, e.getMessage());
            return false;
        }
    }
    
    /**
     * Evalúa una fórmula con el contexto de valores proporcionado
     * @param formula la fórmula a evaluar
     * @param contexto mapa con valores de conceptos
     * @return el resultado de la evaluación
     */
    public BigDecimal evaluarFormula(String formula, Map<String, BigDecimal> contexto) {
        if (formula == null || formula.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        if (contexto == null) {
            contexto = new HashMap<>();
        }
        
        try {
            String formulaLimpia = formula.trim().toUpperCase();
            
            // Validar antes de evaluar
            if (!validarSintaxisFormula(formula)) {
                throw new IllegalArgumentException("Fórmula inválida: " + formula);
            }
            
            // Reemplazar referencias a conceptos con sus valores
            String formulaConValores = reemplazarConceptosConValores(formulaLimpia, contexto);
            
            // Evaluar la expresión matemática resultante
            BigDecimal resultado = evaluarExpresionMatematica(formulaConValores);
            
            log.debug("Fórmula '{}' evaluada como: {}", formula, resultado);
            return resultado;
            
        } catch (Exception e) {
            log.error("Error evaluando fórmula '{}': {}", formula, e.getMessage());
            throw new RuntimeException("Error en evaluación de fórmula: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extrae los nombres de conceptos referenciados en una fórmula
     * @param formula la fórmula a analizar
     * @return conjunto de nombres de conceptos encontrados
     */
    public java.util.Set<String> extraerConceptosReferenciados(String formula) {
        java.util.Set<String> conceptos = new java.util.HashSet<>();
        
        if (formula == null || formula.trim().isEmpty()) {
            return conceptos;
        }
        
        Matcher matcher = PATRON_CONCEPTO.matcher(formula.toUpperCase());
        while (matcher.find()) {
            String concepto = matcher.group();
            // Solo agregar si no es un número
            if (!PATRON_NUMERO.matcher(concepto).matches()) {
                conceptos.add(concepto);
            }
        }
        
        return conceptos;
    }
    
    // ============ MÉTODOS PRIVADOS ============
    
    private boolean validarBalanceParentesis(String formula) {
        int contador = 0;
        for (char c : formula.toCharArray()) {
            if (c == '(') contador++;
            if (c == ')') contador--;
            if (contador < 0) return false;
        }
        return contador == 0;
    }
    
    private boolean contienePalabrasPeligrosas(String formula) {
        String[] palabrasPeligrosas = {
            "SELECT", "INSERT", "UPDATE", "DELETE", "DROP", "CREATE", "ALTER",
            "EXEC", "EXECUTE", "SCRIPT", "EVAL", "FUNCTION", "PROCEDURE",
            "SYSTEM", "RUNTIME", "CLASS", "IMPORT", "PACKAGE"
        };
        
        String formulaUpper = formula.toUpperCase();
        for (String palabra : palabrasPeligrosas) {
            if (formulaUpper.contains(palabra)) {
                return true;
            }
        }
        return false;
    }
    
    private Map<String, BigDecimal> crearContextoDummy(String formula) {
        Map<String, BigDecimal> contextoDummy = new HashMap<>();
        java.util.Set<String> conceptos = extraerConceptosReferenciados(formula);
        
        // Asignar valores dummy para validación
        for (String concepto : conceptos) {
            contextoDummy.put(concepto, new BigDecimal("100.00"));
        }
        
        return contextoDummy;
    }
    
    private String reemplazarConceptosConValores(String formula, Map<String, BigDecimal> contexto) {
        String resultado = formula;
        
        // Reemplazar cada concepto por su valor
        for (Map.Entry<String, BigDecimal> entry : contexto.entrySet()) {
            String concepto = entry.getKey().toUpperCase();
            BigDecimal valor = entry.getValue() != null ? entry.getValue() : BigDecimal.ZERO;
            
            // Reemplazar todas las ocurrencias del concepto
            resultado = resultado.replaceAll("\\b" + concepto + "\\b", valor.toString());
        }
        
        return resultado;
    }
    
    /**
     * Evaluador básico de expresiones matemáticas
     * Implementa el algoritmo Shunting Yard para evaluación segura
     */
    private BigDecimal evaluarExpresionMatematica(String expresion) {
        // Eliminar espacios
        expresion = expresion.replaceAll("\\s+", "");
        
        try {
            // Para simplicidad, usar evaluador básico recursivo
            return evaluarExpresionBasica(expresion);
        } catch (Exception e) {
            throw new RuntimeException("Error evaluando expresión matemática: " + expresion, e);
        }
    }
    
    /**
     * Evaluador recursivo básico para expresiones simples
     * Maneja precedencia de operadores: *, / antes que +, -
     */
    private BigDecimal evaluarExpresionBasica(String expresion) {
        // Manejar paréntesis primero
        while (expresion.contains("(")) {
            int inicio = expresion.lastIndexOf('(');
            int fin = expresion.indexOf(')', inicio);
            if (fin == -1) {
                throw new IllegalArgumentException("Paréntesis desbalanceados");
            }
            
            String subexpresion = expresion.substring(inicio + 1, fin);
            BigDecimal resultado = evaluarExpresionBasica(subexpresion);
            expresion = expresion.substring(0, inicio) + resultado.toString() + expresion.substring(fin + 1);
        }
        
        // Evaluar multiplicación y división primero
        expresion = evaluarOperadores(expresion, "*/");
        
        // Luego suma y resta
        expresion = evaluarOperadores(expresion, "+-");
        
        // Resultado final debe ser un número
        try {
            return new BigDecimal(expresion);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Resultado de expresión no es un número válido: " + expresion);
        }
    }
    
    private String evaluarOperadores(String expresion, String operadores) {
        for (char op : operadores.toCharArray()) {
            while (expresion.contains(String.valueOf(op))) {
                int pos = encontrarOperador(expresion, op);
                if (pos == -1) break;
                
                // Encontrar operandos izquierdo y derecho
                String izquierdo = extraerOperandoIzquierdo(expresion, pos);
                String derecho = extraerOperandoDerecho(expresion, pos);
                
                BigDecimal valorIzq = new BigDecimal(izquierdo);
                BigDecimal valorDer = new BigDecimal(derecho);
                BigDecimal resultado;
                
                switch (op) {
                    case '+':
                        resultado = valorIzq.add(valorDer);
                        break;
                    case '-':
                        resultado = valorIzq.subtract(valorDer);
                        break;
                    case '*':
                        resultado = valorIzq.multiply(valorDer);
                        break;
                    case '/':
                        if (valorDer.compareTo(BigDecimal.ZERO) == 0) {
                            throw new ArithmeticException("División por cero");
                        }
                        resultado = valorIzq.divide(valorDer, 4, RoundingMode.HALF_UP);
                        break;
                    default:
                        throw new IllegalArgumentException("Operador no soportado: " + op);
                }
                
                // Reemplazar la subexpresión con el resultado
                int inicioSubexpr = pos - izquierdo.length();
                int finSubexpr = pos + 1 + derecho.length();
                expresion = expresion.substring(0, inicioSubexpr) + resultado.toString() + expresion.substring(finSubexpr);
            }
        }
        return expresion;
    }
    
    private int encontrarOperador(String expresion, char operador) {
        // Buscar el operador que no esté al principio (para manejar números negativos)
        for (int i = 1; i < expresion.length(); i++) {
            if (expresion.charAt(i) == operador) {
                return i;
            }
        }
        return -1;
    }
    
    private String extraerOperandoIzquierdo(String expresion, int posOperador) {
        int inicio = posOperador - 1;
        while (inicio >= 0 && (Character.isDigit(expresion.charAt(inicio)) || expresion.charAt(inicio) == '.')) {
            inicio--;
        }
        return expresion.substring(inicio + 1, posOperador);
    }
    
    private String extraerOperandoDerecho(String expresion, int posOperador) {
        int fin = posOperador + 1;
        while (fin < expresion.length() && (Character.isDigit(expresion.charAt(fin)) || expresion.charAt(fin) == '.')) {
            fin++;
        }
        return expresion.substring(posOperador + 1, fin);
    }
}