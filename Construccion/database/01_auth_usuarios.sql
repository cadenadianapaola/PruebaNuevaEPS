-- Equivalent to auth-service V1__crear_usuarios.sql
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
