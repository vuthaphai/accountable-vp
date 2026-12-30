# acc-data-adapter-service

PostgreSQL and Liquibase Spring service.

Package base: `com.accountable.adapter`

Responsibilities:

- Own PostgreSQL credentials.
- Execute R2DBC database operations.
- Own Liquibase migrations.
- Expose business-oriented data operations to domain services.
- Reject arbitrary SQL and unrestricted entity operations.
