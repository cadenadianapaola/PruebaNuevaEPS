-- Test-only stub: requests-service tests run without auth-service, so a minimal
-- auth.usuarios table must exist before V1 (FK fk_solicitudes_usuario).
CREATE SCHEMA IF NOT EXISTS auth;

CREATE TABLE auth.usuarios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY
);
