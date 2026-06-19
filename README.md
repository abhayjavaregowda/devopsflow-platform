# DevOpsFlow

DevOpsFlow is an enterprise-style DevOps automation and release management platform built as a portfolio project for a Full Stack Java Developer (React.js) role. It gives engineering teams one workspace for projects, releases, deployment pipelines, execution history, incidents, tasks, and delivery analytics.

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=101828)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker&logoColor=white)

## Highlights

- JWT authentication with BCrypt password hashing and stateless Spring Security.
- Role-based authorization for `ADMIN`, `DEVELOPER`, `QA`, and `DEVOPS_MANAGER`.
- Searchable, paginated project and release APIs with validated DTOs.
- Five-stage delivery pipeline: `BUILD`, `TEST`, `SECURITY_SCAN`, `STAGING`, `PRODUCTION`.
- Mock deployment execution with immutable history, logs, commit SHA, timing, and outcome.
- Automatic incident creation when a deployment is simulated as failed.
- Team task board, incident workflow, admin user management, and mock repository health.
- Responsive React workspace with protected routes, reusable components, toast feedback, and Recharts analytics.
- Docker Compose environment and GitHub Actions quality pipeline.

## Folder Structure

```text
DevOpsFlow/
|-- backend/
|   |-- src/main/java/com/devopsflow/
|   |   |-- config/       # Security, OpenAPI, JPA auditing, seed data
|   |   |-- controller/   # REST API boundary
|   |   |-- dto/          # Validated request and response records
|   |   |-- entity/       # JPA domain model and enums
|   |   |-- exception/    # Typed errors and global handler
|   |   |-- mapper/       # Entity-to-DTO mapping
|   |   |-- repository/   # Spring Data repositories and filters
|   |   |-- security/     # JWT creation, parsing, and request filter
|   |   `-- service/      # Transactional business logic
|   |-- src/main/resources/application.yml
|   |-- src/test/         # Unit and MockMvc security tests
|   |-- mvnw / mvnw.cmd   # Pinned Maven 3.9.9 wrapper
|   |-- Dockerfile
|   `-- pom.xml
|-- frontend/
|   |-- src/
|   |   |-- api/          # Axios client and JWT interceptors
|   |   |-- components/   # Layout, modal, badges, loading/error states
|   |   |-- context/      # Authentication state
|   |   |-- hooks/        # Reusable API data hook
|   |   `-- pages/        # All product screens
|   |-- Dockerfile
|   |-- nginx.conf
|   `-- package.json
|-- .github/
|   |-- workflows/ci.yml
|   `-- dependabot.yml
|-- docs/screenshots/     # Portfolio screenshot guidance and images
|-- docker-compose.yml
|-- .env.example
|-- LICENSE
`-- README.md
```

## Architecture

```mermaid
flowchart LR
    U["React + Vite client"] -->|"JWT / JSON"| C["Spring REST controllers"]
    C --> S["Transactional services"]
    S --> R["Spring Data repositories"]
    R --> P[("PostgreSQL")]
    C --> D["DTO validation + mapping"]
    J["JWT security filter"] --> C
    S --> G["Mock GitHub / CI status"]
```

The backend never exposes JPA entities at the HTTP boundary. Controllers accept validated DTOs, services own business transactions, repositories handle persistence and filtering, and the mapper produces stable response contracts. The frontend keeps auth state in one context and attaches the JWT through Axios request interceptors.

### Domain Relationships

- A user owns projects and can be assigned to many projects.
- A project contains releases, team tasks, and incidents.
- Every release gets one pipeline when it is created.
- A pipeline has many deployment execution records.
- A failed deployment can have one linked incident.
- Tasks and incidents can be assigned to users.

## Quick Start with Docker

### Prerequisites

- Docker Desktop with Docker Compose v2
- Ports `3000`, `8080`, and `5432` available

From the repository root:

```powershell
docker compose up --build
```

Open:

- Web application: `http://localhost:3000`
- REST API: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- Health check: `http://localhost:8080/actuator/health`

Stop the stack with `docker compose down`. Use `docker compose down -v` only when you also want to delete local database data.

## Local Development

### Backend

Requirements: JDK 17 and PostgreSQL 14+. Maven 3.9.9 is supplied by the wrapper.

```powershell
createdb devopsflow
cd backend
.\mvnw.cmd spring-boot:run
```

The defaults in `application.yml` use:

```text
DB_URL=jdbc:postgresql://localhost:5432/devopsflow
DB_USERNAME=devopsflow
DB_PASSWORD=devopsflow
```

Override those values with environment variables for your machine. In real environments, always replace `JWT_SECRET` with a Base64-encoded secret of at least 256 bits.

### Frontend

Requirements: Node.js 20+ and npm 10+.

```bash
cd frontend
npm install
npm run dev
```

Vite runs at `http://localhost:5173` and calls `http://localhost:8080/api` by default. Override it with `VITE_API_URL`.

## Test Credentials

Seed data is created only when the user table is empty. Every seeded account uses password `Password123!`.

| Role | Email |
|---|---|
| Admin | `admin@devopsflow.io` |
| Developer | `developer@devopsflow.io` |
| QA | `qa@devopsflow.io` |
| DevOps Manager | `manager@devopsflow.io` |

Public registration always creates a `DEVELOPER` account. Only an existing Admin can assign `QA`, `DEVOPS_MANAGER`, or `ADMIN`. Admin safeguards prevent self-disable/self-demotion and preserve at least one active administrator.

## Authorization Model

- `ADMIN` can manage every resource and assign roles.
- `DEVOPS_MANAGER` can manage releases, pipelines, deployments, incidents, and tasks only for assigned projects.
- `QA` can update incidents and trigger testing/security scan stages only for assigned projects.
- `DEVELOPER` can update only tasks assigned to their own account.
- Releases with pipeline or deployment history return `409 Conflict` when deletion is attempted, preserving audit history.

## API Overview

All endpoints except authentication require `Authorization: Bearer <token>`.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` | Register and receive a JWT |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT |
| `GET/POST` | `/api/projects` | Search/list or create projects |
| `GET/PUT/DELETE` | `/api/projects/{id}` | Read, update, or delete a project |
| `PUT` | `/api/projects/{id}/members` | Replace project member assignments |
| `GET/POST` | `/api/releases` | Filter/list or create releases |
| `GET/PUT/DELETE` | `/api/releases/{id}` | Manage a release |
| `GET` | `/api/pipelines` | List release pipelines |
| `POST` | `/api/pipelines/{id}/trigger` | Run or fail a mock pipeline stage |
| `GET` | `/api/deployments` | Filter execution history |
| `GET/POST` | `/api/incidents` | Filter/list or report incidents |
| `PATCH` | `/api/incidents/{id}` | Change status, severity, owner, or resolution |
| `GET/POST` | `/api/tasks` | List or create team tasks |
| `PUT/DELETE` | `/api/tasks/{id}` | Update or delete a task |
| `GET` | `/api/users` | List users for assignments |
| `GET` | `/api/dashboard` | Retrieve cards, charts, and activity data |
| `GET` | `/api/integrations/projects/{id}/repository` | Get deterministic mock repository health |
| `GET` | `/api/admin/users` | List users (Admin only) |
| `PATCH` | `/api/admin/users/{id}/role` | Change a user role (Admin only) |
| `PATCH` | `/api/admin/users/{id}/enabled` | Enable or disable an account (Admin only) |

Pagination endpoints accept `page`, `size`, and `sort`. Project and release endpoints also support search and domain filters such as `active`, `projectId`, and `status`.

## Testing and Quality

Run backend unit, authorization, and MockMvc controller tests on Windows:

```powershell
cd backend
.\mvnw.cmd clean test
```

Run the frontend smoke test, lint, and production build:

```powershell
cd frontend
npm test
npm run lint
npm run build
```

JUnit 5, Mockito, Spring Security Test, and MockMvc cover registration safety, resource authorization failures, admin lockout guards, release history deletion conflicts, project ownership, pipeline creation, and incident resolution. Vitest and Testing Library provide the frontend registration smoke test. GitHub Actions runs every test and quality command, builds the Docker images, starts the Compose stack, and verifies both health endpoints.

## Screenshots

Portfolio screenshot naming, privacy, and sizing guidance is in [`docs/screenshots/README.md`](docs/screenshots/README.md). Add current application screenshots there before sharing the repository publicly.

## Production Notes

- Store database credentials and JWT keys in a managed secret store, not source control.
- Replace Hibernate `ddl-auto=update` with Flyway or Liquibase migrations before production rollout.
- Replace the synchronous mock pipeline with a queue-backed worker or external CI provider webhook.
- Add refresh-token rotation, token revocation, rate limiting, audit events, and centralized observability for an internet-facing deployment.
- Serve TLS at an ingress or load balancer and restrict Swagger in production.

## Resume Bullet Points

- Built an enterprise DevOps automation platform using Java 17, Spring Boot 3, React, PostgreSQL, and Docker, supporting project, release, deployment, incident, and task workflows.
- Designed a layered REST API with DTO validation, JPA relationships, pagination, dynamic filters, global exception handling, OpenAPI documentation, and role-based JWT security.
- Implemented five-stage mock deployment pipelines with execution history, automatic failure incident creation, repository health integration, and dashboard analytics using Recharts.
- Delivered a responsive Vite/Tailwind frontend with protected routing, Axios interceptors, reusable state components, role-aware navigation, and actionable toast feedback.
- Added JUnit/Mockito service tests, multi-stage Docker images, health-gated Docker Compose orchestration, and GitHub Actions CI for test, lint, build, and container validation.

## License

Licensed under the [MIT License](LICENSE).
