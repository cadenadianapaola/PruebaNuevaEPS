package com.prueba.solicitudes.requests.domain.models.request;

public record CreateRequestCommand(
        Long userId,
        Long medicationId,
        String orderNumber,
        String address,
        String phone,
        String contactEmail) {
}
