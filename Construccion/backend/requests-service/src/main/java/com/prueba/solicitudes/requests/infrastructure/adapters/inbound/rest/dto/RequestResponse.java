package com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto;

import java.time.Instant;

public record RequestResponse(
        Long id,
        Long medicamentoId,
        String medicamento,
        boolean esNoPos,
        String numeroOrden,
        String direccion,
        String telefono,
        String correoElectronico,
        String estado,
        Instant creadoEn) {
}
