Notas Core Financiero

  📊 Estructura de Datos de Conceptos en el Backend

  1. 📝 PFIN_CAT_CONCEPTO - Catálogo de Conceptos

  Define los tipos de conceptos financieros disponibles:

  | Campo         | Tipo         | Descripción                    |
  |---------------|--------------|--------------------------------|
  | CVE_CONCEPTO  | VARCHAR(20)  | Código único del concepto      |
  | DESC_CONCEPTO | VARCHAR(255) | Descripción del concepto       |
  | TIPO_CONCEPTO | VARCHAR(20)  | PRINCIPAL, ACCESORIO, IMPUESTO |
  | B_ACTIVO      | VARCHAR(1)   | S/N - Estado activo/inactivo   |

  Conceptos predefinidos:
  - PRINCIPALES: CAPITAL, SUBTOTAL
  - ACCESORIOS: INTERES, MORA, COMISION, DESCUENTO, CARGO_ADICIONAL
  - IMPUESTOS: IVA, IVA_INTERES

  2. ⚙️ PFIN_CAT_OPERACION_CONCEPTO - Configuración Automática

  Define cómo se calculan los conceptos para cada operación:

  | Campo           | Tipo          | Descripción               | Valores                            |
  |-----------------|---------------|---------------------------|------------------------------------|
  | CVE_OPERACION   | VARCHAR(20)   | Código de operación       | FACTURA_VENTA, PAGO_PRESTAMO, etc. |
  | CVE_CONCEPTO    | VARCHAR(20)   | Código del concepto       | SUBTOTAL, IVA, CAPITAL, etc.       |
  | B_OBLIGATORIO   | VARCHAR(1)    | Si es obligatorio         | S/N                                |
  | PORCENTAJE      | DECIMAL(5,2)  | % del total               | 0.00 - 100.00                      |
  | MONTO_FIJO      | DECIMAL(15,4) | Monto fijo alternativo    | NULL o valor fijo                  |
  | ORDEN           | INTEGER       | Orden de aplicación       | 1, 2, 3...                         |
  | FORMULA_CALCULO | VARCHAR(200)  | Fórmula de cálculo        | "SUBTOTAL * 0.16"                  |
  | B_AUTOMATICO    | VARCHAR(1)    | Se aplica automáticamente | S/N                                |

  Constraint importante: Solo puede tener PORCENTAJE O MONTO_FIJO, no ambos.

  3. 💰 Configuraciones Actuales en el Sistema

  FACTURA_VENTA:

  SUBTOTAL: 86.21%, Orden 1, Obligatorio, Automático
  IVA: 13.79%, Orden 2, Obligatorio, Automático, Fórmula: "SUBTOTAL * 0.16"

  PAGO_PRESTAMO:

  CAPITAL: 70.00%, Orden 1, Obligatorio, Automático
  INTERES: 25.86%, Orden 2, Obligatorio, Automático
  IVA_INTERES: 4.14%, Orden 3, Obligatorio, Automático, Fórmula: "INTERES * 0.16"

  INTERES_MORA:

  MORA: 86.21%, Orden 1, Obligatorio, Automático
  IVA_INTERES: 13.79%, Orden 2, Obligatorio, Automático, Fórmula: "MORA * 0.16"

  4. 🎯 Tipos de Cálculo Soportados

  1. PORCENTAJE: Se calcula como % del monto total
  2. MONTO_FIJO: Valor fijo independiente del total
  3. FÓRMULA: Cálculo basado en otros conceptos
  4. MANUAL: Sin cálculo automático (se requiere captura manual)

  5. 🔄 Flujo de Procesamiento Automático

  1. Usuario crea operación con monto total
  2. Sistema busca configuración en PFIN_CAT_OPERACION_CONCEPTO
  3. Aplica conceptos en orden (ORDEN ASC)
  4. Calcula montos según tipo:
    - Porcentaje: monto_total * porcentaje / 100
    - Fórmula: Evalúa expresión contra contexto
    - Monto fijo: Usa valor directo
  5. Genera PFIN_PRE_MOVIMIENTO_DET automáticamente

  6. 📋 Ejemplos de Uso Real

  Para $11,600 de FACTURA_VENTA:
  - SUBTOTAL: $11,600 × 86.21% = $10,000
  - IVA: $10,000 × 0.16 = $1,600
  - Total: $11,600 ✅

  Para $5,800 de PAGO_PRESTAMO:
  - CAPITAL: $5,800 × 70% = $4,060
  - INTERES: $5,800 × 25.86% = $1,500
  - IVA_INTERES: $1,500 × 0.16 = $240
  - Total: $5,800 ✅

  El sistema está diseñado para automatización completa con validaciones matemáticas que garantizan que la
  suma de conceptos siempre cuadre con el total de la operación.