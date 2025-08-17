# 💰 Core Financiero: Saldos, Históricos y Conciliación para Área de Negocio

## ¿Qué es un Saldo en el Core Financiero?

Un **saldo** es como la **"cuenta corriente"** que cada cliente tiene con tu empresa. Es el registro actualizado al minuto de **cuánto dinero está involucrado** en la relación comercial: si te debe, si le debes, o si están a mano.

**Pero el Core Financiero va más allá:** No solo sabe cuánto debe cada cliente **HOY**, sino que puede decirte cuánto debía **cualquier día del pasado**, como si fuera una máquina del tiempo financiera.

---

## 💼 TIPOS DE SALDOS: Más Allá del "Debe/Haber"

### **1. SALDO EFECTIVO** 💵
*"El dinero real que está en juego"*

#### ¿Qué es?
Es el saldo **real y oficial** que resulta de todas las transacciones **definitivamente procesadas** (estado PR - Procesado Real).

#### Ejemplo Visual:
```
Cliente: EMPRESA_ABC
┌─────────────────────────────────┐
│ SALDO EFECTIVO: $45,000        │
│ Significa: Nos debe $45,000     │
│ Incluye: Solo operaciones PR    │
│ Excluye: Borradores y pendientes │
└─────────────────────────────────┘
```

#### ¿Cuándo cambia?
- ✅ Cuando se **procesa** una factura (PR)
- ✅ Cuando se **confirma** un pago (PR)
- ✅ Cuando se **cancela** una operación (CA)
- ❌ **NO** cambia con pre-movimientos en borrador (NP)

---

### **2. SALDO DISPONIBLE** 🏦
*"El dinero que realmente se puede usar"*

#### ¿Qué es?
Es el saldo efectivo **menos cualquier bloqueo** o reserva que pueda existir. Es lo que **realmente está disponible** para nuevas operaciones.

#### Ejemplo Visual:
```
Cliente: CONSTRUCTORA_XYZ
┌─────────────────────────────────┐
│ SALDO EFECTIVO: $100,000       │
│ MENOS: Bloqueos: $20,000        │
│ SALDO DISPONIBLE: $80,000      │
│ Significa: Solo puede usar $80K │
└─────────────────────────────────┘
```

#### ¿Para qué sirve?
- **Control de crédito:** ¿Puede el cliente contraer más deuda?
- **Aprobaciones automáticas:** ¿Se puede autorizar esta operación?
- **Gestión de riesgo:** ¿Cuánto puede operar sin riesgo?

---

### **3. SALDO BLOQUEADO** 🔒
*"El dinero que está 'reservado' temporalmente"*

#### ¿Qué es?
Son montos que están **"apartados"** para operaciones específicas pero que aún no se han ejecutado definitivamente.

#### Ejemplo Visual:
```
Cliente: INDUSTRIAS_123
┌─────────────────────────────────┐
│ Préstamo pre-aprobado: $50,000  │
│ Estado: En proceso de firmas    │
│ Efecto: SALDO BLOQUEADO +$50K   │
│ Resultado: No puede usar esos   │
│           $50K para otra cosa   │
└─────────────────────────────────┘
```

#### ¿Cuándo se usa?
- **Pre-aprobaciones:** Créditos en proceso
- **Operaciones grandes:** Que requieren autorización múltiple
- **Garantías:** Montos en garantía para otros clientes

---

## 📸 SALDOS HISTÓRICOS: "Fotografías" Diarias

### ¿Qué son las "Fotografías" de Saldos?

Cada día, el sistema toma una **"fotografía"** de todos los saldos de todos los clientes. Es como tener un **álbum fotográfico financiero** donde puedes ver exactamente cómo estaba cada cliente cualquier día del pasado.

### Ejemplo Visual del Álbum:
```
📸 ÁLBUM DE SALDOS - EMPRESA_ABC

📅 01/enero/2025: $35,000 (debe)
📅 05/enero/2025: $45,000 (factura +$10K)
📅 10/enero/2025: $35,000 (pago -$10K)
📅 15/enero/2025: $42,000 (factura +$7K)
📅 20/enero/2025: $42,000 (sin cambios)
📅 HOY 25/enero: $38,000 (pago -$4K)
```

### ¿Cómo Funciona Técnicamente?

#### **Proceso Automático Diario:**
```
🌅 Cada mañana a las 6:00 AM:
1. Sistema toma "foto" de todos los saldos
2. Guarda la imagen en tabla PFIN_SALDO
3. Campo F_FOTO = fecha de la fotografía
4. Proceso completamente automático
```

#### **Estructura de Cada Fotografía:**
```
📸 FOTOGRAFÍA DEL 15/enero/2025
┌─────────────────────────────────┐
│ Cliente: EMPRESA_ABC            │
│ F_FOTO: 15/enero/2025          │
│ SDO_EFECTIVO: $42,000          │
│ CVE_DIVISA: MXN                │
│ CVE_GPO_EMPRESA: 001           │
│ CVE_EMPRESA: 001               │
└─────────────────────────────────┘
```

---

## 🔍 CONSULTAS DE SALDO EN FECHAS PASADAS

### ¿Para Qué Sirve Consultar Saldos Históricos?

#### **PARA CONTABILIDAD:**
- **Cierres mensuales:** "¿Cuánto debían todos al 31 de diciembre?"
- **Auditorías:** "¿Cómo estaba este cliente el día X?"
- **Reportes regulatorios:** Estados financieros de fechas específicas

#### **PARA COBRANZA:**
- **Análisis de morosidad:** "¿Cuánto tiempo lleva debiendo?"
- **Seguimiento de pagos:** "¿Cumplió con lo prometido?"
- **Gestión de cartera:** Evolución de la deuda

#### **PARA GERENCIA:**
- **Análisis de tendencias:** "¿Los saldos están creciendo o bajando?"
- **Toma de decisiones:** "¿Cómo afectó esa campaña los saldos?"
- **Proyecciones:** Basadas en comportamiento histórico

### Ejemplos de Consultas Útiles:

#### **CONSULTA 1: Saldo de un Cliente en Fecha Específica**
```
💬 Pregunta de Negocio:
"¿Cuánto debía EMPRESA_ABC el 31 de diciembre?"

🔍 Consulta del Sistema:
Cliente: EMPRESA_ABC
Fecha: 31/diciembre/2024

📊 Resultado:
Saldo al 31/dic/2024: $125,000
Estado: Deudor (nos debe)
Divisa: MXN
```

#### **CONSULTA 2: Evolución de Saldo en Rango de Fechas**
```
💬 Pregunta de Negocio:
"¿Cómo evolucionó el saldo de CONSTRUCTORA_XYZ en enero?"

🔍 Consulta del Sistema:
Cliente: CONSTRUCTORA_XYZ
Período: 01/enero al 31/enero/2025

📊 Resultado:
01/ene: $80,000
10/ene: $95,000 (+$15K factura)
15/ene: $85,000 (-$10K pago)
25/ene: $90,000 (+$5K cargo mora)
31/ene: $75,000 (-$15K pago)

📈 Tendencia: Bajó $5,000 en el mes
```

#### **CONSULTA 3: Todos los Clientes en una Fecha**
```
💬 Pregunta de Negocio:
"¿Cuál era la cartera total al 31 de diciembre?"

🔍 Consulta del Sistema:
Fecha: 31/diciembre/2024
Incluir: Todos los clientes activos

📊 Resultado:
Total clientes: 1,247
Cartera total: $15,250,000
Promedio por cliente: $12,234
Clientes deudores: 1,180 (94.6%)
Clientes acreedores: 67 (5.4%)
```

---

## ⚖️ CONCILIACIÓN DE SALDOS

### ¿Qué es la Conciliación?

**Conciliar** es **verificar que los números cuadren** entre diferentes fuentes o sistemas. Es como cuando revisas que el saldo de tu tarjeta de crédito coincida entre el estado de cuenta y tu control personal.

### Tipos de Conciliación en el Core Financiero:

#### **1. CONCILIACIÓN INTERNA** 🔍
*"¿Los números del sistema cuadran entre sí?"*

##### ¿Qué verifica?
- Suma de movimientos = Cambio en saldos
- Movimientos por fecha = Fotografías diarias
- Pre-movimientos procesados = Movimientos creados

##### Ejemplo de Validación:
```
✅ CONCILIACIÓN EXITOSA:
Saldo 01/ene: $100,000
+ Facturas día: +$25,000
- Pagos día: -$15,000
= Saldo calculado: $110,000
= Saldo fotografía: $110,000 ✓ CUADRA
```

##### ¿Qué pasa si no cuadra?
```
❌ DESCUADRE DETECTADO:
Saldo calculado: $110,000
Saldo fotografía: $108,000
Diferencia: $2,000

🚨 Alerta automática:
"Descuadre detectado en cliente EMPRESA_ABC
Diferencia: $2,000. Revisar movimientos del día."

🔧 Proceso de corrección:
1. Sistema identifica movimientos sospechosos
2. Genera reporte de investigación
3. Equipo financiero revisa y corrige
```

---

#### **2. CONCILIACIÓN EXTERNA** 🏦
*"¿Nuestros números coinciden con los del cliente/banco?"*

##### ¿Con quién se concilia?
- **Estados de cuenta** de clientes
- **Reportes bancarios**
- **Sistemas contables** externos
- **Facturas** vs. pagos recibidos

##### Ejemplo de Proceso:
```
📄 Cliente envía estado de cuenta:
"Según nuestros registros, debemos $95,000"

🔍 Sistema consulta:
Cliente: EMPRESA_ABC
Saldo actual: $98,000

❌ Diferencia encontrada: $3,000

🕵️ Investigación automática:
Sistema genera reporte de diferencias:
- Facturas en nuestro sistema no en el suyo
- Pagos en su sistema no en el nuestro
- Diferencias en fechas de aplicación

📊 Reporte de conciliación:
┌─────────────────────────────────┐
│ CONCILIACIÓN EMPRESA_ABC        │
│ Saldo nuestro: $98,000         │
│ Saldo cliente: $95,000         │
│ Diferencia: $3,000             │
│                                 │
│ ANÁLISIS:                       │
│ • Factura #1001 no reportada    │
│   por cliente: $2,500           │
│ • Pago aplicado con diferente   │
│   fecha: $500                   │
│                                 │
│ ACCIONES REQUERIDAS:            │
│ • Enviar copia factura #1001    │
│ • Verificar fecha pago          │
└─────────────────────────────────┘
```

---

#### **3. CONCILIACIÓN CONTABLE** 📚
*"¿Los saldos individuales suman el total contable?"*

##### ¿Qué verifica?
- Suma de saldos individuales = Saldo de la cuenta mayor
- Movimientos del día = Asientos contables
- Clasificación por tipo de cliente

##### Ejemplo de Verificación:
```
📊 CONCILIACIÓN CONTABLE DIARIA:

Cuenta Mayor "Clientes": $2,500,000

Suma individual de clientes:
├── EMPRESA_ABC: $98,000
├── CONSTRUCTORA_XYZ: $85,000
├── INDUSTRIAS_123: $120,000
├── [1,244 clientes más]
└── TOTAL: $2,500,000 ✓ CUADRA

✅ RESULTADO: Conciliación exitosa
```

---

## 📊 REPORTES Y CONSULTAS ÚTILES

### **REPORTE 1: Evolución de Cartera**
```
📈 CARTERA POR SEMANAS - ENERO 2025

Semana 1: $2,250,000
Semana 2: $2,385,000 (+6.0%)
Semana 3: $2,420,000 (+1.5%)
Semana 4: $2,395,000 (-1.0%)

📊 Análisis:
• Crecimiento neto: +$145,000 (6.4%)
• Nuevas facturas: $380,000
• Pagos recibidos: $235,000
• Tendencia: Crecimiento controlado
```

### **REPORTE 2: Top 10 Clientes por Saldo**
```
🏆 TOP 10 DEUDORES - 25/enero/2025

1. CONSTRUCTORA_MEGA: $250,000
2. INDUSTRIAS_ALPHA: $185,000
3. EMPRESA_BETA: $165,000
4. COMERCIAL_GAMMA: $145,000
5. SERVICIOS_DELTA: $125,000
6. GRUPO_EPSILON: $110,000
7. CORPORATIVO_ZETA: $95,000
8. NEGOCIOS_ETA: $85,000
9. SOLUCIONES_THETA: $75,000
10. EMPRESA_IOTA: $65,000

Total Top 10: $1,300,000 (52% de la cartera)
```

### **REPORTE 3: Análisis de Morosidad**
```
⚠️ ANÁLISIS DE MOROSIDAD - 25/enero/2025

Cartera Total: $2,500,000

Por Antigüedad:
├── Al corriente (0-30 días): $1,875,000 (75%)
├── Vencida 31-60 días: $375,000 (15%)
├── Vencida 61-90 días: $187,500 (7.5%)
└── Vencida >90 días: $62,500 (2.5%)

🚨 Alertas:
• 5 clientes con >$50K vencidos >60 días
• Incremento de 12% en cartera vencida vs. mes anterior
• Recomendar acciones de cobranza intensiva
```

---

## 🎯 CASOS DE USO PRÁCTICOS

### **CASO 1: Auditoría Sorpresa**
```
📞 Llamada del auditor:
"Necesito el saldo de todos los clientes al 15 de noviembre"

⏱️ Respuesta inmediata:
Consulta automática a fotografías históricas

📊 Resultado en 30 segundos:
- Reporte completo de 1,247 clientes
- Saldos al 15/noviembre/2024
- Totales por divisa y empresa
- Archivo Excel para auditor
```

### **CASO 2: Cliente Disputa Saldo**
```
📞 Cliente llama molesto:
"Ustedes dicen que debo $150K, pero yo tengo $120K"

🔍 Investigación inmediata:
1. Consulta histórico del cliente
2. Identifica diferencias
3. Genera reporte de conciliación

📄 Resultado en 5 minutos:
Diferencia explicada:
- Factura #2501 de dic/2024: $25K
- Pago duplicado en sistema cliente: $5K
- Cliente acepta diferencia y programa pago
```

### **CASO 3: Cierre Mensual**
```
📅 31 de enero - Cierre mensual:

🔄 Proceso automático:
1. Fotografía final de todos los saldos
2. Conciliación automática interna
3. Generación de reportes regulatorios
4. Validación contable automática

✅ Resultado:
Cierre completado en 2 horas
Todos los saldos conciliados
Reportes listos para contabilidad
```

---

## 💡 BENEFICIOS PARA EL NEGOCIO

### **PARA COBRANZA:**
✅ **Histórico completo** - Saber exactamente cómo ha evolucionado cada cliente  
✅ **Consultas instantáneas** - Responder dudas de clientes inmediatamente  
✅ **Análisis de tendencias** - Identificar patrones de pago  
✅ **Conciliación rápida** - Resolver disputas en minutos  

### **PARA CONTABILIDAD:**
✅ **Cierres automáticos** - Fotografías diarias listas para usar  
✅ **Conciliación continua** - Validación automática de números  
✅ **Auditorías sin estrés** - Información histórica siempre disponible  
✅ **Reportes instantáneos** - Estados financieros en tiempo real  

### **PARA GERENCIA:**
✅ **KPIs en tiempo real** - Saber el estado de la cartera HOY  
✅ **Análisis predictivo** - Tendencias basadas en históricos  
✅ **Control de riesgo** - Identificación temprana de problemas  
✅ **Toma de decisiones** - Información precisa y oportuna  

### **PARA AUDITORÍA:**
✅ **Trazabilidad total** - Cada peso documentado desde origen  
✅ **Evidencia completa** - Fotografías de cualquier fecha  
✅ **Proceso auditable** - Conciliaciones documentadas  
✅ **Cumplimiento automático** - Controles internos garantizados  

---

## 🔄 COMPARACIÓN: ANTES vs. CORE FINANCIERO

### **SISTEMA ANTERIOR:**
```
❌ Saldos calculados manualmente cada mes
❌ Históricos en hojas de Excel perdidas
❌ Conciliaciones toman días o semanas
❌ Disputas de clientes difíciles de resolver
❌ Auditorías requieren semanas de preparación
❌ Errores difíciles de detectar y corregir
```

### **CORE FINANCIERO:**
```
✅ Saldos actualizados en tiempo real
✅ Históricos automáticos desde el primer día
✅ Conciliaciones automáticas continuas
✅ Disputas resueltas en minutos
✅ Auditorías con respuesta instantánea
✅ Errores detectados y alertados automáticamente
```

---

## 📈 MÉTRICAS DE IMPACTO

| **Proceso** | **Tiempo Antes** | **Tiempo Ahora** | **Precisión Antes** | **Precisión Ahora** |
|-------------|------------------|------------------|---------------------|---------------------|
| Consulta saldo histórico | 2-3 horas | 30 segundos | 85% | 100% |
| Conciliación cliente | 1-2 días | 5 minutos | 90% | 100% |
| Cierre mensual | 3-5 días | 2 horas | 95% | 100% |
| Respuesta a auditor | 1-2 semanas | Inmediata | 80% | 100% |
| Detección de errores | Al final del mes | Tiempo real | 70% | 100% |

---

## 🎯 RESUMEN EJECUTIVO

El **sistema de saldos** del Core Financiero es como tener:

### **📸 Un Fotógrafo Profesional:**
- Toma "fotos" perfectas de todos los saldos cada día
- Nunca pierde una imagen
- Calidad perfecta garantizada

### **🔍 Un Detective Financiero:**
- Encuentra diferencias automáticamente
- Investiga discrepancias al instante
- Documenta toda la evidencia

### **⚖️ Un Auditor Interno:**
- Verifica que todo cuadre 24/7
- Alerta inmediatamente si algo está mal
- Mantiene evidencia completa siempre

### **📊 Un Analista Experto:**
- Genera reportes instantáneos
- Identifica tendencias automáticamente
- Proporciona KPIs en tiempo real

---

**RESULTADO:** Control total, información perfecta, y tranquilidad absoluta sobre cada peso que maneja tu empresa.

---

*"Con el Core Financiero, no solo sabes cuánto debe cada cliente HOY, sino que puedes viajar en el tiempo financiero y saber exactamente cuánto debía cualquier día del pasado, con precisión de centavo."*