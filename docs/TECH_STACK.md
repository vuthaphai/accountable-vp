# Technology Stack

This project will use the following high-level technical stack:

1. Angular 22 for the frontend, using TypeScript, in `frontend/`.
2. Java and one Spring Boot application for the backend, using Spring Reactive, in `backend/`.
3. Liquibase for database schema migrations.
4. PostgreSQL 17 for persistent local data, with Docker Compose for the frontend and backend.
5. The backend uses a package-by-layer Spring application.

The frontend gets its data from the backend's JSON APIs. The Spring Boot application uses Docker for local containerized execution and deployment packaging.

Prefer popular, well-supported libraries to custom code. Do not hand-roll functionality when a mature library provides it.

Testing will cover:

1. Frontend unit tests using Vitest.
2. Backend unit and integration tests using the Spring ecosystem.
3. Browser end-to-end tests using Playwright Test in `e2e/`.

## Infrastructure

- Docker for local development and containerized services.
- PostgreSQL for persistent application data.
- Liquibase for versioned database changes across backend services.

## Testing

- Vitest for Angular unit tests.
- Spring testing support for backend unit and integration tests.
- Playwright Test for end-to-end browser tests.
