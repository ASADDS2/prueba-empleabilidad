# Project Management System

Project and Task Management System with Hexagonal Architecture.

## Technologies

- **Backend**: Java 21, Spring Boot 3.2.1
- **Architecture**: Hexagonal (Ports & Adapters)
- **Database**: MySQL 8.0
- **Security**: JWT (JSON Web Tokens)
- **Documentation**: Swagger/OpenAPI
- **Observability**: Prometheus + Grafana
- **Testing**: JUnit 5 + Mockito
- **Frontend**: Angular 19
- **Containerization**: Docker + Docker Compose

## Features

### Business Rules
1. A project can only be activated if it has at least one active task.
2. Only the owner can modify a project or its tasks (403 Forbidden).
3. A completed task cannot be modified.
4. All deletions are logical (soft delete).
5. Project activation and task completion generate audit logs and notifications.

### API Endpoints

**Authentication** (Public)
- `POST /api/auth/register` - Register user
- `POST /api/auth/login` - Login

**Projects** (Requires JWT)
- `POST /api/projects` - Create project
- `GET /api/projects` - List projects
- `PATCH /api/projects/{id}/activate` - Activate project

**Tasks** (Requires JWT)
- `POST /api/projects/{projectId}/tasks` - Create task
- `GET /api/projects/{projectId}/tasks` - List tasks
- `PATCH /api/tasks/{id}/complete` - Complete task

## Quick Start

### With Docker (Recommended)

```bash
# Give permissions to scripts
chmod +x start.sh stop.sh logs.sh

# Start application
./start.sh

# View logs
./logs.sh

# Stop application
./stop.sh
```

### Without Docker

```bash
# Run tests
./mvnw test

# Package application
./mvnw package

# Run application
./mvnw spring-boot:run
```

## Service Access

- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Actuator**: http://localhost:8080/actuator
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (user: admin, pass: admin)

## Hexagonal Architecture

```
domain/                 # Pure business logic (no framework dependencies)
├── model/             # Domain models
├── ports/
│   ├── in/           # Use cases (interfaces)
│   └── out/          # Output ports (repositories, services)
└── exception/        # Domain exceptions

application/           # Use case implementation
└── usecases/         # Business logic

infrastructure/        # Adapters and technical details
├── adapters/         # Output port implementations
├── config/           # Spring configuration
├── controllers/      # REST controllers
├── entities/         # JPA entities
├── repositories/     # Spring Data repositories
├── services/         # Infrastructure services (JWT)
├── filters/          # Filters (authentication)
└── web/
    ├── dto/         # Request/Response DTOs
    └── advice/      # Global exception handling
```

## Tests

Includes 5 mandatory unit tests:

1. `ActivateProject_WithTasks_ShouldSucceed`
2. `ActivateProject_WithoutTasks_ShouldFail`
3. `ActivateProject_ByNonOwner_ShouldFail`
4. `CompleteTask_AlreadyCompleted_ShouldFail`
5. `CompleteTask_ShouldGenerateAuditAndNotification`

```bash
# Run tests
./mvnw test

# View coverage report
./mvnw jacoco:report
```

## Angular Frontend

The frontend is located in the `frontend/` folder and includes:

- Authentication (login/register)
- Project management
- Task management
- JWT Interceptor
- Auth Guards

## Environment Variables

```bash
DB_HOST=localhost
DB_PORT=3307
DB_NAME=mydb
DB_USER=root
DB_PASSWORD=Qwe.123*
JWT_SECRET=mySecretKeyForProjectManagement1234567890123456789012345678901234567890
CORS_ORIGINS=http://localhost
```

## Author

System developed as a technical employability test.
