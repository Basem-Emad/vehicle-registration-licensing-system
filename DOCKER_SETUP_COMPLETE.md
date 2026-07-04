# Docker Setup - Complete Guide

## 🎯 What You Need to Do Now

Follow these steps exactly in order:

---

## Step 1: Copy Environment File

```bash
cp docker/.env.example docker/.env
```

**Or manually create `docker/.env`** with:
```
POSTGRES_DB=vrls_db
POSTGRES_USER=vrls_user
POSTGRES_PASSWORD=vrls_password
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/vrls_db
SPRING_DATASOURCE_USERNAME=vrls_user
SPRING_DATASOURCE_PASSWORD=vrls_password
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
APP_JWT_SECRET=your-secret-key-change-in-production-at-least-32-characters-long-vrls
```

---

## Step 2: Start Docker Services

```bash
# Make sure Docker Desktop is running!

# Start PostgreSQL only (for local backend development)
docker-compose up -d postgres

# OR start everything including backend
docker-compose up -d
```

**Verify it's running:**
```bash
docker-compose ps
```

You should see:
```
CONTAINER ID   IMAGE             STATUS
[...]          postgres:15       Up 2 minutes
```

---

## Step 3: Configure IntelliJ (Backend Development)

### 3.1 Open Backend Project
- File → Open
- Select: `vehicle-registration-system/backend`
- Click Open

### 3.2 Set Run Configuration

1. Click: `Run` → `Edit Configurations`
2. Click: `+` button → Select `Spring Boot`
3. Fill in:
   - **Name**: `Backend - Docker DB`
   - **Main class**: `com.vrls.VehicleRegistrationApplication`
   - **Working directory**: `$PROJECT_DIR$`
   - **Environment variables**: Copy & Paste:
   ```
   SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/vrls_db;SPRING_DATASOURCE_USERNAME=vrls_user;SPRING_DATASOURCE_PASSWORD=vrls_password;SPRING_PROFILES_ACTIVE=dev
   ```
4. Click: `Apply` → `OK`

### 3.3 Update application.yml

Edit: `backend/src/main/resources/application.yml`

Find and update:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/vrls_db
    username: vrls_user
    password: vrls_password
```

### 3.4 Run Backend

- Click green Run button (▶️)
- Or press: `Shift + F10`
- Wait for: "Started VehicleRegistrationApplication"

---

## Step 4: Configure WebStorm (Frontend Development)

### 4.1 Open Frontend Project
- File → Open
- Select: `vehicle-registration-system/frontend`
- Click Open

### 4.2 Install Dependencies

Open Terminal (Alt + F12) and run:
```bash
npm install
```

### 4.3 Update Backend URL

Edit: `frontend/src/environments/environment.ts`

Make sure it has:
```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

### 4.4 Run Frontend

In WebStorm Terminal:
```bash
npm start
```

Or click on `start` script in package.json

---

## Step 5: Verify Everything Works

### 5.1 Check Backend

Open browser → http://localhost:8080/api/swagger-ui.html

You should see Swagger UI with all endpoints

### 5.2 Check Frontend

Open browser → http://localhost:4200

You should see the application

### 5.3 Check Database

Open new Terminal and run:
```bash
docker exec -it vrls_postgres psql -U vrls_user -d vrls_db -c "SELECT 1"
```

You should see: `1`

---

## The Complete Workflow

### Morning Startup:

1. **Start Docker** (Terminal):
   ```bash
   docker-compose up -d postgres
   ```

2. **Open IntelliJ** → Click Run (Backend)

3. **Open WebStorm** → Run `npm start` (Frontend)

4. **Work**!

5. **Shutdown** (End of day - Terminal):
   ```bash
   docker-compose down
   ```

---

## Database Credentials

```
🔐 Host: localhost
🔐 Port: 5432
🔐 Database: vrls_db
🔐 Username: vrls_user
🔐 Password: vrls_password
```

---

## Troubleshooting

### ❌ "Cannot connect to database"
```bash
# Check if PostgreSQL is running
docker-compose ps

# If not, start it
docker-compose up -d postgres
```

### ❌ "Port 5432 already in use"
```bash
# Stop other PostgreSQL instances
docker-compose down
# or kill the process on port 5432
```

### ❌ "Port 8080 already in use"
```bash
# Change port in application.yml
server:
  port: 8081
```

### ❌ "Frontend cannot reach backend"
```bash
# Make sure backend is running
http://localhost:8080/api/swagger-ui.html

# Check environment.ts has correct URL
apiUrl: 'http://localhost:8080/api'
```

### ❌ Flyway Migration Failed
```bash
# Reset database
docker-compose down -v
docker-compose up -d postgres
```

---

## Useful Commands

```bash
# View logs
docker-compose logs -f postgres

# Access database
docker exec -it vrls_postgres psql -U vrls_user -d vrls_db

# Stop all services
docker-compose down

# Stop and remove volumes (RESET database)
docker-compose down -v

# Rebuild containers
docker-compose up -d --build
```

---

## ✅ Everything Ready!

You now have:
- ✅ PostgreSQL in Docker
- ✅ Backend in IntelliJ
- ✅ Frontend in WebStorm
- ✅ Everything connected
- ✅ Ready to develop!

**Happy Coding!** 🚀
