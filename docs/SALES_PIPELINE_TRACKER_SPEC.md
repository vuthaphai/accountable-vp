# Accountable MVP: Sales Pipeline Tracker Specification

## 1. Scope

Build the Accountable MVP for one local user. The implementation must cover the Dashboard, Organizations, Contacts, Deals and Pipeline sections described in `docs/intent.md`.

The result must run locally without internet access. One command starts the frontend and backend. A separate documented command resets the application data to its sample dataset.

## 2. Repository Layout

- `frontend/`: Angular 22 application.
- `backend/`: six Java Spring Boot reactive services organized by package-by-layer.
- `e2e/`: Playwright Test browser tests.
- `package.json` at the repository root: development, test and seed commands.
- `docs/`: project intent, architecture decisions, status and brand guidance.

The frontend and backend boundaries are separate. The backend consists of `acc-bff-service`, `acc-auth-service`, `acc-data-adapter-service`, `acc-dashboard-service`, `acc-deal-service` and `acc-organization-service`.

## 3. Technology

Follow `docs/TECH_STACK.md`:

- Angular 22 and TypeScript for the frontend.
- Vitest for frontend unit tests.
- Six Spring Boot services with Spring Reactive for the backend.
- Liquibase for schema migrations.
- Docker for local containerized execution.
- Playwright Test for end-to-end tests.
- A local persistent database.

Prefer established libraries for tables, charts, drag-and-drop and API communication. Do not implement custom facilities when a mature dependency is available.

## 4. Domain Model

### Organization

- `id`
- `name`
- `website`
- `industry`
- `notes`
- Many contacts
- Many deals

### Contact

- `id`
- `name`
- `email`
- `phone`
- `jobTitle`
- `organizationId`
- `status`: `lead`, `qualified` or `customer`
- Many activities

### Deal

- `id`
- `name`
- `organizationId`
- `mainContactId`
- `stage`: `New`, `Qualified`, `Proposal`, `Negotiation`, `Won` or `Lost`
- `valueUsd`
- `probability`
- `expectedCloseDate`
- `actualCloseDate`
- `pipelinePosition`

Each stage has a default probability: New 10%, Qualified 25%, Proposal 50%, Negotiation 75%, Won 100% and Lost 0%. Moving a deal changes its probability to the destination stage default. A manual probability is preserved until the stage changes.

### Activity

- `id`
- `type`: `note`, `call` or `email`
- `contactId` or `dealId`, as applicable
- `description`
- `occurredAt`
- `followUpDate`
- `done`

Stage changes are system-generated timeline entries. They are not editable activities.

## 5. Navigation and Pages

### Global

- Desktop-first light-mode layout.
- Persistent left or top navigation between Dashboard, Organizations, Contacts, Deals and Pipeline.
- Clear loading, empty, validation and error states.
- Consistent record actions and confirmation dialogs.

### Dashboard

- Month-by-month won deals and won revenue.
- Open pipeline value and expected revenue.
- Sales funnel by stage.
- Recent activity timeline.
- Upcoming and overdue follow-ups.
- Mark-follow-up-done action.
- Line chart, bar chart and pipeline visual.

Dashboard figures must update immediately after data changes.

### Organizations

- Searchable, sortable table.
- Create, edit and delete actions.
- Organization detail view with linked contacts and deals.

### Contacts

- Searchable, sortable table.
- Status filter for lead, qualified and customer.
- Create, edit and delete actions.
- Contact detail view with organization and newest-first activity timeline.

### Deals

- Searchable, sortable table.
- Stage, value, probability and close date visible.
- Overdue open deals visually distinguished.
- Create, edit and delete actions.
- Deal detail view with organization, main contact and newest-first timeline.

### Pipeline

- One column for each stage.
- Card values show deal name, organization, value and expected revenue.
- Open deal cards overdue after their expected close date are visually distinct.
- Dragging between columns changes stage and probability.
- Dragging within or between columns updates persistent card order.
- Dropping at a location persists that exact position.
- New deals can be created in a chosen column.
- Board and column totals update immediately.

## 6. Shared Table and CRUD Behavior

Every record table provides:

- Search.
- Column sorting.
- Add action.
- Edit action on every row.
- Delete action on every row.
- Empty and no-search-results states.

Delete confirmation must explain linked records that will be deleted or detached:

- Deleting an organization affects its contacts and deals.
- Deleting a contact affects activities linked to it.
- Deleting a deal affects activities and stage-history entries linked to it.

The application must prevent invalid organization, contact or stage assignments and return actionable validation errors.

## 7. Activities and Follow-ups

An activity can be logged from a contact or deal. The form includes type, description, occurred time and optional follow-up date.

Activity timelines are newest first and include:

- Notes, calls and emails.
- Manually changed activities.
- Stage-change timeline entries.

Editing or deleting an activity changes it in place and updates linked timelines and dashboard follow-ups.

A follow-up appears on the dashboard until its `done` value is true. Overdue follow-ups are distinguished from upcoming follow-ups.

## 8. API Requirements

Expose JSON REST APIs for organizations, contacts, deals, activities and dashboard aggregates. The backend must validate required fields and relationships.

Minimum operations:

- List, search and sort.
- Get detail.
- Create.
- Update.
- Delete.
- Reorder or move a deal.
- Mark a follow-up done.
- Retrieve dashboard data.

Pipeline moves and pipeline ordering must be atomic enough to prevent a partial stage/order update.

## 9. Persistence and Sample Data

Use Liquibase migrations for schema initialization and updates.

The application must:

- Persist all CRUD, activity and pipeline changes.
- Preserve changes after browser refresh and application restart.
- Start with realistic sample data on an empty database.
- Reset to sample data with one documented command.
- Run frontend, backend and test databases independently so tests do not mutate user data.

Sample data must include:

- Organizations across several industries.
- Contacts with lead, qualified and customer statuses.
- Deals in every stage.
- Won and lost deals across past months.
- Deals closing in coming months.
- Late open deals.
- Activities with upcoming and overdue follow-ups.

## 10. Commands

Use npm scripts at the repository root:

- `npm run dev`: start backend and frontend together.
- `npm test`: run all unit and end-to-end tests.
- `npm run seed`: reset the database to sample data.

The exact backend and Docker commands may be wrapped by package scripts. The scripts must work on Mac, Linux and Windows.

## 11. Testing

### Frontend

- Vitest unit tests for components and state/aggregate behavior.
- Test sorting, filtering, validation and pipeline calculations where practical.

### Backend

- Spring test support for controllers, services, persistence and migrations.
- Test stage-probability rules, pipeline ordering, cascading deletion behavior and dashboard aggregates.

### End-to-End

- Playwright Test in `e2e/`.
- Start the application itself.
- Use a dedicated test database.
- Cover representative workflows for every section and major action.

Required browser checks include:

- Dashboard loads with sample data.
- Organizations, contacts and deals can be searched, sorted, added, edited and deleted.
- Contact status filters work.
- A deal can move to a different pipeline stage.
- A deal can be reordered within a column and after restart.
- New deals can be created in a chosen stage.
- Activities and follow-ups appear in timelines and dashboard views.
- Marking a follow-up done removes it from active dashboard work.
- Deleted records require confirmation and show linked-record impact.
- No browser console errors occur.

## 12. Acceptance Criteria

The MVP is complete only when:

1. A non-technical user can start it locally with one command.
2. Every five sections is implemented and visually consistent.
3. All CRUD and search/sort workflows persist.
4. Delete confirmations describe linked-record impact.
5. Pipeline stage, probability and card position persist correctly.
6. Dashboard totals and charts match the database.
7. Activities, stage changes and follow-ups appear in timelines and dashboard views.
8. Unit and end-to-end suites pass.
9. A real-browser review confirms every major workflow and screen without console errors.
10. The seed command restores the complete sample dataset.

## 13. Requirements

- **REQ-001**: Run locally with one documented development command.
- **REQ-002**: Provide persistent organizations, contacts and deals CRUD.
- **REQ-003**: Provide search and sortable record tables.
- **REQ-004**: Require confirmation and show linked-record impact before deletion.
- **REQ-005**: Filter contacts by lead, qualified and customer status.
- **REQ-006**: Display organization, contact and deal detail views with linked records.
- **REQ-007**: Drag deals between pipeline stages and reorder cards persistently.
- **REQ-008**: Update stage probabilities while preserving manual values until stage changes.
- **REQ-009**: Create deals directly in a pipeline column.
- **REQ-010**: Highlight overdue open deals.
- **REQ-011**: Record, edit and delete contact/deal activities and follow-ups.
- **REQ-012**: Show newest-first activity timelines and stage-change entries.
- **REQ-013**: Show upcoming and overdue follow-ups on the dashboard.
- **REQ-014**: Mark follow-ups done and update dashboard totals.
- **REQ-015**: Calculate dashboard revenue, funnel and recent activity from persisted data.
- **REQ-016**: Seed realistic sample data and provide a reset command.
- **REQ-017**: Use Liquibase migrations and a persistent local database.
- **REQ-018**: Provide Vitest, Spring and Playwright test coverage.
- **REQ-019**: Render every screen in Accountable's light-mode brand.
