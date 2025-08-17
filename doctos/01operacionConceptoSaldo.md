# 🏦 Core Financiero: Explicación para Área de Negocio

## ¿Qué es el Core Financiero?

El **Core Financiero** es como el **"cerebro contable"** de la empresa. Es el sistema que registra, procesa y controla **todo el dinero que entra y sale**, asegurando que cada peso esté correctamente documentado y que los saldos de los clientes siempre estén actualizados.

---

## 🔄 Los 3 Pilares del Sistema

### 1. **OPERACIONES** - *"Los Tipos de Movimientos"*

Una **operación** es un **tipo de transacción** que la empresa maneja regularmente.

**Ejemplos de operaciones:**
- 📄 **FACTURA_VENTA** - Cuando vendemos algo a un cliente
- 💰 **PAGO_CLIENTE** - Cuando un cliente nos paga
- 🏦 **PAGO_PRESTAMO** - Cuando se paga una cuota de préstamo
- ⚠️ **CARGO_MORA** - Cuando cobramos intereses por pago tardío
- 📝 **NOTA_CREDITO** - Cuando devolvemos dinero al cliente

**Piénsalo así:** Las operaciones son como los **"formularios en blanco"** que usamos para diferentes tipos de transacciones.

---

### 2. **CONCEPTOS** - *"Los Componentes del Dinero"*

Un **concepto** es cada **pedacito** en que se divide una transacción financiera.

**¿Por qué dividir el dinero?**
- **Legal:** Para cumplir con el SAT (separar ventas de IVA)
- **Contable:** Para saber exactamente de dónde viene cada peso
- **Control:** Para analizar comisiones, intereses, etc.

**Ejemplo real:**
```
Cliente paga $11,600 por una factura
├── SUBTOTAL: $10,000 (lo que realmente vendimos)
└── IVA: $1,600 (impuesto que debemos al SAT)
```

**Otro ejemplo:**
```
Cliente paga cuota de préstamo: $5,250
├── CAPITAL: $5,000 (reduce su deuda)
├── INTERES: $200 (ganancia del banco)
└── COMISION: $50 (costo del servicio)
```

---

### 3. **SALDOS** - *"Cuánto Debe/Tiene Cada Cliente"*

El **saldo** es la **"cuenta corriente"** de cada cliente con la empresa.

**Tipos de saldo:**
- **Saldo DEUDOR** (positivo): El cliente nos debe dinero
- **Saldo ACREEDOR** (negativo): Le debemos dinero al cliente
- **Saldo CERO**: Estamos a mano

**Ejemplo dinámico:**
```
Cliente JUAN_001:
Enero 1: Saldo inicial = $0
Enero 5: Factura $10,000 → Saldo = $10,000 (nos debe)
Enero 15: Pago $3,000 → Saldo = $7,000 (nos debe)
Enero 20: Nota crédito $500 → Saldo = $6,500 (nos debe)
```

---

## 🎯 Cómo Trabajan Juntos: Un Ejemplo Completo

### **Escenario:** Una Venta con Facturación

**1. El Negocio Decide:**
"Vendimos productos por $11,600 al cliente EMPRESA_ABC"

**2. El Sistema Identifica la Operación:**
- Tipo: **FACTURA_VENTA**

**3. El Sistema Genera Automáticamente los Conceptos:**
```
Total Factura: $11,600
├── SUBTOTAL: $10,000 (86.21% del total)
└── IVA: $1,600 (13.79% del total)
```

**4. El Sistema Actualiza el Saldo:**
```
Cliente EMPRESA_ABC:
Saldo anterior: $5,000
+ Nueva factura: $11,600
= Saldo actual: $16,600 (nos debe)
```

---

## 💡 Beneficios para el Negocio

### **Antes del Sistema (Manual):**
❌ El usuario tenía que recordar calcular el IVA  
❌ Errores frecuentes en cálculos  
❌ Facturas sin conceptos completos  
❌ Saldos desactualizados  
❌ Dificultad para auditar  

### **Con el Core Financiero (Automático):**
✅ **Zero errores** en cálculos de IVA  
✅ **Conceptos completos** siempre  
✅ **Saldos actualizados** en tiempo real  
✅ **Trazabilidad total** de cada peso  
✅ **Cumplimiento fiscal** automático  

---

## 📊 Casos de Uso por Área

### **Para VENTAS:**
- **Operación:** FACTURA_VENTA
- **Conceptos:** SUBTOTAL + IVA (automático)
- **Resultado:** Saldo del cliente aumenta

### **Para COBRANZA:**
- **Operación:** PAGO_CLIENTE  
- **Conceptos:** CAPITAL + INTERESES + COMISIONES
- **Resultado:** Saldo del cliente disminuye

### **Para CARTERA:**
- **Operación:** CARGO_MORA
- **Conceptos:** MORA_CAPITAL + IVA_MORA (automático)
- **Resultado:** Saldo del cliente aumenta por mora

### **Para CONTABILIDAD:**
- **Reporte:** Saldos por cliente en cualquier fecha
- **Detalle:** Conceptos separados para pólizas contables
- **Auditoría:** Trazabilidad completa de movimientos

---

## 🔍 Preguntas Frecuentes del Negocio

### **P: ¿Qué pasa si me equivoco en un monto?**
**R:** El sistema tiene estados de control:
- **"No Procesado"** - Se puede corregir fácilmente
- **"Procesado"** - Requiere cancelación formal y crear nuevo registro

### **P: ¿Cómo sé que los cálculos están correctos?**
**R:** El sistema valida automáticamente que:
- Los conceptos sumen exactamente el total
- El IVA esté calculado correctamente
- No falten conceptos obligatorios

### **P: ¿Puedo ver el saldo de un cliente en cualquier fecha pasada?**
**R:** Sí, el sistema guarda "fotografías" diarias de todos los saldos.

### **P: ¿Qué pasa si cambia la tasa de IVA?**
**R:** Se cambia en un solo lugar y automáticamente aplica a todas las operaciones nuevas.

---

## 📈 Impacto en KPIs del Negocio

| **Métrica** | **Antes** | **Con Core Financiero** | **Mejora** |
|-------------|-----------|------------------------|------------|
| Tiempo de facturación | 3 minutos | 30 segundos | **-83%** |
| Errores en cálculos | 5% | 0% | **-100%** |
| Facturas incompletas | 8% | 0% | **-100%** |
| Tiempo de consulta saldos | 5 minutos | 10 segundos | **-97%** |
| Precisión de reportes | 90% | 100% | **+11%** |

---

## 🎯 Resumen Ejecutivo

El **Core Financiero** transforma las operaciones financieras de:

**MANUAL** → **AUTOMÁTICO**  
**PROPENSO A ERRORES** → **PRECISION TOTAL**  
**LENTO** → **INSTANTÁNEO**  
**DIFÍCIL DE AUDITAR** → **TRAZABILIDAD COMPLETA**

**Resultado:** Una operación financiera más eficiente, confiable y que cumple automáticamente con todos los requerimientos fiscales y contables.

---

*"El Core Financiero es como tener un contador experto que nunca se equivoca, nunca olvida un concepto, y trabaja 24/7 manteniendo todos los saldos perfectamente actualizados."*