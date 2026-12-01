package com.prueba.solicitudes.requests.infrastructure.common.exception;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.prueba.solicitudes.requests.domain.exceptions.AuthenticationFailedException;
import com.prueba.solicitudes.requests.domain.exceptions.BusinessException;
import com.prueba.solicitudes.requests.domain.exceptions.DuplicatedResourceException;
import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.requests.domain.exceptions.InvalidBusinessRuleException;
import com.prueba.solicitudes.requests.domain.exceptions.ResourceNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z][A-Z0-9_]*$");

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getCode(), request, List.of());
    }

    @ExceptionHandler(DuplicatedResourceException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicated(BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getCode(), request, List.of());
    }

    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthenticationFailed(BusinessException ex,
            HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ex.getCode(), request, List.of());
    }

    @ExceptionHandler(InvalidBusinessRuleException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidRule(InvalidBusinessRuleException ex,
            HttpServletRequest request) {
        List<ApiErrorDetail> details = ex.getViolations().stream()
                .map(violation -> new ApiErrorDetail(violation.field(), violation.code()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, ex.getCode(), request, details);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getCode(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, ApiErrorDetail> byField = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiErrorDetail(error.getField(), toFieldCode(error.getDefaultMessage())))
                .forEach(detail -> byField.merge(detail.field(), detail, this::moreBasicError));
        return build(HttpStatus.BAD_REQUEST, ErrorCodes.VALIDATION_ERROR, request, List.copyOf(byField.values()));
    }

    private ApiErrorDetail moreBasicError(ApiErrorDetail current, ApiErrorDetail other) {
        return rank(other.code()) < rank(current.code()) ? other : current;
    }

    // One error per field; when several apply, the most basic one is reported first.
    private int rank(String code) {
        return switch (code) {
            case ErrorCodes.FIELD_REQUIRED -> 0;
            case ErrorCodes.FIELD_INVALID_SIZE -> 1;
            case ErrorCodes.FIELD_INVALID_EMAIL -> 2;
            default -> 3;
        };
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
    public ResponseEntity<ApiErrorResponse> handleMalformed(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCodes.MALFORMED_REQUEST, request, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodNotAllowed(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ErrorCodes.METHOD_NOT_ALLOWED, request, List.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResource(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCodes.RESOURCE_NOT_FOUND, request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCodes.INTERNAL_ERROR, request, List.of());
    }

    private String toFieldCode(String message) {
        return message != null && CODE_PATTERN.matcher(message).matches() ? message : ErrorCodes.FIELD_INVALID_FORMAT;
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String code, HttpServletRequest request,
            List<ApiErrorDetail> details) {
        return ResponseEntity.status(status)
                .body(ApiErrorResponse.of(status, code, request.getRequestURI(), details));
    }
}
