package com.prueba.solicitudes.auth.domain.models.user;

public record RegisterUserCommand(String name, String email, String password) {
}
