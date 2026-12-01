package com.prueba.solicitudes.requests.domain.exceptions;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String code) {
        super(code);
    }
}
