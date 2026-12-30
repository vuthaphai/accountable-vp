# Architecture

## Repository Layout

```text
accountable-vp/
├── frontend/       # Angular application
├── backend/
│   ├── acc-bff-service/
│   ├── acc-auth-service/
│   ├── acc-data-adapter-service/
│   ├── acc-dashboard-service/
│   ├── acc-deal-service/
│   └── acc-organization-service/
├── e2e/            # Playwright browser tests
├── docs/           # Product, architecture and project documentation
├── scripts/        # Local development and data utilities
└── docker-compose.yml
```

Framework-specific folder conventions are documented in:

- [frontend/README.md](../frontend/README.md)
- [backend/README.md](../backend/README.md)

## Application Boundary

The Angular frontend communicates with `acc-bff-service` through JSON REST APIs. The browser does not access PostgreSQL or Liquibase directly.

```text
Browser
  -> Angular / Nginx
  -> acc-bff-service
      -> acc-auth-service
      -> acc-dashboard-service
      -> acc-deal-service
      -> acc-organization-service
  -> acc-data-adapter-service
  -> PostgreSQL
```

In Docker, Nginx serves the built Angular application and proxies `/api` requests to `acc-bff-service`.

## Backend Boundary

The backend contains six independent Spring Boot services:

- `acc-bff-service`: frontend-facing API and aggregation.
- `acc-auth-service`: authentication and authorization.
- `acc-data-adapter-service`: sole PostgreSQL, R2DBC and Liquibase owner.
- `acc-dashboard-service`: dashboard figures and summaries.
- `acc-deal-service`: deal and pipeline business rules.
- `acc-organization-service`: organization business rules.

Each service uses package-by-layer structure. Do not add package-by-feature folders inside a service.

## Data and Persistence

- PostgreSQL persists application data.
- Liquibase creates and updates the schema.
- `acc-data-adapter-service` uses Spring Data R2DBC and Liquibase for PostgreSQL.
- The frontend uses the API and never writes SQL or database files.
- Tests use isolated databases and must not change the user's data.

## Build and Runtime

- `npm run dev` starts the frontend and backend development processes.
- Docker Compose coordinates Angular, the six backend services and PostgreSQL.
- Angular's development server is used only during local frontend development.
- Nginx serves the compiled Angular files in Docker.

## Testing Boundary

- Vitest tests frontend components and state behavior.
- Spring tests cover controllers, services and persistence behavior.
- Playwright tests verify complete browser workflows.
