# Docker Setup for Vehicle Registration & Licensing System

## Prerequisites

- Docker Desktop installed (https://www.docker.com/products/docker-desktop)
- Docker Desktop running
- Port 5432 (PostgreSQL) available
- Port 8080 (Backend) available
- Port 4200 (Frontend) available

## Quick Start

### Step 1: Copy Environment File
```bash
cp docker/.env.example docker/.env
```

### Step 2: Start Docker Services

#### Option A: Using Docker Compose (Recommended)
```bash
# Start all services (PostgreSQL + Backend)
docker-compose up -d

# Check logs
docker-compose logs -f

# Stop services
docker-compose down
```

#### Option B: Start Only PostgreSQL
```bash
# Start only PostgreSQL for local development
docker-compose up -d postgres

# Backend runs locally in IntelliJ
```

### Step 3: Verify Services

#### Check PostgreSQL
```bash
# Connect to PostgreSQL
psql -h localhost -U vrls_user -d vrls_db

# Or using Docker
docker exec -it vrls_postgres psql -U vrls_user -d vrls_db
```

#### Check Backend
```bash
# If running in Docker
curl http://localhost:8080/api/swagger-ui.html

# Check database connection
curl http://localhost:8080/api/actuator/health
```

## Configuration for IntelliJ

### Option 1: Local Backend + Docker PostgreSQL

#### Step 1: Configure Application in IntelliJ

1. **Open project in IntelliJ**
   - File → Open → Select `backend` folder

2. **Set up Run Configuration**
   - Run → Edit Configurations
   - Click `+` to add new configuration
   - Select `Spring Boot`
   - Name: `Backend - Local with Docker DB`
   - Main class: `com.vrls.VehicleRegistrationApplication`
   - Working directory: `$PROJECT_DIR$`
   - Environment variables:
   ```
   SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/vrls_db;
   SPRING_DATASOURCE_USERNAME=vrls_user;
   SPRING_DATASOURCE_PASSWORD=vrls_password;
   SPRING_PROFILES_ACTIVE=dev
   ```
   - Apply → OK

3. **Update application.yml**
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/vrls_db
       username: vrls_user
       password: vrls_password
   ```

4. **Start PostgreSQL in Docker**
   ```bash
   docker-compose up -d postgres
   ```

5. **Run Backend in IntelliJ**
   - Click Run button or press Shift+F10

#### Step 2: Verify Backend is Running

- Open browser: http://localhost:8080/api/swagger-ui.html
- Should see Swagger UI

### Option 2: Everything in Docker

#### Step 1: Start All Services
```bash
docker-compose up -d
```

#### Step 2: Check Backend Logs
```bash
docker-compose logs -f backend
```

#### Step 3: Access Backend
- http://localhost:8080/api/swagger-ui.html

## Configuration for WebStorm

### Frontend Development

#### Step 1: Open Frontend Project
- File → Open → Select `frontend` folder

#### Step 2: Install Dependencies
```bash
cd frontend
npm install
```

#### Step 3: Configure Backend URL

Edit `frontend/src/environments/environment.ts`:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

#### Step 4: Start Frontend

In WebStorm Terminal:
```bash
npm start
```

Or via npm script:
- Click on `start` script in package.json

#### Step 5: Access Frontend
- http://localhost:4200

## Database Credentials

```
Host: localhost
Port: 5432
Database: vrls_db
Username: vrls_user
Password: vrls_password
```

## Common Commands

### Docker
```bash
# Start services
docker-compose up -d

# Stop services
docker-compose down

# View logs
docker-compose logs -f

# Rebuild containers
docker-compose up -d --build

# Remove volumes (reset database)
docker-compose down -v

# Access PostgreSQL
docker exec -it vrls_postgres psql -U vrls_user -d vrls_db
```

### IntelliJ - Backend
```
Shift + F10 → Run
Shift + F9 → Debug
Ctrl + F5 → Rerun
```

### WebStorm - Frontend
```
Alt + Shift + F10 → Run
Alt + Shift + F9 → Debug
Ctrl + F5 → Rerun
```

## Troubleshooting

### PostgreSQL Connection Failed
```bash
# Check if PostgreSQL is running
docker-compose ps

# Restart PostgreSQL
docker-compose restart postgres

# Check logs
docker-compose logs postgres
```

### Port Already in Use

#### Port 5432 in use:
```bash
# Change port in docker-compose.yml
ports:
  - "5433:5432"  # Use 5433 instead

# Update connection string
Spring: jdbc:postgresql://localhost:5433/vrls_db
```

#### Port 8080 in use:
```bash
# Change in application.yml
server:
  port: 8081
```

#### Port 4200 in use:
```bash
ng serve --port 4201
```

### Backend Cannot Connect to Database

1. Verify PostgreSQL is running:
   ```bash
   docker-compose ps
   ```

2. Check credentials:
   ```bash
   docker-compose logs postgres
   ```

3. Test connection:
   ```bash
   docker exec -it vrls_postgres psql -U vrls_user -d vrls_db
   ```

### Flyway Migration Failed

```bash
# Reset database
docker-compose down -v
docker-compose up -d
```

## Development Workflow

### Day-to-Day Setup

1. **Start Services**
   ```bash
   docker-compose up -d postgres
   ```

2. **Open Projects**
   - IntelliJ: Open backend folder
   - WebStorm: Open frontend folder

3. **Run Backend**
   - IntelliJ: Click Run button
   - Or press Shift+F10

4. **Run Frontend**
   - WebStorm Terminal:
   ```bash
   npm start
   ```

5. **Access Applications**
   - Frontend: http://localhost:4200
   - Backend: http://localhost:8080/api
   - Swagger: http://localhost:8080/api/swagger-ui.html

6. **Stop Services**
   ```bash
   docker-compose down
   ```

## Additional Notes

- **Windows Users**: Use WSL 2 backend for Docker Desktop
- **Mac Users**: Ensure Docker Desktop has sufficient resources allocated
- **Linux Users**: May need to use `sudo` for docker commands
- **Volume Persistence**: PostgreSQL data persists in `postgres_data` volume
- **Network**: Backend and PostgreSQL communicate via Docker bridge network

## Next Steps

1. Run the system
2. Test APIs via Swagger
3. Create sample data
4. Begin frontend development
