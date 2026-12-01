package com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto;

import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = ErrorCodes.FIELD_REQUIRED)
        @Size(max = 100, message = ErrorCodes.FIELD_INVALID_SIZE)
        String nombre,

        @NotBlank(message = ErrorCodes.FIELD_REQUIRED)
        @Email(message = ErrorCodes.FIELD_INVALID_EMAIL)
        @Size(max = 150, message = ErrorCodes.FIELD_INVALID_SIZE)
        String email,

        @NotBlank(message = ErrorCodes.FIELD_REQUIRED)
        @Size(min = 8, max = 72, message = ErrorCodes.FIELD_INVALID_SIZE)
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = ErrorCodes.FIELD_INVALID_FORMAT)
        String password) {
}
