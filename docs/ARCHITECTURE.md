# Architecture

## Repository Layout

```text
accountable-vp/
├── frontend/       # Angular application
├── backend/        # Spring Boot reactive application
├── e2e/            # Playwright browser tests
├── docs/           # Product, architecture and project documentation
├── scripts/        # Local development and data utilities
└── docker-compose.yml
```

Framework-specific folder conventions are documented in:

- [frontend/README.md](../frontend/README.md)
- [backend/README.md](../backend/README.md)

## Application Boundary

The Angular frontend communicates with the Spring backend through JSON REST APIs. The browser does not access PostgreSQL or Liquibase directly.

```text
Browser
  -> Angular / Nginx
  -> Spring WebFlux API
  -> R2DBC
  -> PostgreSQL
```

In Docker, Nginx serves the built Angular application and proxies `/api` requests to the Spring backend.

## Backend Boundary

The backend starts as one deployable Spring Boot application organized by package-by-layer:

- `controller/`: REST endpoints and HTTP mapping.
- `service/` and `service/impl/`: business rules and implementations.
- `repository/`: R2DBC persistence.
- `entity/`: database records.
- `dto/`: API requests and responses.
- `mapper/`: entity/DTO conversion.
- `exception/` and `config/`: cross-cutting concerns.

Do not split package-by-feature folders inside the backend.

## Data and Persistence

- PostgreSQL persists application data.
- Liquibase creates and updates the schema.
- The Spring backend uses Spring Data R2DBC and Liquibase for PostgreSQL.
- The frontend uses the API and never writes SQL or database files.
- Tests use isolated databases and must not change the user's data.

## Build and Runtime

- `npm run dev` starts the frontend and backend development processes.
- Docker Compose coordinates Angular, the backend and PostgreSQL.
- Angular's development server is used only during local frontend development.
- Nginx serves the compiled Angular files in Docker.

## Testing Boundary

- Vitest tests frontend components and state behavior.
- Spring tests cover controllers, services and persistence behavior.
- Playwright tests verify complete browser workflows.
