# Vehicle Registration & Licensing System - Backend

## Quick Start

### Prerequisites
- Java 17+
- PostgreSQL 12+
- Maven 3.8+

### Setup

1. Create Database:
```bash
creatdb vrls_db
```

2. Configure database in `src/main/resources/application.yml`

3. Build:
```bash
mvn clean install
```

4. Run:
```bash
mvn spring-boot:run
```

Server runs at: http://localhost:8080/api

Swagger UI: http://localhost:8080/api/swagger-ui.html

## API Endpoints

### Authentication
- POST /auth/register
- POST /auth/login

### Vehicle Management
- POST /vehicles/register
- GET /vehicles/{id}
- GET /vehicles/owner/{ownerId}
- PUT /vehicles/{id}/approve

### License Management
- POST /licenses/renew/{vehicleId}
- GET /licenses/{vehicleId}
- GET /licenses/expired

### Inspection Management
- POST /inspections/{vehicleId}
- GET /inspections/upcoming

### Fine Management
- GET /fines/{ownerId}
- POST /fines/pay/{fineId}

## Database Schema

Schema initialized via Flyway migrations in `src/main/resources/db/migration/`