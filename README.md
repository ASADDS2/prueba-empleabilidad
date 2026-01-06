# Project Management System

Sistema de Gestión de Proyectos y Tareas con Arquitectura Hexagonal

## Tecnologías

- **Backend**: Java 21, Spring Boot 3.5
- **Arquitectura**: Hexagonal (Ports & Adapters)
- **Base de Datos**: MySQL 8.0
- **Seguridad**: JWT (JSON Web Tokens)
- **Documentación**: Swagger/OpenAPI
- **Observabilidad**: Prometheus + Grafana
- **Testing**: JUnit 5 + Mockito
- **Frontend**: Angular
- **Containerización**: Docker + Docker Compose

## Características

### Reglas de Negocio
1. Un proyecto solo puede activarse si tiene al menos una tarea activa
2. Solo el propietario puede modificar un proyecto o sus tareas (403 Forbidden)
3. Una tarea completada no puede modificarse
4. Todas las eliminaciones son lógicas (soft delete)
5. La activación de proyectos y finalización de tareas generan auditoría y notificación

### API Endpoints

**Autenticación** (sin JWT)
- `POST /api/auth/register` - Registrar usuario
- `POST /api/auth/login` - Iniciar sesión

**Proyectos** (requiere JWT)
- `POST /api/projects` - Crear proyecto
- `GET /api/projects` - Listar proyectos
- `PATCH /api/projects/{id}/activate` - Activar proyecto

**Tareas** (requiere JWT)
- `POST /api/projects/{projectId}/tasks` - Crear tarea
- `GET /api/projects/{projectId}/tasks` - Listar tareas
- `PATCH /api/tasks/{id}/complete` - Completar tarea

## Inicio Rápido

### Con Docker (Recomendado)

```bash
# Dar permisos a los scripts
chmod +x start.sh stop.sh logs.sh

# Iniciar aplicación
./start.sh

# Ver logs
./logs.sh

# Detener aplicación
./stop.sh
```

### Sin Docker

```bash
# Ejecutar tests
./mvnw test

# Empaquetar aplicación
./mvnw package

# Ejecutar aplicación
./mvnw spring-boot:run
```

## Acceso a Servicios

- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Actuator**: http://localhost:8080/actuator
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (usuario: admin, contraseña: admin)

## Arquitectura Hexagonal

```
domain/                 # Lógica de negocio pura (sin dependencias de frameworks)
├── model/             # Modelos de dominio
├── ports/
│   ├── in/           # Casos de uso (interfaces)
│   └── out/          # Puertos de salida (repositorios, servicios)
└── exception/        # Excepciones de dominio

application/           # Implementación de casos de uso
└── usecases/         # Lógica de negocio

infrastructure/        # Adapters y detalles técnicos
├── adapters/         # Implementaciones de puertos de salida
├── config/           # Configuración de Spring
├── controllers/      # Controladores REST
├── entities/         # Entidades JPA
├── repositories/     # Repositorios Spring Data
├── services/         # Servicios de infraestructura (JWT)
├── filters/          # Filtros (autenticación)
└── web/
    ├── dto/         # DTOs de request/response
    └── advice/      # Manejo global de excepciones
```

## Tests

Se incluyen 5 tests unitarios obligatorios:

1. `ActivateProject_WithTasks_ShouldSucceed`
2. `ActivateProject_WithoutTasks_ShouldFail`
3. `ActivateProject_ByNonOwner_ShouldFail`
4. `CompleteTask_AlreadyCompleted_ShouldFail`
5. `CompleteTask_ShouldGenerateAuditAndNotification`

```bash
# Ejecutar tests
./mvnw test

# Ver reporte de cobertura
./mvnw jacoco:report
```

## Frontend Angular

El frontend se encuentra en la carpeta `frontend/` e incluye:

- Autenticación (login/register)
- Gestión de proyectos
- Gestión de tareas
- Interceptor JWT
- Guards de autenticación

## Variables de Entorno

```bash
DB_HOST=localhost
DB_PORT=3306
DB_NAME=mydb
DB_USER=root
DB_PASSWORD=Qwe.123*
JWT_SECRET=mySecretKeyForProjectManagement1234567890123456789012345678901234567890
CORS_ORIGINS=http://localhost:4200,http://localhost:3000
```

## Autor

Sistema desarrollado como prueba técnica de empleabilidad.
