# NeuroForge Nexus — Local & Containerized Setup Guide

This document provides step-by-step instructions to configure, run, and test the NeuroForge Enterprise SDLC Platform locally on your workstation or via Docker containers.

---

## 📋 Prerequisites & Tools

Ensure the following tools are installed on your workstation:

| Tool | Required Version | Purpose |
|---|---|---|
| **Java JDK** | Version 21 or higher | Backend JVM runtime |
| **Maven** | Version 3.9+ (or included `./mvnw`) | Backend build tool |
| **Node.js** or **Bun** | Node 18+ / Bun 1.1+ | Frontend runtime & package manager |
| **PostgreSQL** | Version 16+ | Relational Database |
| **Docker & Docker Compose** | Latest Desktop version | Container execution |

---

## 🚀 Environment Setup

### 1. Repository Setup

```bash
git clone <repository-url>
cd NeuroForge
```

### 2. Configure Environment Files

Create the root `.env` file as well as directory-specific `.env` files for local development:

```bash
# Copy root environment file
cp .env.example .env

# Copy Backend environment file
cp Backend/.env.example Backend/.env

# Copy Frontend environment file
cp Frontend/.env.example Frontend/.env
```

---

## 💻 Manual Development Workflow

### Step 1: PostgreSQL Setup

Create a local database named `neuroforge` in your PostgreSQL instance:

```sql
CREATE DATABASE neuroforge;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE neuroforge TO postgres;
```

### Step 2: Running the Spring Boot Backend

1. Navigate to the `Backend` folder:
   ```bash
   cd Backend
   ```
2. Verify environment configuration in `.env` (or pass variables via IDE):
   ```env
   DB_URL=jdbc:postgresql://localhost:5432/neuroforge
   DB_USERNAME=postgres
   DB_PASSWORD=postgres
   JWT_SECRET=super_secret_jwt_key_must_be_at_least_32_characters_long_for_hs256
   WEBAPP_ORIGIN=http://localhost:3000
   ```
3. Launch the Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Verify backend health:
   - API: `http://localhost:8080/actuator/health`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`

### Step 3: Running the React Frontend

1. Open a new terminal and navigate to the `Frontend` folder:
   ```bash
   cd Frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   # or
   bun install
   ```
3. Launch the Vite development server:
   ```bash
   npm run dev
   # or
   bun dev
   ```
4. Access the web dashboard at `http://localhost:3000`.

---

## 🐳 Docker Compose Orchestration (Recommended)

To run the complete platform stack (PostgreSQL + Backend + Frontend) using Docker:

### 1. Build and Launch Containers

From the root project directory:

```bash
docker-compose up -d --build
```

### 2. Verify Container Status

```bash
docker-compose ps
```

Expected output:
```
NAME                   STATUS                  PORTS
neuroforge-postgres   running (healthy)       0.0.0.0:5432->5432/tcp
neuroforge-backend    running (healthy)       0.0.0.0:8080->8080/tcp
neuroforge-frontend   running                 0.0.0.0:3000->3000/tcp
```

### 3. Stop Containers

```bash
docker-compose down
```

To remove database volumes and perform a clean reset:

```bash
docker-compose down -v
```

---

## 🔍 Troubleshooting & Verification

### Database Connection Failures
- Ensure PostgreSQL is running and listening on port `5432`.
- Verify credentials match `DB_USERNAME` and `DB_PASSWORD` in your `.env`.

### JWT Cookie Authentication Issues
- Ensure `JWT_COOKIE_SECURE=false` during HTTP local development.
- Verify browser permissions for HttpOnly cookies on `localhost`.

### Frontend Proxy Errors
- In development mode, Vite automatically proxies `/api` requests to `VITE_API_BASE_URL` (`http://localhost:8080`). Ensure the backend is active before navigating the frontend UI.
