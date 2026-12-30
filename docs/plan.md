# Accountable MVP Implementation Plan

## Summary

Implement the approved Accountable MVP on `feature/sales-pipeline-tracker`. The plan covers local startup, persistent Spring Reactive services, Liquibase migrations, Angular screens and Playwright verification.

## Technical Context

- Frontend: Angular 22, TypeScript, Vitest.
- Backend: one Java Spring Boot application, Spring Reactive, Maven, package-by-layer.
- Persistence: local relational database with Liquibase.
- Local execution: npm scripts and Docker Compose.
- Browser testing: Playwright Test.
- UI: desktop-first light mode using the Accountable brand.

## Constitution Check

- Local-first and offline: satisfied with local processes and persistent storage.
- Backend persistence: all mutations use JSON APIs and database migrations.
- Confirmation: deletion dialogs include linked-record impact.
- Atomic pipeline updates: backend transaction and position update.
- Derived metrics: dashboard endpoints aggregate persisted data.
- Isolated tests: dedicated test database.

## Applied Guidelines

- Accountable Brand: Instrument Sans, Instrument Serif, JetBrains Mono and approved colors.
- Angular: standalone components and reactive forms.
- Spring: reactive controllers and repositories, DTO validation.

## Implementation Steps

### Step 1.1: Cross-cutting repository setup

Create root npm scripts, Angular workspace, Spring Boot Maven service, Docker Compose and test configuration. Covers REQ-001, REQ-017, REQ-018.

### Step 2.1: Backend persistence foundation

Create Liquibase schema and domain repositories for organizations, contacts, deals and activities. Covers REQ-002, REQ-017.

### Step 2.2: Backend APIs

Implement JSON CRUD, search, sort, delete-impact, pipeline move/order, follow-up and dashboard endpoints. Covers REQ-002 through REQ-016.

### Step 3.1: Angular shell and record tables

Create navigation, layout, shared table component, organization/contact/deal forms and detail views. Covers REQ-002 through REQ-006.

### Step 3.2: Pipeline and dashboard

Create pipeline drag-and-drop board, totals, overdue markers, dashboard charts and follow-up actions. Covers REQ-007 through REQ-015.

### Step 3.3: Cross-cutting sample data and reset

Seed realistic records and create the reset command. Covers REQ-016.

### Step 4.1: Testing and browser verification

Add backend, frontend and Playwright tests, then run builds and browser workflows. Covers REQ-018.

## Tasks

- [ ] T001 [Plan:1.1] Create root `package.json` scripts and workspace structure.
- [ ] T002 [Plan:1.1] Scaffold Angular 22 application in `frontend/`.
- [ ] T003 [Plan:1.1] Create Spring Boot reactive Maven service in `backend/`.
- [ ] T004 [Plan:1.1] Add Docker Compose and isolated test configuration.
- [ ] T005 [Plan:2.1] Add Liquibase changelog for organizations, contacts, deals, activities and pipeline position.
- [ ] T006 [Plan:2.1] Implement backend persistence entities and repositories.
- [ ] T007 [Plan:2.2] Implement organization/contact/deal/activity CRUD APIs with validation.
- [ ] T008 [Plan:2.2] Implement search, sort and linked-record deletion impact.
- [ ] T009 [Plan:2.2] Implement pipeline move, probability and persistent ordering.
- [ ] T010 [Plan:2.2] Implement dashboard aggregate and follow-up endpoints.
- [ ] T011 [Plan:3.1] Create Angular shell, navigation and brand styles.
- [ ] T012 [Plan:3.1] Create organization list/detail/create/edit flows.
- [ ] T013 [Plan:3.1] Create contact list/filter/detail/create/edit flows.
- [ ] T014 [Plan:3.1] Create deal list/detail/create/edit flows.
- [ ] T015 [Plan:3.2] Create pipeline board with drag-and-drop and totals.
- [ ] T016 [Plan:3.2] Create dashboard charts, recent activity and follow-ups.
- [ ] T017 [Plan:3.3] Add realistic sample data and seed/reset support.
- [ ] T018 [Plan:4.1] Add Vitest, Spring and Playwright tests.
- [ ] T019 [Plan:4.1] Run builds and test suites and fix failures.
- [ ] T020 [Plan:4.1] Complete real-browser visual and console verification.

## Requirement Mapping

| REQ ID | Description | Plan Items | Implementation Evidence |
|--------|-------------|------------|------------------------|
| REQ-001 | One documented local command | P1.1 | root package scripts and Docker Compose |
| REQ-002 | Persistent CRUD | P2.1, P2.2, P3.1 | backend repositories/APIs and Angular forms |
| REQ-003 | Search and sorting | P2.2, P3.1 | list API parameters and shared table |
| REQ-004 | Delete confirmation | P2.2, P3.1 | delete dialogs and impact API |
| REQ-005 | Contact filters | P3.1 | contact status filter |
| REQ-006 | Detail views | P3.1 | organization, contact and deal detail components |
| REQ-007 | Pipeline drag and reorder | P2.2, P3.2 | reactive move API and drag board |
| REQ-008 | Stage probability | P2.2 | deal move service |
| REQ-009 | Add in pipeline column | P3.2 | pipeline create action |
| REQ-010 | Overdue deals | P3.2 | overdue card and list indicators |
| REQ-011 | Activity and follow-up CRUD | P2.2, P3.1 | activity APIs and forms |
| REQ-012 | Newest-first timelines | P2.2, P3.1 | timeline APIs and components |
| REQ-013 | Dashboard follow-ups | P2.2, P3.2 | follow-up endpoint and dashboard |
| REQ-014 | Mark follow-ups done | P2.2, P3.2 | done action and derived dashboard |
| REQ-015 | Derived dashboard metrics | P2.2, P3.2 | aggregate endpoint and charts |
| REQ-016 | Sample data and reset | P3.3 | seed/reset script |
| REQ-017 | Liquibase persistence | P1.1, P2.1 | Liquibase and database configuration |
| REQ-018 | Test coverage | P4.1 | Vitest, Spring tests and Playwright |
| REQ-019 | Brand rendering | P3.1, P3.2 | Accountable theme and components |
