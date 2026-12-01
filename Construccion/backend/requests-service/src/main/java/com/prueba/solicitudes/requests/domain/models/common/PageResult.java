package com.prueba.solicitudes.requests.domain.models.common;

import java.util.List;

public record PageResult<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
}
