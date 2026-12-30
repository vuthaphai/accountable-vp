# Project Intent

## Summary

Accountable is a private, local-first sales CRM for one salesperson. The MVP replaces scattered spreadsheets, inboxes and personal notes with one application for organizations, contacts, deals, activities and follow-ups.

## Goals

- Provide a complete sales CRM MVP that runs locally on a laptop or desktop.
- Give one salesperson a dashboard overview of revenue, pipeline health, recent activity and follow-ups.
- Support organizations, contacts, deals and activities with persistent CRUD workflows.
- Provide a drag-and-drop pipeline that changes deal stages and preserves card order.
- Keep all changes in local persistent storage across browser refreshes and application restarts.
- Include realistic sample data and a documented reset command.
- Use Angular 22, one Spring Boot application with Spring Reactive, Liquibase, Docker, Vitest and Playwright.
- Ensure the MVP is usable end to end without internet access.

## Non-Goals

- Sign-in or user accounts.
- Multiple users, sharing or audit history of who changed records.
- Dark mode or mobile layouts.
- AI features.
- Email, calendar or phone integrations.
- Currencies other than US dollars.
- Custom fields or tags.
- Configurable pipeline stages.
- Import or export workflows.
- Reports beyond the dashboard.
- Multi-computer hosting or public deployment.

## Success Criteria

- A non-technical user can start the application with one documented command and open the dashboard with sample data.
- Organizations, contacts and deals can be searched, sorted, created, edited and deleted, with changes surviving refreshes and restarts.
- Every destructive action requires confirmation and explains the impact of linked records.
- Contact status filters work and detail pages show linked records.
- The pipeline supports stage changes, within-column ordering, cross-column ordering and immediate totals.
- Activities and stage changes appear in timelines newest first.
- Follow-ups appear on the dashboard until marked done.
- The dashboard and pipeline totals match the underlying persistent data.
- Unit and end-to-end test suites pass.
- A salesperson can complete representative workflows in a real browser with no console errors.
