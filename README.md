# Core Financiero - Java/Spring Boot

Sistema de gestión de transacciones financieras migrado desde Oracle PL/SQL a Java/Spring Boot.

## Características Principales

- **Gestión de Pre-movimientos**: Intenciones de transacción antes del procesamiento final
- **Control de Estados**: NP (No Procesado) → PV (Procesado Virtual) → PR (Procesado Real) / CA (Cancelado)
- **Sistema de Fechas**: Gestión compleja de días hábiles, fechas de liquidación T+0 a T+5
- **Procesamiento Transaccional**: Operaciones financieras con integridad garantizada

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
├── entity/          # Entidades JPA
├── repository/      # Repositorios Spring Data
├── service/         # Lógica de negocio
├── controller/      # REST APIs
├── dto/            # DTOs para transferencia
├── exception/      # Manejo de excepciones
└── util/           # Utilidades
```

## Fases de Desarrollo

- [x] **Fase 1**: Infraestructura y Base (ACTUAL)
- [ ] **Fase 2**: Entidades y Repositorios Base
- [ ] **Fase 3**: Servicios de Gestión de Fechas
- [ ] **Fase 4**: Lógica de Pre-Movimientos
- [ ] **Fase 5**: Procesador de Movimientos
- [ ] **Fase 6**: APIs REST y Integración
- [ ] **Fase 7**: Testing y Validación
- [ ] **Fase 8**: Migración de Datos y Deployment