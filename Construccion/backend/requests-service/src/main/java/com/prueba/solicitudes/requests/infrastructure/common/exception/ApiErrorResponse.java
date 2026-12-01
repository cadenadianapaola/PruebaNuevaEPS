package com.prueba.solicitudes.requests.infrastructure.common.exception;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;

/** Standard error body. It carries a code, never a user-facing message. */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String code,
        String path,
        List<ApiErrorDetail> details) {

    public static ApiErrorResponse of(HttpStatus status, String code, String path, List<ApiErrorDetail> details) {
        return new ApiErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), code, path, details);
    }

    public static ApiErrorResponse of(HttpStatus status, String code, String path) {
        return of(status, code, path, List.of());
    }
}
