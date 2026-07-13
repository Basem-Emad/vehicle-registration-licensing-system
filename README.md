# 🚗 Vehicle Registration & Licensing System

<p align="center">

![Java](https://img.shields.io/badge/Java-21-red?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot)
![Angular](https://img.shields.io/badge/Angular-20-DD0031?style=for-the-badge&logo=angular)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?style=for-the-badge&logo=postgresql)
![JWT](https://img.shields.io/badge/JWT-Authentication-black?style=for-the-badge&logo=jsonwebtokens)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=for-the-badge&logo=docker)
![Flyway](https://img.shields.io/badge/Flyway-Database_Migrations-CC0200?style=for-the-badge&logo=flyway)
![JUnit5](https://img.shields.io/badge/JUnit-5-success?style=for-the-badge)
![Mockito](https://img.shields.io/badge/Mockito-Testing-green?style=for-the-badge)

</p>

---

# 📌 Overview

The **Vehicle Registration & Licensing System (VRLS)** is a full-stack enterprise web application designed to digitize and simplify vehicle registration services.

The system provides secure authentication, vehicle registration, driver's license management, traffic fine processing, inspection scheduling, notifications, and administrative management through a modern Angular frontend and a Spring Boot backend.

The project follows enterprise software architecture principles including layered architecture, RESTful APIs, JWT authentication, DTO mapping, validation, exception handling, database migrations, and comprehensive automated testing.

---

# ✨ Features

## 🔐 Authentication

- JWT Authentication
- Secure Login
- User Registration
- Role-Based Authorization
- Password Encryption
- Protected API Endpoints

---

## 🚘 Vehicle Management

- Register Vehicle
- Update Vehicle Information
- Search Vehicles
- View Vehicle Details
- Vehicle Ownership
- Vehicle Status Tracking

---

## 🪪 Driver License Management

- Issue License
- Renew License
- View License Details
- License Validation
- Expiration Tracking

---

## 🚦 Vehicle Registration

- Register Vehicles
- Renew Registration
- Registration Status
- Registration History

---

## 🚓 Traffic Fine Management

- Issue Fine
- Pay Fine
- Fine History
- Outstanding Fines

---

## 🔍 Vehicle Inspection

- Schedule Inspection
- Complete Inspection
- Inspection History
- Inspection Status

---

## 🔔 Notifications

- User Notifications
- Read / Unread Status
- Notification History

---

## 👨‍💼 Administration

- User Management
- Vehicle Management
- License Administration
- Fine Administration
- Inspection Administration

---

# 🏗️ System Architecture

```mermaid
flowchart LR

User([👤 User])

subgraph Frontend
Angular[Angular 20]
Components[Standalone Components]
Guards[Route Guards]
Interceptor[JWT Interceptor]
end

subgraph Backend
Controllers[REST Controllers]
Security[Spring Security]
JWT[JWT Authentication]
Services[Business Services]
Repositories[Spring Data JPA]
end

subgraph Database
Flyway[Flyway]
PostgreSQL[(PostgreSQL)]
end

User --> Angular
Angular --> Components
Components --> Guards
Guards --> Interceptor
Interceptor --> Controllers
Controllers --> Security
Security --> JWT
JWT --> Services
Services --> Repositories
Repositories --> PostgreSQL
Flyway --> PostgreSQL
```

---

# 🔐 Authentication Flow

```mermaid
sequenceDiagram

participant User
participant Angular
participant SpringBoot
participant PostgreSQL

User->>Angular: Login

Angular->>SpringBoot: POST /api/auth/login

SpringBoot->>PostgreSQL: Validate Credentials

PostgreSQL-->>SpringBoot: User Information

SpringBoot-->>Angular: JWT Token

Angular->>Angular: Store Token

Angular->>SpringBoot: Authenticated Requests

SpringBoot-->>Angular: Protected Resources
```

---

# 🗄️ Database Overview

```mermaid
erDiagram

USER ||--o{ VEHICLE : owns
USER ||--o{ LICENSE : has
USER ||--o{ NOTIFICATION : receives

VEHICLE ||--o{ REGISTRATION : contains
VEHICLE ||--o{ INSPECTION : receives
VEHICLE ||--o{ FINE : receives
```

---

# 🛠️ Tech Stack

## Backend

- Java 21
- Spring Boot 3
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- PostgreSQL
- Flyway
- Maven
- Lombok

---

## Frontend

- Angular 20
- TypeScript
- RxJS
- Angular Router
- Angular Guards
- Angular Interceptors

---

## Database

- PostgreSQL
- Flyway Database Migration

---

## DevOps

- Docker
- Docker Compose

---

## Testing

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

---

# 📁 Project Structure

```
vehicle-registration-system/

│
├── backend/
│   ├── config/
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── exception/
│   ├── repository/
│   ├── service/
│   ├── resources/
│   └── test/
│
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   ├── core/
│   │   ├── features/
│   │   ├── shared/
│   │   └── environments/
│
├── docker/
│
├── docker-compose.yml
│
└── .gitignore
```

---

# 🌐 REST API

## Authentication

```
POST    /api/auth/register
POST    /api/auth/login
```

---

## Vehicles

```
GET     /api/vehicles
GET     /api/vehicles/{id}
POST    /api/vehicles
PUT     /api/vehicles/{id}
DELETE  /api/vehicles/{id}
```

---

## Licenses

```
GET     /api/licenses
GET     /api/licenses/{id}
POST    /api/licenses/issue
PUT     /api/licenses/renew
```

---

## Registrations

```
GET     /api/registrations
POST    /api/registrations
PUT     /api/registrations/renew
```

---

## Fines

```
GET     /api/fines
POST    /api/fines
PUT     /api/fines/pay
```

---

## Inspections

```
GET     /api/inspections
POST    /api/inspections
PUT     /api/inspections/complete
```

---

## Notifications

```
GET     /api/notifications
PUT     /api/notifications/read
```

---

# 🚀 Getting Started

## Clone Repository

```bash
git clone https://github.com/Basem-Emad/vehicle-registration-licensing-system.git

cd vehicle-registration-licensing-system
```

---

## Backend

```bash
cd backend

mvn clean install

mvn spring-boot:run
```

---

## Frontend

```bash
cd frontend

npm install

ng serve
```

---

# 🐳 Docker

```bash
docker-compose up --build
```

---

# 🧪 Running Tests

## Backend

```bash
mvn test
```

---

## Frontend

```bash
ng test
```

---

# 🔒 Security

- JWT Authentication
- Password Encryption
- Role-Based Authorization
- Request Validation
- Global Exception Handling
- Secure REST APIs

---

# 📈 Testing Coverage

- Unit Tests
- Integration Tests
- Service Layer Testing
- Controller Testing
- Authentication Testing
- Repository Testing

---

# 🎯 Future Improvements

- Email Verification
- Two-Factor Authentication
- Payment Gateway Integration
- SMS Notifications
- PDF License Generation
- Vehicle Image Upload
- Admin Dashboard Analytics
- Audit Logs
- Elasticsearch Integration
- CI/CD Pipeline
- Kubernetes Deployment

---

# 👨‍💻 Author

**Basem Emad**

Backend Developer | Java | Spring Boot | Angular

GitHub:
https://github.com/Basem-Emad

---

# 📄 License

This project is intended for educational and portfolio purposes.