# Backend

## Package-by-Layer Structure

The backend uses package-by-layer structure:

```text
src/main/java/com/accountable/backend/
├── controller/
├── service/
│   └── impl/
├── repository/
├── entity/
├── dto/
├── mapper/
├── exception/
├── config/
└── AccountableApplication.java
```

Use service interfaces and `impl/` only when a real implementation boundary or multiple implementations requires them. Keep one simple service implementation when no alternative is needed.

Example:

```text
controller/DealController.java
service/DealService.java
service/impl/DealServiceImpl.java
repository/DealRepository.java
entity/DealEntity.java
dto/DealRequest.java
dto/DealResponse.java
mapper/DealMapper.java
```

## Utilities and Error Handling

Place reusable utilities and application-wide concerns in `common/`:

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
- Liquibase owns schema creation and changes.
- Changelogs are in `src/main/resources/db/changelog/`.
- Spring Data R2DBC provides reactive database access.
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
mvn spring-boot:run
```

The backend listens on port `8080`.

## Tests

Place Spring tests under `src/test/java/com/accountable/backend/` and mirror the package-by-layer structure:

```text
src/test/java/com/accountable/backend/
├── controller/DealControllerTests.java
├── service/DealServiceTests.java
├── repository/DealRepositoryTests.java
└── src/test/resources/application-test.properties
```

Test:

- Controller request and response behavior.
- Service rules for stage probabilities and pipeline moves.
- Liquibase migrations.
- Persistence behavior with an isolated database.

Test configuration belongs in `src/test/resources/application-test.properties`. Integration tests use an isolated PostgreSQL or test database and must not modify user data.
