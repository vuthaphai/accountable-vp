# Backend

## Services

The backend is organized as six service folders:

```text
backend/
├── acc-bff-service/
├── acc-auth-service/
├── acc-data-adapter-service/
├── acc-dashboard-service/
├── acc-deal-service/
└── acc-organization-service/
```

### `acc-bff-service`

Frontend-facing service. Aggregates and adapts responses for Angular.

```text
acc-bff-service/
└── src/main/java/com/accountable/bff/
    ├── controller/
    ├── service/
    ├── dto/
    ├── mapper/
    ├── exception/
    └── config/
```

### `acc-auth-service`

Authentication and authorization service.

```text
acc-auth-service/
└── src/main/java/com/accountable/auth/
    ├── controller/
    ├── service/
    ├── dto/
    ├── mapper/
    ├── exception/
    └── config/
```

### `acc-data-adapter-service`

The only database-facing service. It owns PostgreSQL credentials, R2DBC access and Liquibase migrations.

```text
acc-data-adapter-service/
└── src/main/java/com/accountable/adapter/
    ├── controller/
    ├── service/
    ├── repository/
    ├── entity/
    ├── dto/
    ├── mapper/
    ├── exception/
    └── config/
```

The adapter exposes business-oriented operations. It must not accept arbitrary SQL or expose unrestricted entity operations.

### `acc-dashboard-service`

Calculates dashboard figures, pipeline summaries and chart data.

```text
acc-dashboard-service/
└── src/main/java/com/accountable/dashboard/
    ├── controller/
    ├── service/
    ├── dto/
    ├── mapper/
    ├── exception/
    └── config/
```

### `acc-deal-service`

Owns deal and pipeline business rules.

```text
acc-deal-service/
└── src/main/java/com/accountable/deal/
    ├── controller/
    ├── service/
    ├── repository/
    ├── entity/
    ├── dto/
    ├── mapper/
    ├── exception/
    └── config/
```

### `acc-organization-service`

Owns organizations and organization-related behavior.

```text
acc-organization-service/
└── src/main/java/com/accountable/organization/
    ├── controller/
    ├── service/
    ├── repository/
    ├── entity/
    ├── dto/
    ├── mapper/
    ├── exception/
    └── config/
```

## Package-by-Layer Convention

Each service uses package-by-layer structure. It does not add package-by-feature folders inside the service.

Use `controller/`, `service/`, `repository/`, `entity/`, `dto/`, `mapper/`, `exception/` and `config/` consistently. Use `service/impl/` only when an implementation interface has a real integration or implementation boundary.

The service folders are service boundaries. The current monolithic Java implementation may remain in `backend/src/` until each service is scaffolded and migrated.

## Utilities and Error Handling

Place reusable utilities and application-wide concerns in `common/` when they are needed by a service:

```text
common/
├── util/
├── validation/
├── exception/
└── config/
```

Keep domain logic inside the appropriate service or package-by-layer service implementation. Avoid generic catch-all utility classes such as `Utils.java`.

Use domain exceptions for missing records or invalid business state. A global reactive exception handler converts them into consistent JSON responses with appropriate HTTP statuses. Do not expose exception stacks or internal database details to API clients.

Typical statuses:

- `400`: invalid input or invalid relationship.
- `404`: organization, contact or deal not found.
- `409`: conflicting state or operation.
- `500`: unexpected server failure.

## Persistence

- PostgreSQL is the system of record.
- `acc-data-adapter-service` owns PostgreSQL credentials.
- `acc-data-adapter-service` owns Liquibase migrations and R2DBC access.
- Domain services call business-oriented adapter APIs rather than SQL or R2DBC.
- Docker uses host PostgreSQL at `host.docker.internal:5432`.

## API Conventions

- Use JSON REST endpoints under `/api`.
- Validate all create and update requests.
- Return consistent HTTP status codes.
- Keep business rules in services, not controllers.
- Keep pipeline moves and ordering atomic.
- Return clear errors for missing records and invalid relationships.

## Development

```bash
mvn -f acc-bff-service/pom.xml spring-boot:run
```

Run each service with its own Maven project and port. Docker Compose should start the complete service set.

## Tests

Place Spring tests under each service and mirror its package-by-layer structure:

```text
acc-deal-service/
├── src/test/java/com/accountable/deal/
│   ├── controller/DealControllerTests.java
│   ├── service/DealServiceTests.java
│   └── repository/DealRepositoryTests.java
└── src/test/resources/application-test.properties
```

Test:

- Controller request and response behavior.
- Service rules for stage probabilities and pipeline moves.
- Liquibase migrations.
- Persistence behavior with an isolated database.

Test configuration belongs in `src/test/resources/application-test.properties`. Integration tests use an isolated PostgreSQL or test database and must not modify user data.
