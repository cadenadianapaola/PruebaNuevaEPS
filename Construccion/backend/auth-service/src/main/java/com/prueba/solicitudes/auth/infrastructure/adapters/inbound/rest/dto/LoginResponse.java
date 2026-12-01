package com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto;

public record LoginResponse(String token, String tokenType, long expiresIn) {
}
