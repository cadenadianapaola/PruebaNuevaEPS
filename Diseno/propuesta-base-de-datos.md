# Propuesta de Base de Datos

## Objetivo

Definir el esquema relacional (PostgreSQL 17) que soporta las historias de usuario del backlog ([Backlog_Historias_de_Usuario.xlsx](../Analisis/Backlog_Historias_de_Usuario.xlsx)). Cubre la historia **HU-08** y sirve de base para HU-01, HU-02, HU-04, HU-05, HU-06 y HU-07.

Entregables derivados de este documento:

- Migraciones Flyway por servicio (`src/main/resources/db/migration`).
- Script SQL consolidado en `/database` (requerido por la prueba).
- Diagrama entidad-relación (el de este documento, en Mermaid, exportable a imagen).

## Decisiones de diseño

| # | Decisión | Motivo |
|---|---|---|
| D1 | Una sola base de datos `appdb` con **dos schemas**: `auth` (dueño `auth-service`) y `requests` (dueño `requests-service`). | Cumple "tres tablas" de la prueba y mantiene la separación entre APIs: cada servicio migra y accede solo a su schema (ya configurado en `application.yml`). |
| D2 | `solicitudes.usuario_id` es una **FK física** a `auth.usuarios(id)` con `ON DELETE RESTRICT`. | Integridad y trazabilidad de auditoría: la base garantiza que cada solicitud pertenece a un usuario existente y que no se puede borrar un usuario con solicitudes. El id llega en el JWT (`sub`) y nunca en el cuerpo de la petición. Costo asumido: `requests-service` depende de que `auth-service` haya migrado antes (ver "Orden de migraciones"). |
| D3 | Claves primarias `BIGINT GENERATED ALWAYS AS IDENTITY`. | Simples, compactas y bien soportadas por JPA (`GenerationType.IDENTITY`). |
| D4 | Nombres de tablas y columnas en español, `snake_case` (como pide el PDF: usuarios, medicamentos, solicitudes). | Coherencia con el enunciado y con las HU. |
| D5 | `solicitudes.es_no_pos` guarda una **copia del tipo** del medicamento al crear la solicitud. | Permite un `CHECK` en base de datos que exige los datos NO POS (un CHECK no puede consultar otra tabla), conserva el histórico si el catálogo cambia y simplifica el listado (HU-07). El backend lo calcula desde `medicamentos.es_pos`; nunca lo envía el cliente. |
| D6 | Correo único **sin distinguir mayúsculas** mediante índice único sobre `lower(email)`. | Regla de HU-01. |
| D7 | Fechas en `TIMESTAMPTZ` (UTC). | Consistente con el `timestamp` ISO-8601 de las respuestas. |
| D8 | Valores permitidos de `rol` y `estado` con `CHECK` (no con tipos ENUM). | Más fácil de evolucionar con migraciones. |

## Modelo entidad-relación

```mermaid
erDiagram
    direction LR

    usuarios ||--o{ solicitudes : "registra"
    medicamentos ||--o{ solicitudes : "es solicitado en"

    usuarios {
        bigint id PK "identity"
        varchar(100) nombre "NOT NULL"
        varchar(150) email UK "único por lower(email)"
        varchar(100) password_hash "BCrypt"
        varchar(20) rol "USER"
        timestamptz creado_en "default now()"
    }

    medicamentos {
        bigint id PK "identity"
        varchar(150) nombre UK "NOT NULL"
        boolean es_pos "true=POS, false=NO POS"
        boolean activo "default true"
    }

    solicitudes {
        bigint id PK "identity"
        bigint usuario_id FK "-> usuarios.id (RESTRICT)"
        bigint medicamento_id FK "-> medicamentos.id"
        boolean es_no_pos "copia de not es_pos"
        varchar(50) numero_orden "obligatorio si NO POS"
        varchar(200) direccion "obligatorio si NO POS"
        varchar(15) telefono "obligatorio si NO POS"
        varchar(150) correo_electronico "obligatorio si NO POS"
        varchar(20) estado "RADICADA"
        timestamptz creado_en "default now()"
    }
```

Ambas relaciones son llaves foráneas reales. La de `usuarios` cruza de schema (`auth` → `requests`) y usa `ON DELETE RESTRICT`.

## Detalle de tablas

### `auth.usuarios` (HU-01, HU-02)

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | BIGINT | PK, identity | Identificador; viaja en el JWT como `sub`. |
| `nombre` | VARCHAR(100) | NOT NULL | Nombre del usuario. |
| `email` | VARCHAR(150) | NOT NULL, único por `lower(email)` | Identificador de acceso. |
| `password_hash` | VARCHAR(100) | NOT NULL | Hash BCrypt (60 caracteres); nunca texto plano. |
| `rol` | VARCHAR(20) | NOT NULL, default `USER`, CHECK | Único valor por ahora: `USER`. |
| `creado_en` | TIMESTAMPTZ | NOT NULL, default `now()` | Fecha de registro. |

### `requests.medicamentos` (HU-04)

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | BIGINT | PK, identity | |
| `nombre` | VARCHAR(150) | NOT NULL, único | Nombre y presentación. |
| `es_pos` | BOOLEAN | NOT NULL | `true` = POS; `false` = NO POS (exige datos adicionales). |
| `activo` | BOOLEAN | NOT NULL, default `true` | Solo los activos se listan y se pueden solicitar. |

### `requests.solicitudes` (HU-05, HU-06, HU-07)

| Columna | Tipo | Restricciones | Descripción |
|---|---|---|---|
| `id` | BIGINT | PK, identity | |
| `usuario_id` | BIGINT | NOT NULL, FK → `auth.usuarios(id)` `ON DELETE RESTRICT` | Propietario de la solicitud; se toma del JWT. |
| `medicamento_id` | BIGINT | NOT NULL, FK → `requests.medicamentos(id)` | |
| `es_no_pos` | BOOLEAN | NOT NULL | Copia del tipo del medicamento al crear (D5). |
| `numero_orden` | VARCHAR(50) | NULL | Obligatorio y no vacío si `es_no_pos`. |
| `direccion` | VARCHAR(200) | NULL | Obligatoria y no vacía si `es_no_pos`. |
| `telefono` | VARCHAR(15) | NULL | Obligatorio si `es_no_pos`; solo dígitos, 7 a 15. |
| `correo_electronico` | VARCHAR(150) | NULL | Obligatorio y no vacío si `es_no_pos`. |
| `estado` | VARCHAR(20) | NOT NULL, default `RADICADA`, CHECK | Único valor por ahora: `RADICADA`. |
| `creado_en` | TIMESTAMPTZ | NOT NULL, default `now()` | Fecha de creación; orden del listado. |

Índices:

- `uq_usuarios_email` (único) sobre `auth.usuarios (lower(email))`.
- `idx_solicitudes_usuario_creado` sobre `requests.solicitudes (usuario_id, creado_en DESC)`: soporta el listado paginado por usuario (HU-07).
- `idx_solicitudes_medicamento` sobre `requests.solicitudes (medicamento_id)`: soporta la FK.

## Script SQL propuesto

Se divide en tres migraciones Flyway. Cada servicio contiene solo las suyas.

### `auth-service` → `V1__crear_usuarios.sql`

```sql
CREATE TABLE auth.usuarios (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    rol            VARCHAR(20)  NOT NULL DEFAULT 'USER',
    creado_en      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('USER'))
);

CREATE UNIQUE INDEX uq_usuarios_email ON auth.usuarios (lower(email));
```

### `requests-service` → `V1__crear_medicamentos_y_solicitudes.sql`

```sql
CREATE TABLE requests.medicamentos (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre  VARCHAR(150) NOT NULL,
    es_pos  BOOLEAN      NOT NULL,
    activo  BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_medicamentos_nombre UNIQUE (nombre)
);

CREATE TABLE requests.solicitudes (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id          BIGINT       NOT NULL,
    medicamento_id      BIGINT       NOT NULL,
    es_no_pos           BOOLEAN      NOT NULL,
    numero_orden        VARCHAR(50),
    direccion           VARCHAR(200),
    telefono            VARCHAR(15),
    correo_electronico  VARCHAR(150),
    estado              VARCHAR(20)  NOT NULL DEFAULT 'RADICADA',
    creado_en           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_solicitudes_usuario
        FOREIGN KEY (usuario_id) REFERENCES auth.usuarios (id) ON DELETE RESTRICT,
    CONSTRAINT fk_solicitudes_medicamento
        FOREIGN KEY (medicamento_id) REFERENCES requests.medicamentos (id),
    CONSTRAINT ck_solicitudes_estado CHECK (estado IN ('RADICADA')),
    CONSTRAINT ck_solicitudes_datos_no_pos CHECK (
        NOT es_no_pos OR (
            btrim(coalesce(numero_orden, ''))       <> '' AND
            btrim(coalesce(direccion, ''))          <> '' AND
            btrim(coalesce(correo_electronico, '')) <> '' AND
            coalesce(telefono, '') ~ '^[0-9]{7,15}$'
        )
    )
);

CREATE INDEX idx_solicitudes_usuario_creado
    ON requests.solicitudes (usuario_id, creado_en DESC);
CREATE INDEX idx_solicitudes_medicamento
    ON requests.solicitudes (medicamento_id);
```

### `requests-service` → `V2__datos_semilla_medicamentos.sql`

```sql
INSERT INTO requests.medicamentos (nombre, es_pos) VALUES
    ('Acetaminofén 500 mg tabletas', TRUE),
    ('Ibuprofeno 400 mg tabletas', TRUE),
    ('Amoxicilina 500 mg cápsulas', TRUE),
    ('Losartán 50 mg tabletas', TRUE),
    ('Metformina 850 mg tabletas', TRUE),
    ('Omeprazol 20 mg cápsulas', TRUE),
    ('Adalimumab 40 mg/0.8 mL solución inyectable', FALSE),
    ('Rituximab 500 mg/50 mL solución inyectable', FALSE),
    ('Pembrolizumab 100 mg/4 mL solución inyectable', FALSE);
```

## Orden de migraciones y dependencia entre servicios

Al ser `fk_solicitudes_usuario` una FK entre schemas:

- `auth.usuarios` debe existir antes de que corra `requests-service` `V1`. En desarrollo y despliegue, **`auth-service` arranca (y migra) primero**; en el script consolidado ya se respeta el orden `01`, `02`, `03`.
- Las pruebas de integración de `requests-service` (Testcontainers) no tienen `auth-service`, por lo que incluyen una migración **solo de pruebas** que crea una tabla `auth.usuarios` mínima antes de `V1` (por ejemplo `src/test/resources/db/test-support/V0__stub_usuarios.sql`, agregada a `spring.flyway.locations` en el perfil de pruebas). No se incluye en el código de producción.
- No se borran usuarios; si algún día se requiere, primero se resuelven sus solicitudes (la FK lo impide).

## Trazabilidad con las historias de usuario

| HU | Tablas y columnas | Restricción que la respalda |
|---|---|---|
| HU-01 Registro | `auth.usuarios` (`nombre`, `email`, `password_hash`) | Índice único `uq_usuarios_email` → el backend responde `AUTH_EMAIL_ALREADY_REGISTERED` (409). |
| HU-02 Login | `auth.usuarios` (`email`, `password_hash`, `rol`, `id`) | Búsqueda por `lower(email)`; `id` y `rol` se incluyen en el JWT. |
| HU-04 Catálogo | `requests.medicamentos` (`id`, `nombre`, `es_pos`, `activo`) | Se listan solo `activo = true`. |
| HU-05 Solicitud POS | `requests.solicitudes` (`usuario_id`, `medicamento_id`, `es_no_pos = false`) | FK a medicamentos; si el medicamento no existe o está inactivo → `MEDICATION_NOT_FOUND`. |
| HU-06 Solicitud NO POS | `requests.solicitudes` (`numero_orden`, `direccion`, `telefono`, `correo_electronico`, `es_no_pos = true`) | `ck_solicitudes_datos_no_pos` como última línea de defensa; la validación funcional (`REQUEST_NON_POS_DATA_REQUIRED`, `VALIDATION_ERROR`) la hace `application`. |
| HU-07 Listado paginado | `requests.solicitudes` + `medicamentos` | `idx_solicitudes_usuario_creado`; consulta con `ORDER BY creado_en DESC` y `LIMIT/OFFSET` (Spring `Pageable`). |

Consulta de referencia del listado (HU-07):

```sql
SELECT s.id, m.nombre AS medicamento, s.es_no_pos, s.estado, s.creado_en
FROM requests.solicitudes s
JOIN requests.medicamentos m ON m.id = s.medicamento_id
WHERE s.usuario_id = :usuarioId
ORDER BY s.creado_en DESC
LIMIT :size OFFSET :page * :size;
```

## Convenciones para el código

- Las entidades JPA mapean estas tablas con `@Table(schema = ...)` o con `default_schema` ya configurado, y viven en `infrastructure.adapters.outbound.persistence.entity`.
- `ddl-auto=validate`: el esquema solo cambia mediante migraciones; las migraciones aplicadas no se editan (se crea una nueva versión).
- Los valores `RADICADA`, `USER` y los códigos de error se manejan como constantes en el código; no se interpretan textos del usuario.
- Las contraseñas solo se guardan como hash BCrypt.

## Entregables en el repositorio

```
database/
  01_auth_usuarios.sql              # = auth-service V1
  02_requests_medicamentos_solicitudes.sql   # = requests-service V1
  03_requests_seed_medicamentos.sql # = requests-service V2
docs/
  modelo-entidad-relacion.(png|md)  # exportado desde el diagrama de este documento
```

Los scripts de `/database` deben ejecutarse sobre una base vacía que ya tenga los schemas, por lo que se antepone:

```sql
CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS requests;
```

## Puntos a confirmar

1. **FK física** de `usuario_id` (D2), decidida por trazabilidad de auditoría. Implica el orden de migraciones descrito arriba.
2. **Columna `es_no_pos`** en `solicitudes` (D5): campo derivado que añadimos por integridad e histórico.
3. **Un solo estado** (`RADICADA`) porque no hay flujo de aprobación en el alcance.
4. **Datos semilla**: nombres de medicamentos de ejemplo (6 POS y 3 NO POS), ajustables.
5. **Formato de teléfono**: 7 a 15 dígitos, sin prefijos ni símbolos.
