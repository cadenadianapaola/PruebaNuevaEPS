# Solicitudes de Medicamentos

Aplicación full stack basada en servicios: dos APIs REST independientes (autenticación y solicitudes), un frontend Angular y una base de datos PostgreSQL.

| Componente | Tecnología | Puerto |
|---|---|---|
| `frontend` | Angular 22, Bootstrap 5.3, NgRx, ngx-translate | 4200 |
| `backend/auth-service` | Java 21, Spring Boot 4.0, Maven | 8081 |
| `backend/requests-service` | Java 21, Spring Boot 4.0, Maven | 8082 |
| Base de datos | PostgreSQL 17 (Docker) | 5434 |

Lineamientos de diseño: `../Diseño` (backend, frontend y modelo de datos).

## Requisitos

- JDK 21 y Maven 3.9+ (o el wrapper `mvnw` de cada servicio)
- Node.js 22 LTS y npm
- Docker

## Instalación y ejecución

### 1. Base de datos

```bash
docker run -d --name postgres-dev --restart unless-stopped -p 5434:5432 \
  -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=appdb \
  -v pg_data:/var/lib/postgresql/data postgres:17
```

El esquema lo crea Flyway al arrancar cada servicio (schemas `auth` y `requests`). Alternativamente, el script consolidado está en [`database/`](database): ejecutar en orden `00_schemas.sql`, `01_auth_usuarios.sql`, `02_requests_medicamentos_solicitudes.sql` y `03_requests_seed_medicamentos.sql`.

### 2. Backends (arrancar `auth-service` primero)

La FK `solicitudes.usuario_id → auth.usuarios` exige que `auth-service` haya migrado antes que `requests-service`.

```bash
# Terminal 1
cd backend/auth-service
SPRING_PROFILES_ACTIVE=local mvn spring-boot:run

# Terminal 2
cd backend/requests-service
SPRING_PROFILES_ACTIVE=local mvn spring-boot:run
```

En PowerShell: `$env:SPRING_PROFILES_ACTIVE='local'; mvn spring-boot:run`.

El perfil `local` (`application-local.yml`) trae valores **solo de desarrollo**. Para otros entornos se configuran variables de entorno:

| Variable | Servicio | Descripción | Por defecto |
|---|---|---|---|
| `DB_URL` | ambos | URL JDBC | `jdbc:postgresql://localhost:5434/appdb` |
| `DB_USER` / `DB_PASSWORD` | ambos | Credenciales de la BD | `postgres` / (obligatoria) |
| `JWT_SECRET` | ambos | Secreto HS256 (mínimo 32 bytes); **debe ser el mismo en los dos** | (obligatoria) |
| `JWT_EXPIRATION_MINUTES` | auth | Vigencia del token | `60` |
| `CORS_ALLOWED_ORIGIN` | ambos | Origen permitido del frontend | `http://localhost:4200` |
| `SERVER_PORT` | ambos | Puerto HTTP | `8081` / `8082` |

### 3. Frontend

```bash
cd frontend
npm install
npm start          # http://localhost:4200
```

Las URLs de las APIs están en `frontend/src/environments`.

## Endpoints

Todos los errores responden con **códigos** (sin texto); el frontend los traduce con `public/assets/i18n/es.json`:

```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "code": "VALIDATION_ERROR",
  "path": "/auth/register", "details": [{ "field": "email", "code": "FIELD_INVALID_EMAIL" }] }
```

### auth-service (público)

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| POST | `/auth/register` | `{ nombre, email, password }` | `201 { id, nombre, email }` · `400` · `409 AUTH_EMAIL_ALREADY_REGISTERED` |
| POST | `/auth/login` | `{ email, password }` | `200 { token, tokenType, expiresIn }` · `400` · `401 AUTH_INVALID_CREDENTIALS` |

Contraseña: 8 a 72 caracteres con al menos una letra y un número. Se almacena con BCrypt.

### requests-service (requiere `Authorization: Bearer <token>`)

| Método | Ruta | Body / Query | Respuesta |
|---|---|---|---|
| GET | `/medicamentos` | — | `200 [{ id, nombre, esPos }]` |
| POST | `/solicitudes` | `{ medicamentoId, numeroOrden?, direccion?, telefono?, correoElectronico? }` | `201` solicitud · `400 REQUEST_NON_POS_DATA_REQUIRED` · `404 MEDICATION_NOT_FOUND` |
| GET | `/solicitudes` | `page` (0, base 0), `size` (10, máx. 50) | `200 { content, page, size, totalElements, totalPages }` |

Para medicamentos **NO POS** son obligatorios `numeroOrden`, `direccion`, `telefono` (7 a 15 dígitos) y `correoElectronico`. El listado devuelve solo las solicitudes del usuario autenticado, de la más reciente a la más antigua.

Códigos de autenticación comunes: `401 AUTH_TOKEN_MISSING | AUTH_TOKEN_INVALID | AUTH_TOKEN_EXPIRED`.

## Pruebas

```bash
cd backend/auth-service     && mvn test     # requiere Docker (Testcontainers)
cd backend/requests-service && mvn test
cd frontend && npm test -- --watch=false && npm run lint
```

## Estructura

```
backend/auth-service      arquitectura hexagonal (domain / application / infrastructure)
backend/requests-service  arquitectura hexagonal (domain / application / infrastructure)
frontend                  Angular feature-based (core / shared / features)
database                  scripts SQL consolidados
```
