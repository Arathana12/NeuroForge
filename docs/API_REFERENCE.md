# NeuroForge Nexus — REST API Reference

Base API Endpoint: `http://localhost:8080/api`  
Swagger UI Interactive Documentation: `http://localhost:8080/swagger-ui.html`

---

## 🔐 Authentication APIs (`/api/auth`)

Authentication relies on **JWT Tokens** stored in **HttpOnly, SameSite=Lax** cookies.

| Method | Endpoint | Request Body | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | `RegisterRequestDTO` | Register a new user account |
| `POST` | `/api/auth/login` | `LoginRequestDTO` | Authenticate credentials and receive JWT cookies |
| `POST` | `/api/auth/logout` | None | Invalidate refresh token and clear JWT cookies |
| `POST` | `/api/auth/refresh` | None (reads cookie) | Perform silent access token refresh |

### Register Payload Example (`POST /api/auth/register`)

```json
{
  "email": "developer@neuroforge.io",
  "password": "SecurePassword123!",
  "fullName": "Alex Mercer",
  "role": "DEVELOPER",
  "team": "Backend Core"
}
```

---

## 👤 User Management APIs (`/api/users`)

Requires authenticated session. Admin role required for update/delete of arbitrary users.

| Method | Endpoint | Query / Path Params | Description |
|---|---|---|---|
| `GET` | `/api/users/profile` | None | Retrieve currently authenticated user profile |
| `GET` | `/api/users` | `?page=0&size=20&search=alex` | List or search registered users |
| `POST` | `/api/users` | Body: `UserDTO` | Create a new user account (Admin) |
| `PUT` | `/api/users` | Body: `UserDTO` | Update currently logged in user profile |
| `PUT` | `/api/users?id={userId}` | `id` (UUID), Body: `UserDTO` | Update target user profile (Admin) |
| `DELETE`| `/api/users?id={userId}` | `id` (UUID) | Delete user account (Admin) |

---

## 📂 Project Management APIs (`/api/projects`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/projects` | List active projects with pagination |
| `GET` | `/api/projects/{id}` | Retrieve detailed project metadata by UUID |
| `POST` | `/api/projects` | Create a new project |
| `PUT` | `/api/projects/{id}` | Update existing project settings |
| `DELETE` | `/api/projects/{id}` | Archive/delete a project |

### Project Schema Example

```json
{
  "id": "c39a8f21-7b4d-4e92-91f8-2c3b4a5e6f7a",
  "name": "FinCore Nexus",
  "key": "FIN",
  "description": "Enterprise Core Payment Processing Service",
  "status": "ACTIVE",
  "teamCount": 12,
  "createdAt": "2026-06-01T10:00:00Z"
}
```

---

## 👥 Team Management APIs (`/api/teams`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/teams` | List all engineering teams |
| `GET` | `/api/teams/{id}` | Get team details and assigned members |
| `POST` | `/api/teams` | Create a new engineering team |
| `PUT` | `/api/teams/{id}` | Update team configuration |
| `DELETE` | `/api/teams/{id}` | Disband a team |

---

## 🏃 Sprint Management APIs (`/api/sprints`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/sprints` | List sprints filtered by project ID |
| `GET` | `/api/sprints/{id}` | Get sprint details, burndown metrics, and task list |
| `POST` | `/api/sprints` | Create and initialize a new agile sprint |
| `PUT` | `/api/sprints/{id}` | Update sprint dates, status, or goal |
| `DELETE` | `/api/sprints/{id}` | Delete a sprint record |

### Sprint Schema Example

```json
{
  "id": "e8d7c6b5-a493-210f-8e7d-6c5b4a3f2e1d",
  "projectId": "c39a8f21-7b4d-4e92-91f8-2c3b4a5e6f7a",
  "name": "Sprint 12",
  "goal": "Payment Service Migration",
  "startDate": "2026-08-15",
  "endDate": "2026-08-29",
  "velocity": 67,
  "totalPoints": 80,
  "status": "ACTIVE"
}
```

---

## 🚩 Milestone Management APIs (`/api/milestones`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/milestones` | List platform milestones |
| `GET` | `/api/milestones/{id}` | Get milestone details by ID |
| `POST` | `/api/milestones` | Create a project release milestone |
| `PUT` | `/api/milestones/{id}` | Update milestone target date or completion status |
| `DELETE` | `/api/milestones/{id}` | Remove a milestone |

---

## 🩺 System Actuator & Telemetry APIs (`/actuator`)

Spring Actuator endpoints for system health and telemetry monitoring:

| Method | Endpoint | Description | Access |
|---|---|---|---|
| `GET` | `/actuator/health` | Service liveness probe | Public |
| `GET` | `/actuator/info` | Application release information | Public |
| `GET` | `/actuator/metrics` | Spring metrics list | Admin / Monitoring |
| `GET` | `/actuator/prometheus` | Prometheus formatted scrape metrics | Monitoring |
