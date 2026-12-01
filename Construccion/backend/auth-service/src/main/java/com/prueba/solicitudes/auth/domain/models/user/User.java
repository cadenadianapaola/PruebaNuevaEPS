package com.prueba.solicitudes.auth.domain.models.user;

public record User(Long id, String name, String email, String passwordHash, String role) {

    public static final String ROLE_USER = "USER";
}
