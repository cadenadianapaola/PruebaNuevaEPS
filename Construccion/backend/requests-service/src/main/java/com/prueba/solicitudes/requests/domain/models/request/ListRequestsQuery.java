package com.prueba.solicitudes.requests.domain.models.request;

public record ListRequestsQuery(Long userId, int page, int size) {
}
