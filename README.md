# Task Manager – Semester Project

![Java](https://img.shields.io/badge/Java-17+-E76F00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?logo=javascript&logoColor=black)

A web application for managing tasks, with its own Java REST API and an SQL database.

**Team:** 72591, 73179

## Features

- View, add, edit and delete tasks
- Mark tasks as completed / incomplete
- Priority (low, medium, high) and due date, overdue tasks are highlighted
- Search by text, filter by status and priority
- Statistics: total, completed, active and overdue tasks
- Input validation with clear error messages
- Persistent storage: PostgreSQL, or a local H2 file for development

## Architecture

```mermaid
flowchart LR
  UI["Browser<br/>HTML, CSS, JS"] -->|"JSON, /api/tasks"| C[TaskController]
  subgraph Spring Boot
    C --> S[TaskService] --> R[TaskRepository]
  end
  R -->|SQL| DB[("PostgreSQL / H2")]
```

| Layer | Responsibility |
|---|---|
| `TaskController` | HTTP endpoints and status codes |
| `TaskService` | Application logic |
| `TaskRepository` | Database access (Spring Data JPA) |
| `ApiExceptionHandler` | Converts errors to JSON |

## REST API

| Method | Path | Result |
|---|---|---|
| GET | `/api/tasks` | 200, all tasks |
| GET | `/api/tasks?search=exam&completed=false&priority=HIGH` | 200, filtered tasks (every parameter is optional) |
| GET | `/api/tasks/stats` | 200, `{"total": 5, "completed": 2, "active": 3, "overdue": 1}` |
| GET | `/api/tasks/{id}` | 200, or 404 |
| POST | `/api/tasks` | 201, or 400 |
| PUT | `/api/tasks/{id}` | 200, 400 or 404 |
| DELETE | `/api/tasks/{id}` | 204, or 404 |

```http
POST /api/tasks
Content-Type: application/json

{"title": "Learn Spring", "description": "Read docs", "completed": false, "priority": "HIGH", "dueDate": "2027-01-02"}
```

```json
{"id": 1, "title": "Learn Spring", "description": "Read docs", "completed": false, "priority": "HIGH", "dueDate": "2027-01-02"}
```

`priority` is `LOW`, `MEDIUM` (default) or `HIGH`; `dueDate` is optional.

Errors look like `{"message": "Title is required"}`.

## Run locally

Requires JDK 17 or newer, plus Maven (IntelliJ IDEA has it built in).

```bash
git clone https://github.com/vistula-team-project-72591/semester-project.git
cd semester-project
mvn spring-boot:run
```

Open http://localhost:8080. Data is saved in `data/`, no database setup needed.

### With PostgreSQL / Supabase

Set these environment variables before starting:

| Variable | Example |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `postgres` |
| `DB_URL` | `jdbc:postgresql://HOST:5432/postgres` |
| `DB_USER` | database user |
| `DB_PASSWORD` | database password (never commit it) |

The `project_tasks` table is created on first start.

## Tests

```bash
mvn test
```

10 API tests run the whole application against an in-memory database, so no setup is needed.

## Screenshots

**Task list with statistics**

![Task list with statistics](docs/screenshots/tasks.png)

**Filter by priority**

![Tasks filtered by high priority](docs/screenshots/filter.png)

**The same tasks in PostgreSQL (Supabase)**

![Table project_tasks in Supabase](docs/screenshots/postgres.png)

**API tests**

![All 10 tests passed](docs/screenshots/tests.png)

## Contributions

| Student ID | Contribution |
|---|---|
| 72591 | Spring Boot backend and REST API, database and PostgreSQL setup, priority and due date, review of PRs #3 and #4 |
| 73179 | Search and filters, statistics, review of PRs #1 and #2 |

All changes were made in feature branches and merged through [pull requests](https://github.com/vistula-team-project-72591/semester-project/pulls?q=is%3Apr).

An AI assistant (Claude) was used to write code and documentation. Both authors ran, tested and reviewed the result.
