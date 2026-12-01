package com.prueba.solicitudes.requests.domain.models.request;

import java.time.Instant;

public record MedicationRequest(
        Long id,
        Long userId,
        Long medicationId,
        String medicationName,
        boolean nonPos,
        String orderNumber,
        String address,
        String phone,
        String contactEmail,
        String status,
        Instant createdAt) {

    public static final String STATUS_FILED = "RADICADA";
}
