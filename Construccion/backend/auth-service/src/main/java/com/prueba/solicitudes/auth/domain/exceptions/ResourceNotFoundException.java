package com.prueba.solicitudes.auth.domain.exceptions;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String code) {
        super(code);
    }
}
