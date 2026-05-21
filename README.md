# Library Management System

Production-style mini library module with a Spring Boot/MySQL backend and Angular/Bootstrap frontend.

## Structure

- `backend` - Spring Boot REST API, JPA entities, Flyway migrations, OpenAPI docs.
- `frontend` - Angular app with Bootstrap UI, routing, reactive forms, and API services.

## Backend

```bash
cd backend
mvn spring-boot:run
```

Default dev database settings are in `backend/src/main/resources/application-dev.yml`.

OpenAPI UI: `http://localhost:8080/api/swagger-ui.html`

## Frontend

```bash
cd frontend
npm install
npm start
```

Angular dev server: `http://localhost:4200`

## Assumptions

- Authentication is intentionally omitted because the assignment allows simple member handling.
- Books use soft delete through `deleted = true`.
- `availableCopies` is guarded so it cannot exceed `totalCopies` or drop below zero.
- A transaction is overdue when not returned and `dueDate` is before the current date.
