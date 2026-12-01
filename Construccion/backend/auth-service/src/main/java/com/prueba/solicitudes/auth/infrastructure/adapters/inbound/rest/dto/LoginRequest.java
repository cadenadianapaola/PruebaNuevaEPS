package com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto;

import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = ErrorCodes.FIELD_REQUIRED) String email,
        @NotBlank(message = ErrorCodes.FIELD_REQUIRED) String password) {
}
