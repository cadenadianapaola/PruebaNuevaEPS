package com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest.dto;

import java.util.List;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
}
