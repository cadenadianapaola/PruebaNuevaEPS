package com.prueba.solicitudes.requests.domain.exceptions;

/** A rule violation tied to one input field; the code is translated by the client. */
public record FieldViolation(String field, String code) {
}
