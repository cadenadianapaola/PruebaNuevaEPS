package com.prueba.solicitudes.requests.domain.exceptions;

/**
 * Stable error codes returned to the client. The frontend translates each one
 * through its i18n file (ERRORS.<CODE> / FIELD_ERRORS.<CODE>).
 */
public final class ErrorCodes {

    private ErrorCodes() {
    }

    // Medications and requests
    public static final String MEDICATION_NOT_FOUND = "MEDICATION_NOT_FOUND";
    public static final String REQUEST_NON_POS_DATA_REQUIRED = "REQUEST_NON_POS_DATA_REQUIRED";

    // Token validation
    public static final String AUTH_TOKEN_MISSING = "AUTH_TOKEN_MISSING";
    public static final String AUTH_TOKEN_INVALID = "AUTH_TOKEN_INVALID";
    public static final String AUTH_TOKEN_EXPIRED = "AUTH_TOKEN_EXPIRED";

    // Generic
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
    public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    // Field level
    public static final String FIELD_REQUIRED = "FIELD_REQUIRED";
    public static final String FIELD_INVALID_EMAIL = "FIELD_INVALID_EMAIL";
    public static final String FIELD_INVALID_SIZE = "FIELD_INVALID_SIZE";
    public static final String FIELD_INVALID_FORMAT = "FIELD_INVALID_FORMAT";
}
