package com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto;

import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** The extra fields are required only for NO POS medications; that rule is enforced in the application layer. */
public record CreateRequestRequest(
        @NotNull(message = ErrorCodes.FIELD_REQUIRED)
        Long medicamentoId,

        @Size(max = 50, message = ErrorCodes.FIELD_INVALID_SIZE)
        String numeroOrden,

        @Size(max = 200, message = ErrorCodes.FIELD_INVALID_SIZE)
        String direccion,

        @Size(max = 15, message = ErrorCodes.FIELD_INVALID_SIZE)
        String telefono,

        @Size(max = 150, message = ErrorCodes.FIELD_INVALID_SIZE)
        String correoElectronico) {
}
