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

## Demo users

The backend uses HTTP Basic authentication for the practical assignment:

- `admin` / `admin123` - ADMIN
- `librarian` / `lib123` - LIBRARIAN
- `user` / `user123` - USER

Admins and librarians can manage books, members, and circulation. Users can view records. Audit logs are admin-only.

## Bonus features included

- Role-based access with Spring Security and Angular login/logout.
- Pagination and sorting for books, members, history, and audit logs.
- Overdue fine calculation at 5.00 per overdue day.
- Audit log table for book, member, issue, and return actions.
- Basic in-memory caching for book search/detail reads.
- Actuator health endpoint for basic observability.

## Assumptions

- Books use soft delete through `deleted = true`.
- `availableCopies` is guarded so it cannot exceed `totalCopies` or drop below zero.
- A transaction is overdue when not returned and `dueDate` is before the current date.

## Tech Stack

### Backend
- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL
- Flyway
- Swagger / OpenAPI

### Frontend
- Angular
- TypeScript
- Bootstrap
- RxJS

## Features

- Book CRUD management
- Member management
- Book issue/return workflow
- Transaction history tracking
- Role-based authorization
- Audit logging
- Search, pagination, and sorting
- Global exception handling
- Responsive Angular UI