package com.prueba.solicitudes.auth.domain.models.user;

public record AuthToken(String token, String tokenType, long expiresInSeconds) {
}
