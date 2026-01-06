# Quick Start Guide

## Prerequisites
- Docker and Docker Compose installed
- Ports 80, 3000, 8080, 9090 available

## Start Application

```bash
cd /home/Coder/prueba-empleabilidad
chmod +x start.sh stop.sh logs.sh
./start.sh
```

Wait ~30 seconds for all services to start.

## Access Points

- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin)

## Test the System

### 1. Register a User
Open http://localhost and register:
- Username: testuser
- Email: test@example.com
- Password: password123

### 2. Create a Project
- Enter project name: "My First Project"
- Click "Create Project"
- Notice status: DRAFT

### 3. Try to Activate (Will Fail)
- Click "Activate" on the project
- Error: "Cannot activate project without at least one active task"
- **✅ Business Rule 1 enforced**

### 4. Create a Task
- Click "View Tasks"
- Enter task title: "Implement login"
- Click "Add Task"

### 5. Activate Project (Will Succeed)
- Go back to projects
- Click "Activate"
- Success! Status changes to ACTIVE
- **✅ Business Rule 1 satisfied**

### 6. Complete Task
- View tasks
- Check the checkbox next to the task
- Task is marked complete
- **✅ Audit log and notification generated (check backend logs)**

### 7. Try to Complete Again (Will Fail)
- Try checking the same task again
- Error: "Task is already completed and cannot be modified"
- **✅ Business Rule 3 enforced**

## View Logs

```bash
./logs.sh          # All services
./logs.sh backend  # Backend only
```

Look for:
- `[AUDIT]` messages when activating projects/completing tasks
- `[NOTIFICATION]` messages

## Run Tests

```bash
cd /home/Coder/prueba-empleabilidad
mvn test
```

Expected: **Tests run: 10, Failures: 0, Errors: 0, Skipped: 0**

## API Testing with Swagger

1. Go to http://localhost:8080/swagger-ui.html
2. Click "Authorize" button (top right)
3. Register/Login to get JWT token
4. Paste token in format: `Bearer <your-token>`
5. Click "Authorize"
6. Now you can test all endpoints directly from Swagger

## Stop Application

```bash
./stop.sh
```

## Troubleshooting

**Port already in use?**
```bash
docker-compose down
sudo lsof -i :8080  # Check what's using the port
```

**Database connection failed?**
```bash
docker-compose logs mysql
# Wait for: "ready for connections"
```

**Frontend can't connect to backend?**
- Check backend is running: http://localhost:8080/actuator/health
- Check CORS configuration in application.yml

## Architecture Summary

```
Frontend (HTML/JS) → Backend (Spring Boot) → MySQL
                          ↓
                     Prometheus → Grafana
```

**Hexagonal Architecture**:
- Domain (pure business logic)
- Application (use cases)
- Infrastructure (adapters: REST, JPA, JWT)

## Key Files

- [pom.xml](file:///home/Coder/prueba-empleabilidad/pom.xml) - Dependencies
- [application.yml](file:///home/Coder/prueba-empleabilidad/src/main/resources/application.yml) - Configuration
- [docker-compose.yml](file:///home/Coder/prueba-empleabilidad/docker-compose.yml) - All services
- [README.md](file:///home/Coder/prueba-empleabilidad/README.md) - Full documentation
- [frontend/index.html](file:///home/Coder/prueba-empleabilidad/frontend/index.html) - Frontend app

## Business Rules Enforced

1. ✅ Project activation requires ≥1 active task
2. ✅ Only owner can modify (403 Forbidden)
3. ✅ Completed tasks cannot be modified
4. ✅ Soft delete only (logical deletion)
5. ✅ Audit + notification on activation/completion
