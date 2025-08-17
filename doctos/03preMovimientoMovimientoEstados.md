# 🏦 Core Financiero: Pre-movimientos, Movimientos, Fechas y Estados para Área de Negocio

## ¿Qué Veremos en este Documento?

Este documento explica **el ciclo de vida completo** de una transacción financiera en el Core Financiero: desde que es una **"idea"** (pre-movimiento) hasta que se convierte en **"realidad"** (movimiento), pasando por todos los controles de **fechas** y **estados** que garantizan la seguridad y trazabilidad del sistema.

---

## 🎯 PARTE 1: PRE-MOVIMIENTOS - "Las Intenciones"

### ¿Qué es un Pre-movimiento?

Un **Pre-movimiento** es como un **"formulario en borrador"** de una transacción financiera. Es la **intención** de hacer algo (facturar, cobrar, prestar) pero que **aún no ha sucedido realmente**.

**Piénsalo así:** Es como cuando dices "voy a cobrarle $10,000 al cliente EMPRESA_ABC por esa factura" - ya lo decidiste, pero aún no lo has hecho oficial.

### Estructura del Pre-movimiento: Maestro + Detalles

#### **PRE-MOVIMIENTO MAESTRO (El Encabezado)**
```
🧾 PRE-MOVIMIENTO #12345
├── Cliente: EMPRESA_ABC
├── Tipo: FACTURA_VENTA
├── Monto Total: $11,600
├── Estado: "NP" (No Procesado)
├── Fecha Operación: 15/enero/2025
├── Fecha Liquidación: 14/febrero/2025
└── Nota: "Venta de productos enero"
```

#### **PRE-MOVIMIENTO DETALLES (Los Componentes)**
```
📋 DETALLES DEL PRE-MOVIMIENTO #12345:
├── Detalle 1: SUBTOTAL = $10,000 (lo vendido)
├── Detalle 2: IVA = $1,600 (impuesto)
└── TOTAL: $11,600 ✓ (debe cuadrar siempre)
```

### ¿Por qué Separamos en Maestro y Detalles?

**MAESTRO** responde: **"¿QUÉ pasó y CUÁNDO?"**
- Quién es el cliente
- Qué tipo de operación es
- Cuál es el monto total
- En qué fechas sucede

**DETALLES** responden: **"¿CÓMO se compone el dinero?"**
- $10,000 son de venta real
- $1,600 son de IVA que debemos al SAT
- Cada peso está clasificado y justificado

### Ejemplos Prácticos de Pre-movimientos

#### **Ejemplo 1: Facturación**
```
📄 PRE-MOVIMIENTO: FACTURA_VENTA
├── Cliente: CONSTRUCTORA_XYZ
├── Total: $23,200
├── Estado: NP (borrador)
└── Detalles:
    ├── SUBTOTAL: $20,000 (material vendido)
    └── IVA: $3,200 (16% de impuesto)
```

#### **Ejemplo 2: Pago de Préstamo**
```
💰 PRE-MOVIMIENTO: PAGO_PRESTAMO
├── Cliente: JUAN_PEREZ
├── Total: $8,500
├── Estado: NP (borrador)
└── Detalles:
    ├── CAPITAL: $7,000 (reduce su deuda)
    ├── INTERES: $1,200 (ganancia del banco)
    ├── COMISION: $200 (costo servicio)
    └── IVA_INTERES: $100 (impuesto sobre interés)
```

#### **Ejemplo 3: Cargo por Mora**
```
⚠️ PRE-MOVIMIENTO: CARGO_MORA
├── Cliente: EMPRESA_MOROSA
├── Total: $1,160
├── Estado: NP (borrador)
└── Detalles:
    ├── MORA_CAPITAL: $1,000 (penalización)
    └── IVA_MORA: $160 (impuesto sobre mora)
```

---

## 🎯 PARTE 2: MOVIMIENTOS - "Las Realidades"

### ¿Qué es un Movimiento?

Un **Movimiento** es el **resultado final** de procesar un pre-movimiento. Es cuando la **"intención"** se convierte en **"realidad"** y **SÍ afecta los saldos** de los clientes.

**Piénsalo así:** Si el pre-movimiento era "voy a cobrar", el movimiento es "YA COBRÉ y aquí está registrado oficialmente".

### Del Pre-movimiento al Movimiento: La Transformación

#### **ANTES (Pre-movimiento):**
```
🧾 PRE-MOVIMIENTO #12345 (BORRADOR)
├── Estado: "NP" (No Procesado)
├── Saldo Cliente: SIN CAMBIOS
└── Efecto: "Intención registrada"
```

#### **DESPUÉS (Movimiento):**
```
✅ MOVIMIENTO #67890 (OFICIAL)
├── Estado: "PR" (Procesado Real)
├── Saldo Cliente: +$11,600 (YA AUMENTÓ)
├── Referencia: Pre-movimiento #12345
└── Efecto: "Transacción real y definitiva"
```

### Estructura del Movimiento: Copia Exacta + Nuevos Datos

#### **MOVIMIENTO MAESTRO**
```
✅ MOVIMIENTO #67890
├── Cliente: EMPRESA_ABC (heredado)
├── Tipo: FACTURA_VENTA (heredado)
├── Monto Total: $11,600 (heredado)
├── Estado: "PR" (Procesado Real) ⭐ NUEVO
├── Fecha Operación: 15/enero/2025 (heredado)
├── Fecha Liquidación: 14/febrero/2025 (heredado)
├── Timestamp Creación: 15/ene 10:35:42 (heredado)
├── Timestamp Procesamiento: 15/ene 14:23:15 ⭐ NUEVO
└── Referencia Pre-movimiento: #12345 ⭐ NUEVO
```

#### **MOVIMIENTO DETALLES**
```
📋 DETALLES DEL MOVIMIENTO #67890:
├── Detalle 1: SUBTOTAL = $10,000 (copiado exacto)
├── Detalle 2: IVA = $1,600 (copiado exacto)
└── TOTAL: $11,600 ✓ (idéntico al pre-movimiento)
```

### ¿Qué Cambia al Convertirse en Movimiento?

| **Aspecto** | **Pre-movimiento** | **Movimiento** |
|-------------|-------------------|----------------|
| **Saldos** | ❌ NO afecta | ✅ SÍ afecta |
| **Estado** | NP/PV (temporal) | PR/CA (definitivo) |
| **Modificación** | ✅ Se puede cambiar | ❌ Solo cancelar |
| **Trazabilidad** | Timestamp creación | + Timestamp procesamiento |
| **Permanencia** | Puede borrarse | Registro permanente |

---

## 📅 PARTE 3: MANEJO INTELIGENTE DE FECHAS

### Las Fechas en el Ciclo Pre-movimiento → Movimiento

El sistema maneja **4 tipos de fechas** que se conservan desde el pre-movimiento hasta el movimiento:

#### **1. FECHA DE OPERACIÓN** - *"¿Cuándo se registró?"*
```
Pre-movimiento: 15/enero/2025 (cuando se creó)
       ↓ (se copia igual)
Movimiento: 15/enero/2025 (mantiene el registro original)
```

#### **2. FECHA DE LIQUIDACIÓN** - *"¿Cuándo se mueve el dinero?"*
```
Pre-movimiento: 14/febrero/2025 (cuando debe cobrarse)
       ↓ (se copia igual)
Movimiento: 14/febrero/2025 (cuando realmente se cobrará)
```

#### **3. FECHA DE APLICACIÓN** - *"¿Para qué período contable?"*
```
Pre-movimiento: 31/enero/2025 (para cierre de enero)
       ↓ (se copia igual)
Movimiento: 31/enero/2025 (para el mismo período)
```

#### **4. TIMESTAMPS DE AUDITORÍA** - *"¿Cuándo exactamente pasó cada cosa?"*
```
Pre-movimiento: 
├── Creado: 15/ene/2025 10:35:42

Movimiento:
├── Creado: 15/ene/2025 10:35:42 (heredado)
└── Procesado: 15/ene/2025 14:23:15 (NUEVO)
```

### Casos de Uso de Fechas por Tipo de Negocio

#### **CASO 1: Venta Inmediata**
```
📄 Venta en efectivo:
F_OPERACION = 15/enero (hoy)
F_LIQUIDACION = 15/enero (hoy mismo)
F_APLICACION = 15/enero (mismo período)

Efecto: Cliente debe pagar HOY
```

#### **CASO 2: Venta a Crédito**
```
📄 Venta con términos de pago:
F_OPERACION = 15/enero (hoy)
F_LIQUIDACION = 14/febrero (30 días después)
F_APLICACION = 31/enero (para cierre mensual)

Efecto: Cliente debe pagar en febrero, pero cuenta para enero
```

#### **CASO 3: Ajuste Retroactivo**
```
📄 Factura olvidada de mes anterior:
F_OPERACION = 15/febrero (cuando la encontramos)
F_LIQUIDACION = 31/enero (cuando realmente vencía)
F_APLICACION = 31/enero (para el cierre de enero)

Efecto: Se registra hoy pero es para el mes pasado
```

### Validaciones Automáticas de Fechas

El sistema **SIEMPRE** valida que las fechas sean lógicas:

#### ✅ **FECHAS CORRECTAS:**
```
F_OPERACION ≤ F_LIQUIDACION ✓ (no puedes cobrar antes de vender)
F_LIQUIDACION = día hábil ✓ (no sábados/domingos/festivos)
F_OPERACION = fecha del sistema ✓ (solo puedes operar "hoy")
```

#### ❌ **FECHAS INCORRECTAS:**
```
F_LIQUIDACION < F_OPERACION ❌ (no puedes cobrar antes de vender)
F_LIQUIDACION = sábado ❌ (bancos cerrados)
F_OPERACION < fecha sistema ❌ (no puedes "retroceder el tiempo")
```

---

## 🎯 PARTE 4: ESTADOS DE LOS MOVIMIENTOS - "El Semáforo de Control"

### Los 4 Estados: De la Idea a la Realidad

El sistema controla el ciclo de vida usando **4 estados** que funcionan como un semáforo inteligente:

#### 🔴 **"NP" - No Procesado (ROJO = ALTO)**
```
¿Qué significa? "Es solo una idea, un borrador"
¿Afecta saldos? ❌ NO
¿Se puede modificar? ✅ SÍ, libremente
¿Cuándo usar? Al crear cualquier operación nueva

Ejemplo: "Estoy pensando en facturar $10,000 a EMPRESA_ABC"
```

#### 🟡 **"PV" - Procesado Virtual (AMARILLO = PRECAUCIÓN)**
```
¿Qué significa? "Ya está validado pero es reversible"
¿Afecta saldos? ❌ NO (aún)
¿Se puede modificar? ⚠️ Con autorización
¿Cuándo usar? Después de validaciones, antes de hacer definitivo

Ejemplo: "La factura está correcta, esperando aprobación final"
```

#### 🟢 **"PR" - Procesado Real (VERDE = ADELANTE)**
```
¿Qué significa? "¡YA ES OFICIAL Y DEFINITIVO!"
¿Afecta saldos? ✅ SÍ, actualiza inmediatamente
¿Se puede modificar? ❌ Solo cancelación formal
¿Cuándo usar? Cuando todo está aprobado y confirmado

Ejemplo: "Factura aprobada, cliente YA debe $10,000"
```

#### ⚫ **"CA" - Cancelado (NEGRO = ANULADO)**
```
¿Qué significa? "Se anuló por error o corrección"
¿Afecta saldos? ✅ Revierte el efecto si ya había afectado
¿Se puede modificar? ❌ Queda como registro histórico
¿Cuándo usar? Para corregir errores o anular operaciones

Ejemplo: "Factura cancelada por error, saldo restaurado"
```

### Transiciones Permitidas: Las Reglas del Juego

#### ✅ **CAMBIOS VÁLIDOS:**
```
NP → PV   ✓ (De borrador a validado)
NP → PR   ✓ (De borrador directo a definitivo)
PV → PR   ✓ (De validado a definitivo)
PV → CA   ✓ (Cancelar desde validado)
PR → CA   ✓ (Cancelar desde definitivo)
```

#### ❌ **CAMBIOS PROHIBIDOS:**
```
CA → cualquier estado ❌ (Lo cancelado NO se puede "rescatar")
PR → NP ❌ (Lo definitivo NO puede volver a borrador)
PR → PV ❌ (Lo definitivo NO puede "des-procesarse")
PV → NP ❌ (Lo validado NO puede retroceder)
```

### Flujos Típicos por Tipo de Operación

#### **FLUJO 1: Facturación Normal**
```
👤 Usuario crea factura
    ↓
🔴 Estado: NP (borrador)
    ↓
🧠 Sistema valida automáticamente
    ↓
🟡 Estado: PV (validado)
    ↓
👨‍💼 Supervisor aprueba
    ↓
🟢 Estado: PR (definitivo)
    ↓
💰 Saldo del cliente aumenta
```

#### **FLUJO 2: Pago Inmediato**
```
👤 Usuario registra pago en efectivo
    ↓
🔴 Estado: NP (borrador)
    ↓
🧠 Sistema valida automáticamente
    ↓
🟢 Estado: PR (definitivo directo)
    ↓
💰 Saldo del cliente disminuye
```

#### **FLUJO 3: Corrección de Error**
```
👨‍💼 Se detecta error en factura procesada
    ↓
🟢 Estado: PR (definitivo con error)
    ↓
🔧 Usuario autorizado cancela
    ↓
⚫ Estado: CA (cancelado)
    ↓
💰 Saldo del cliente se restaura
    ↓
👤 Se crea nueva operación correcta
```

---

## 🔄 EJEMPLO COMPLETO: CICLO DE VIDA MAESTRO

### **Escenario:** Factura de Venta con Error y Corrección

#### **FASE 1: CREACIÓN DEL PRE-MOVIMIENTO**
```
📅 15/enero/2025 - 10:35:42
👤 Usuario: "Facturar $11,600 a EMPRESA_ABC"

🧾 PRE-MOVIMIENTO #12345:
├── Estado: NP (No Procesado)
├── Cliente: EMPRESA_ABC
├── Total: $11,600
├── F_OPERACION: 15/enero/2025
├── F_LIQUIDACION: 14/febrero/2025
└── Detalles:
    ├── SUBTOTAL: $10,000
    └── IVA: $1,600

💰 Saldo EMPRESA_ABC: Sin cambios (aún es borrador)
```

#### **FASE 2: VALIDACIÓN AUTOMÁTICA**
```
📅 15/enero/2025 - 10:36:15
🧠 Sistema valida:
✅ Fechas son días hábiles
✅ Conceptos suman $11,600
✅ Cliente existe y está activo
✅ IVA calculado correctamente

🧾 PRE-MOVIMIENTO #12345:
├── Estado: PV (Procesado Virtual)
└── (todo lo demás igual)

💰 Saldo EMPRESA_ABC: Sin cambios (aún no es definitivo)
```

#### **FASE 3: APROBACIÓN Y PROCESAMIENTO**
```
📅 15/enero/2025 - 14:23:15
👨‍💼 Supervisor: "Aprobado"

✅ MOVIMIENTO #67890:
├── Estado: PR (Procesado Real)
├── Ref. Pre-movimiento: #12345
├── Timestamp Procesamiento: 15/ene 14:23:15
└── (hereda todos los datos del pre-movimiento)

💰 Saldo EMPRESA_ABC: +$11,600 (YA nos debe más)
```

#### **FASE 4: DETECCIÓN DE ERROR**
```
📅 16/enero/2025 - 09:15:30
👨‍💼 Supervisor: "Error! El monto debía ser $10,000, no $11,600"

✅ MOVIMIENTO #67890:
├── Estado: CA (Cancelado)
├── Usuario Cancelación: SUPERVISOR_01
├── Razón: "Error en monto original"
└── Timestamp Cancelación: 16/ene 09:15:30

💰 Saldo EMPRESA_ABC: -$11,600 (restaurado al estado anterior)
```

#### **FASE 5: CREACIÓN DE OPERACIÓN CORRECTA**
```
📅 16/enero/2025 - 09:20:45
👤 Usuario: "Facturar $10,000 a EMPRESA_ABC (corrección)"

🧾 PRE-MOVIMIENTO #12346:
├── Estado: NP → PV → PR
├── Total: $10,000
└── Detalles:
    ├── SUBTOTAL: $8,620
    └── IVA: $1,380

💰 Saldo EMPRESA_ABC: +$10,000 (monto correcto)
```

---

## 💡 BENEFICIOS DEL SISTEMA DE ESTADOS

### **Para CONTROL DE RIESGO:**
✅ **Imposible procesar** operaciones incorrectas accidentalmente  
✅ **Múltiples puntos de validación** antes de afectar saldos  
✅ **Trazabilidad completa** de quién hizo qué y cuándo  

### **Para OPERACIÓN DIARIA:**
✅ **Borradores seguros** - puedes experimentar sin afectar nada  
✅ **Aprobaciones controladas** - supervisores pueden revisar antes  
✅ **Correcciones formales** - errores se documentan y rastrean  

### **Para AUDITORÍA:**
✅ **Historia completa** - nunca se pierde información  
✅ **Timestamps precisos** - se sabe exactamente cuándo pasó cada cosa  
✅ **Usuarios identificados** - quién creó, quién aprobó, quién canceló  

### **Para CUMPLIMIENTO:**
✅ **Proceso documentado** - cada paso queda registrado  
✅ **Separación de funciones** - quien crea ≠ quien aprueba  
✅ **Reversiones controladas** - cancelaciones requieren autorización  

---

## 📊 COMPARACIÓN: ANTES vs. CORE FINANCIERO

### **SISTEMA ANTERIOR:**
```
❌ "Borradores" se perdían o confundían
❌ Cambios sin control ni trazabilidad
❌ Saldos actualizados "cuando se acordaban"
❌ Errores difíciles de rastrear y corregir
❌ No se sabía quién había hecho qué
❌ Fechas calculadas manualmente (errores frecuentes)
```

### **CORE FINANCIERO:**
```
✅ Estados controlados con validaciones automáticas
✅ Trazabilidad completa con timestamps precisos
✅ Saldos actualizados automáticamente al procesar
✅ Errores rastreables y corregibles formalmente
✅ Usuarios identificados en cada acción
✅ Fechas inteligentes con calendario de días hábiles
```

---

## 🎯 RESUMEN EJECUTIVO

El **Core Financiero** convierte el caos de transacciones manuales en un **proceso controlado y seguro**:

### **1. PRE-MOVIMIENTOS (Las Ideas):**
- Registran intenciones sin afectar saldos
- Permiten validación y corrección segura
- Incluyen desglose detallado automático

### **2. MOVIMIENTOS (Las Realidades):**
- Son el resultado de procesar pre-movimientos
- Afectan saldos automáticamente
- Mantienen trazabilidad completa al origen

### **3. FECHAS INTELIGENTES:**
- Calculan vencimientos automáticamente
- Respetan días hábiles y festivos
- Permiten ajustes contables flexibles

### **4. ESTADOS CONTROLADOS:**
- Garantizan proceso seguro paso a paso
- Previenen errores accidentales
- Facilitan correcciones formales

---

**RESULTADO:** Un sistema que piensa como contador experto, actúa como auditor meticuloso, y opera como reloj suizo - **preciso, confiable, y que nunca olvida nada**.

---

*"Con el Core Financiero, cada peso tiene su historia completa: de dónde viene, a dónde va, cuándo sucede, y quién es responsable de cada paso del camino."*