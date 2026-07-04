# Complete Setup Guide

## Prerequisites

### Backend
- Java 17+
- PostgreSQL 12+
- Maven 3.8+

### Frontend
- Node.js 18+
- npm 9+

## Backend Setup

### 1. Create Database
```bash
creatdb vrls_db
```

### 2. Configure application.yml
Edit `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/vrls_db
    username: postgres
    password: postgres

app:
  jwt:
    secret: your-secret-key-minimum-32-chars
```

### 3. Build & Run
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Server: http://localhost:8080/api
Swagger: http://localhost:8080/api/swagger-ui.html

## Frontend Setup

### 1. Install Dependencies
```bash
cd frontend
npm install
```

### 2. Configure API URL
Edit `frontend/src/environments/environment.ts`:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

### 3. Run
```bash
npm start
```

App: http://localhost:4200

## Database Schema

Schema is initialized automatically via Flyway migrations.

Main tables:
- users, roles, user_roles
- vehicles, registrations
- licenses
- inspections
- fines
- audit_log, notifications

## API Endpoints

### Auth
- POST /auth/register
- POST /auth/login

### Vehicles
- POST /vehicles/register
- GET /vehicles/{id}
- GET /vehicles/owner/{ownerId}
- PUT /vehicles/{id}/approve

### Licenses
- POST /licenses/renew/{vehicleId}
- GET /licenses/{vehicleId}
- GET /licenses/expired

### Inspections
- POST /inspections/{vehicleId}
- GET /inspections/upcoming

### Fines
- GET /fines/{ownerId}
- POST /fines/pay/{fineId}

## Testing

### Backend
```bash
mvn test
```

### Frontend
```bash
npm test
```

## Production Build

### Backend
```bash
cd backend
mvn clean package -Pprod
```

### Frontend
```bash
cd frontend
npm run build -- --configuration production
```