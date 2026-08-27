# NeuroForge Nexus — Architecture Specification

## 1. System Overview

NeuroForge Nexus is structured around a **9-Layer Cloud-Native Microservices Architecture** designed to manage end-to-end SDLC processes in high-compliance, high-throughput enterprise environments.

---

## 2. The 9-Layer SDLC Architecture

```
+-----------------------------------------------------------------------+
| 1. PRESENTATION LAYER                                                 |
| React 19 / Angular 20, TypeScript, Tailwind CSS v4, Radix UI          |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 2. API GATEWAY                                                        |
| Spring Cloud Gateway, Keycloak, OAuth2, JWT Validation, Rate Limiter |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 3. BUSINESS SERVICES                                                  |
| User Service, Project Service, Sprint Service, CI/CD, Release, Report |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 4. CORE SERVICES                                                      |
| TaskService, PipelineService, TestService, DeploymentService          |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 5. DOMAIN LAYER                                                       |
| Java 21, Spring Boot 3.5, Spring Data JPA, Hibernate ORM, Bean Valid. |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 6. EVENT LAYER                                                        |
| Apache Kafka, Event Sourcing, Saga Orchestration, CQRS Event Bus       |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 7. DATA LAYER                                                         |
| PostgreSQL 16, Redis Cache, AWS S3 / Azure Blob Storage               |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 8. SECURITY LAYER                                                     |
| Keycloak IAM, JWT (HttpOnly Cookies), RBAC, Audit Logging             |
+-----------------------------------------------------------------------+
                                   |
+-----------------------------------------------------------------------+
| 9. INFRASTRUCTURE LAYER                                               |
| Docker, Kubernetes, AWS/Azure, Prometheus, Grafana, ELK Stack         |
+-----------------------------------------------------------------------+
```

### Layer Breakdown & Responsibilities

1. **Presentation Layer**: Built with **React 19** (and Angular 20 support), providing reactive UI routes for Sprint Planning, Kanban boards, CI/CD telemetry, and DevOps Observability dashboards.
2. **API Gateway Layer**: Routes incoming client requests, manages CORS policies, validates JWT cookies via **Spring Cloud Gateway / Spring Security**, and applies rate-limiting algorithms.
3. **Business Services**: High-level domain services managing lifecycle workflows (User Service, Project Service, Sprint Service, CI/CD Service, Release Service, Reporting Service).
4. **Core Services**: Low-level operational execution services (`TaskService`, `PipelineService`, `TestService`, `DeploymentService`).
5. **Domain Layer**: Strong domain models implemented using **Java 21** and **Spring Boot 3.5.5**, leveraging Spring Data JPA for object-relational mapping and validation contracts.
6. **Event Layer**: Asynchronous event backbone using **Apache Kafka** to stream SDLC state shifts (e.g., task state change, pipeline execution trigger, release deployment alert) using Event Sourcing and Saga pattern for distributed consistency.
7. **Data Layer**: Relational persistence powered by **PostgreSQL 16** with HikariCP connection pooling, supported by **Redis** for distributed caching and object stores for build artifacts.
8. **Security Layer**: Enterprise identity & access management powered by **Keycloak IAM** and **JWT in HttpOnly cookies**, enforcing Role-Based Access Control (RBAC) and immutable audit logging.
9. **Infrastructure Layer**: Cloud-native containerized platform running on **Kubernetes (EKS/AKS)**, monitored continuously via **Prometheus**, **Grafana**, and **ELK Stack**.

---

## 3. Core Domain Entities & Class Diagram

The core entities modeled in the domain layer include:

```
┌──────────────────┐       ┌──────────────────┐       ┌──────────────────┐
│       User       │       │     Project      │       │      Sprint      │
├──────────────────┤       ├──────────────────┤       ├──────────────────┤
│ userId: UUID     │───────│ projId: UUID     │───────│ sprintId: UUID   │
│ email: String    │       │ name: String     │       │ goal: String     │
│ role: Enum       │       │ status: Enum     │       │ dates: Range     │
│ team: String     │       └──────────────────┘       └────────┬─────────┘
└──────────────────┘                                           │
         │                                                     │
         │                 ┌──────────────────┐                │
         └────────────────>│       Task       │<───────────────┘
                           ├──────────────────┤
                           │ taskId: UUID     │
                           │ title: String    │
                           │ points: Int      │
                           │ status: Enum     │
                           └──────────────────┘
```

### Complete SDLC Domain Entity Map

| Entity | Primary Attributes | Key Relationships |
|---|---|---|
| **User** | `userId`, `email`, `role`, `team` | Belongs to Team; assigned to Tasks and Projects |
| **Project** | `projId`, `name`, `status`, `key` | Contains Sprints, Requirements, Repositories |
| **Sprint** | `sprintId`, `goal`, `startDate`, `endDate` | Belongs to Project; contains Tasks |
| **Task** | `taskId`, `title`, `points`, `status`, `assignee` | Belongs to Sprint and Project; linked to Commits |
| **Requirement**| `reqId`, `story`, `status`, `priority` | Associated with Project and Sprint backlog |
| **Repository** | `repoId`, `url`, `branch`, `provider` | Belongs to Project; triggers Pipelines |
| **Pipeline** | `pipeId`, `status`, `duration`, `commitHash` | Linked to Repository; generates TestCases & Deployments |
| **TestCase** | `testId`, `name`, `result`, `duration` | Created during Pipeline execution |
| **Release** | `relId`, `version`, `date`, `status` | Aggregates completed Pipelines and Sprints |
| **Deployment** | `depId`, `env`, `status`, `deployedAt` | Triggered by Release; monitored by Observability stack |

---

## 4. End-to-End SDLC Flow

```
Requirements ──► Sprint Planning ──► Development ──► CI/CD Pipeline ──► Testing ──► Release ──► Deployment Monitoring
```

1. **Requirements Gathering**: User stories recorded and assigned initial story points.
2. **Sprint Planning**: Tasks scheduled into active Sprints; velocity tracked dynamically.
3. **Development**: Feature code written and pushed to source control (GitHub/GitLab).
4. **CI/CD Pipeline**: Webhooks trigger automated container builds, lint checks, and sonar scans.
5. **Testing**: Automated unit, integration, and performance tests executed.
6. **Release Management**: Artifacts versioned, tagged, and staged for deployment approval.
7. **Deployment & Monitoring**: Rolling or Blue-Green deployments executed; live metrics streamed to Prometheus/Grafana with automated latency and anomaly alerts.

---

## 5. Security & Authentication Architecture

- **Token Storage**: JWT Access & Refresh Tokens are delivered via **HttpOnly, SameSite=Lax, Secure** cookies to mitigate Cross-Site Scripting (XSS).
- **Session Refresh**: Silent automatic refresh mechanism in the frontend client (`src/lib/api.js`) intercepts HTTP 401s and exchanges refresh tokens without interrupting user workflows.
- **RBAC Matrix**:
  - `ADMIN`: Full administrative control across users, teams, projects, pipelines, and settings.
  - `PROJECT_MANAGER`: Create/edit projects, manage sprint backlogs, assign teams.
  - `DEVELOPER`: View projects, update task statuses, trigger dev pipelines.
  - `TESTER`: Execute test suites, view test case results, flag defects.
  - `DEVOPS_ENGINEER`: Manage release configurations, deployment environments, and infrastructure health.
