-- Equivalent to requests-service V1__crear_medicamentos_y_solicitudes.sql
-- Requires 01_auth_usuarios.sql (FK to auth.usuarios).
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
