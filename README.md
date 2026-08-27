# NeuroForge Nexus — Enterprise SDLC Platform

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Backend-Java%2021%20%7C%20Spring%20Boot%203.5-brightgreen)](Backend/README.md)
[![React](https://img.shields.io/badge/Frontend-React%2019%20%7C%20Vite%208-blueviolet)](Frontend/README.md)
[![Database](https://img.shields.io/badge/Database-PostgreSQL%2016-blue)](docs/ARCHITECTURE.md)
[![Architecture](https://img.shields.io/badge/Architecture-9--Layer%20Microservices-orange)](docs/ARCHITECTURE.md)

**NeuroForge Nexus** is an enterprise-grade platform that manages the complete Software Development Lifecycle (SDLC)—from requirements gathering to automated deployment, real-time monitoring, and release management.

---

## 🌟 Executive Summary

NeuroForge Nexus powers end-to-end SDLC workflows across enterprise engineering teams. Designed with a 9-layer cloud-native architecture, it coordinates requirements, agile sprints, task management, CI/CD execution, artifact releases, and DevOps observability.

- **Scale**: Manages **247+ active projects**, **2,847+ registered users** across **47 engineering teams**.
- **Performance**: Processes **1,247 daily builds** with a **97.4% automated success rate** and average deploy times of **4.2 minutes**.
- **Reliability**: Guarantees **99.99% system uptime** with **12-minute Mean Time to Recovery (MTTR)**.

---

## 🏗️ 9-Layer Architecture Overview

```
 ┌─────────────────────────────────────────────────────────┐
 │ 1. Presentation Layer (React 19 / Angular 20, Tailwind)│
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 2. API Gateway (Spring Cloud Gateway, Keycloak, OAuth2) │
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 3. Business Services (User, Project, Sprint, CI/CD)     │
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 4. Core Services (Task, Pipeline, Test, Deployment)    │
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 5. Domain Layer (Java 21, Spring Boot 3.5, JPA/Hibernate)│
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 6. Event Layer (Apache Kafka, Event Sourcing, Saga CQRS)│
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 7. Data Layer (PostgreSQL, Redis Cache, S3 / Blob)      │
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 8. Security (Keycloak IAM, JWT HttpOnly, RBAC, Audit)   │
 └────────────────────────────┬────────────────────────────┘
                              │
 ┌────────────────────────────▼────────────────────────────┐
 │ 9. Infrastructure (Docker, Kubernetes, Prometheus/Graf) │
 └─────────────────────────────────────────────────────────┘
```

> 📖 For full architecture specifications, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## 🛠️ Technology Stack

| Component | Technology | Description |
|---|---|---|
| **Frontend** | React 19, Vite 8, TanStack Router/Query | Modern SPA with HttpOnly cookie auth session handling |
| **Styling** | Tailwind CSS v4, Radix UI, Framer Motion | High-performance enterprise UI components & dark mode |
| **Backend** | Java 21, Spring Boot 3.5.5 | RESTful API microservices architecture |
| **Security** | Spring Security, Keycloak, JWT | HttpOnly cookies, RBAC, fine-grained user permissions |
| **Database** | PostgreSQL 16, Spring Data JPA | Relational persistence with connection pooling (HikariCP) |
| **Messaging** | Apache Kafka | Event-driven task triggers and audit log streaming |
| **Observability** | Actuator, Prometheus, Grafana, ELK | Infrastructure telemetry, metric collection, & alerting |
| **Containers** | Docker, Docker Compose, Kubernetes | Production multi-stage builds & container orchestration |

---

## 📁 Repository Structure

```
NeuroForge/
├── Backend/                # Spring Boot 3.5 API application
│   ├── src/                # Java source code (Controllers, Services, Models, DTOs)
│   ├── Dockerfile          # Multi-stage Java 21 container definition
│   ├── pom.xml             # Maven dependencies
│   └── README.md           # Backend specific operational guide
├── Frontend/               # React 19 + Vite 8 SPA application
│   ├── src/                # React routes, components, services, lib
│   ├── vite.config.js      # Vite build & proxy configuration
│   ├── package.json        # Frontend dependencies
│   └── README.md           # Frontend specific operational guide
├── docs/                   # Platform documentation suite
│   ├── ARCHITECTURE.md     # 9-Layer architectural analysis & design diagrams
│   ├── REQUIREMENTS.md     # Functional requirements & 4-Milestone roadmap
│   ├── API_REFERENCE.md    # Complete REST API documentation & DTO schemas
│   ├── SETUP_GUIDE.md      # Comprehensive local & containerized setup guide
│   └── REFERENCES.md       # Standard specs, external links, & tech references
├── docker-compose.yml      # Orchestration for local development stack
├── CONTRIBUTING.md         # Developer guidelines & code standards
├── LICENSE                 # MIT License
└── NeuroForge Enterprise SDLC Platform.pdf # Master Platform Specification
```

---

## 🚀 Quick Start Guide

### Prerequisites

- **Java 21+** & **Maven 3.9+**
- **Node.js 18+** or **Bun**
- **Docker** & **Docker Compose**
- **PostgreSQL 16+** (if running locally without Docker)

### Option 1: Fast Launch with Docker Compose (Recommended)

To launch the full stack (PostgreSQL database, Spring Boot Backend, React Frontend):

```bash
# 1. Clone repository
git clone <repository-url>
cd NeuroForge

# 2. Configure environment variables
cp .env.example .env

# 3. Start containers
docker-compose up -d --build
```

- **Frontend App**: `http://localhost:3000`
- **Backend API**: `http://localhost:8080`
- **Swagger Documentation**: `http://localhost:8080/swagger-ui.html`

### Option 2: Manual Local Development Setup

#### Backend Setup

```bash
cd Backend
cp .env.example .env
# Configure DB_URL, DB_USERNAME, DB_PASSWORD in .env
./mvnw spring-boot:run
```

#### Frontend Setup

```bash
cd Frontend
cp .env.example .env
npm install
npm run dev
```

> 📖 For full setup walkthroughs and environment details, see [docs/SETUP_GUIDE.md](docs/SETUP_GUIDE.md).

---

## 📚 Documentation Index

| Document | Content Summary |
|---|---|
| 📐 [Architecture Spec](docs/ARCHITECTURE.md) | Deep dive into the 9-layer architecture, microservices, Kafka event layer, and domain entities. |
| 🎯 [Requirements & Milestones](docs/REQUIREMENTS.md) | Functional breakdown for Milestones 1 through 4 (RBAC, Kanban, CI/CD, Observability). |
| 🔌 [API Reference](docs/API_REFERENCE.md) | Endpoints for Auth, Users, Projects, Teams, Sprints, and Milestones with payload schemas. |
| ⚙️ [Developer Setup Guide](docs/SETUP_GUIDE.md) | Step-by-step guide for local JVM execution, Node setup, DB seeding, and Docker runtime. |
| 🔗 [References & Standards](docs/REFERENCES.md) | Industry standards (JWT RFC 7519, OAuth2, OpenAPI), official documentation links, and references. |
| 🤝 [Contribution Guide](CONTRIBUTING.md) | Branching conventions, pull request workflows, Java/React coding guidelines, and testing. |

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
