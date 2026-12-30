# acc-bff-service

Frontend-facing Spring service.

Package base: `com.accountable.bff`

Responsibilities:

- Expose the `/api` contract used by Angular.
- Aggregate calls to auth, dashboard, deal and organization services.
- Map service responses to frontend-friendly DTOs.
- Handle frontend authentication context and forwarding.
