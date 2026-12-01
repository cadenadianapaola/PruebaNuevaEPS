package com.prueba.solicitudes.requests.domain.exceptions;

public class DuplicatedResourceException extends BusinessException {

    public DuplicatedResourceException(String code) {
        super(code);
    }
}
