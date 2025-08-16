# Core Financiero - Java/Spring Boot

Sistema de gestión de transacciones financieras migrado desde Oracle PL/SQL a Java/Spring Boot.

## 📋 Documentación del Sistema

La documentación completa del sistema se encuentra en: `/Users/mike/Desarrollo/obsidian/proyectos/Core Financiero/`

### 📚 Documentos Principales
- **[Índice - Core Financiero.md](../obsidian/proyectos/Core%20Financiero/Índice%20-%20Core%20Financiero.md)** - Mapa de navegación completo
- **[Definición Pre Movimiento.md](../obsidian/proyectos/Core%20Financiero/Definición%20Pre%20Movimiento.md)** - Conceptos fundamentales
- **[Definición Movimiento.md](../obsidian/proyectos/Core%20Financiero/Definición%20Movimiento.md)** - Transacciones definitivas
- **[Manejo de Fechas en el Core Financiero.md](../obsidian/proyectos/Core%20Financiero/Manejo%20de%20Fechas%20en%20el%20Core%20Financiero.md)** - Sistema de calendario
- **[Pre-movimiento, Conceptos y Movimiento.md](../obsidian/proyectos/Core%20Financiero/Pre-movimiento,%20Conceptos%20y%20Movimiento.md)** - Flujo completo

### 🔧 Implementación Técnica Original (PL/SQL)
- **[PKG_PROCESOS.md](../obsidian/proyectos/Core%20Financiero/codigos/PKG_PROCESOS.md)** - Paquete de procesos
- **[PKG_PROCESADOR_FINANCIERO.md](../obsidian/proyectos/Core%20Financiero/codigos/PKG_PROCESADOR_FINANCIERO.md)** - Procesador financiero

### ⚙️ Configuración Avanzada
- **[Relación tablas PFIN_CAT_OPERACION Y PFIN_CAT_CONCEPTO.md](../obsidian/proyectos/Core%20Financiero/Relación%20tablas%20PFIN_CAT_OPERACION%20Y%20PFIN_CAT_CONCEPTO.md)**
- **[mejora-relacion-operacion-concepto.md](../obsidian/proyectos/Core%20Financiero/mejora-relacion-operacion-concepto.md)**

## Características Principales

- **Gestión de Pre-movimientos**: Intenciones de transacción antes del procesamiento final
- **Control de Estados**: NP (No Procesado) → PV (Procesado Virtual) → PR (Procesado Real) / CA (Cancelado)
- **Sistema de Fechas**: Gestión compleja de días hábiles, fechas de liquidación T+0 a T+5
- **Procesamiento Transaccional**: Operaciones financieras con integridad garantizada
- **Automatización de Conceptos**: Sistema automático de configuración operación-concepto

## Tecnologías

- **Java 21** (LTS)
- **Spring Boot 3.3.5**
- **Spring Data JPA** + Hibernate
- **H2 Database** (desarrollo) / **MySQL 8.0+** (producción)
- **Maven** como gestor de dependencias

## Requisitos

- Java 21 o superior
- Maven 3.8+
- (Opcional) MySQL 8.0+ para perfil de producción

## Ejecución

### Desarrollo (H2 en memoria)
```bash
mvn spring-boot:run
```

### Con MySQL
```bash
mvn spring-boot:run -Dspring.profiles.active=mysql
```

## URLs Importantes

- **Aplicación**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console (solo en desarrollo)
- **Health Check**: http://localhost:8080/api/health
- **Actuator**: http://localhost:8080/actuator

## Base de Datos H2

- **URL**: `jdbc:h2:mem:financiero_core`
- **Usuario**: `sa`
- **Password**: _(vacío)_

## Testing

```bash
mvn test
```

## Estructura del Proyecto

```
src/main/java/com/financiero/core/
├── config/          # Configuraciones
├── entity/          # Entidades JPA (implementa tablas documentadas)
├── repository/      # Repositorios Spring Data
├── service/         # Lógica de negocio (migración de paquetes PL/SQL)
├── controller/      # REST APIs
├── dto/            # DTOs para transferencia
├── exception/      # Manejo de excepciones
└── util/           # Utilidades
```

## 🔄 Mapeo Implementación vs Documentación

### Entidades JPA → Documentación
| Entidad Java | Documentación |
|-------------|---------------|
| `PfinPreMovimiento` | [Definición Pre Movimiento.md](../obsidian/proyectos/Core%20Financiero/Definición%20Pre%20Movimiento.md) |
| `PfinMovimiento` | [Definición Movimiento.md](../obsidian/proyectos/Core%20Financiero/Definición%20Movimiento.md) |
| `PfinCatOperacionConcepto` | [Relación tablas PFIN_CAT_OPERACION Y PFIN_CAT_CONCEPTO.md](../obsidian/proyectos/Core%20Financiero/Relación%20tablas%20PFIN_CAT_OPERACION%20Y%20PFIN_CAT_CONCEPTO.md) |
| `PfinDiaLiquidacion` | [Manejo de Fechas en el Core Financiero.md](../obsidian/proyectos/Core%20Financiero/Manejo%20de%20Fechas%20en%20el%20Core%20Financiero.md) |

### Servicios Java → Paquetes PL/SQL
| Servicio Java | Paquete PL/SQL Original | Documentación |
|--------------|------------------------|---------------|
| `CalendarioService` | `PKG_PROCESOS.RecorreFecha()` | [PKG_PROCESOS.md](../obsidian/proyectos/Core%20Financiero/codigos/PKG_PROCESOS.md) |
| `PreMovimientoService` | `PKG_PROCESOS.pGeneraPreMovto()` | [PKG_PROCESOS.md](../obsidian/proyectos/Core%20Financiero/codigos/PKG_PROCESOS.md) |
| `MovimientoService` | `PKG_PROCESADOR_FINANCIERO.pProcesaMovimiento()` | [PKG_PROCESADOR_FINANCIERO.md](../obsidian/proyectos/Core%20Financiero/codigos/PKG_PROCESADOR_FINANCIERO.md) |
| `SaldoService` | `PKG_PROCESADOR_FINANCIERO` | [PKG_PROCESADOR_FINANCIERO.md](../obsidian/proyectos/Core%20Financiero/codigos/PKG_PROCESADOR_FINANCIERO.md) |

### Estados del Sistema
Implementados en las entidades y validados por los servicios según [Estados de Movimiento](../obsidian/proyectos/Core%20Financiero/Definición%20Movimiento.md):
- **NP**: No Procesado (inicial)
- **PV**: Procesado Virtual (validado, reversible)  
- **PR**: Procesado Real (definitivo)
- **CA**: Cancelado (revertido)

## Fases de Desarrollo

- [x] **Fase 1**: Infraestructura y Base
- [x] **Fase 2**: Entidades JPA y Repositorios
- [x] **Fase 3**: Servicios de Gestión de Fechas
- [x] **Fase 4**: Lógica de Pre-Movimientos  
- [x] **Fase 5**: Procesador de Movimientos
- [x] **Fase 6**: APIs REST y Controladores
- [x] **Fase 7**: Testing Unitario e Integración (ACTUAL)
- [ ] **Fase 8**: Optimización y Refinamiento
- [ ] **Fase 9**: Documentación Técnica APIs
- [ ] **Fase 10**: Migración de Datos y Deployment

### 📈 Estado Actual del Desarrollo

#### ✅ Completado
- **Todas las entidades JPA** implementadas según documentación
- **Servicios principales** con lógica de negocio migrada
- **APIs REST** para todas las operaciones principales
- **Sistema de fechas** y calendario implementado
- **Testing comprehensivo** con cobertura alta
- **Configuración automática** operación-concepto

#### 🔄 En Desarrollo  
- Optimización de rendimiento
- Refinamiento de validaciones
- Casos edge adicionales en testing

#### 📋 Pendiente
- Documentación técnica de APIs (Swagger mejorado)
- Scripts de migración de datos desde Oracle
- Configuración para deployment en producción