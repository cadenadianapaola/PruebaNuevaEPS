package com.prueba.solicitudes.auth.domain.ports.outbound;

public interface PasswordHasherPort {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String passwordHash);
}
