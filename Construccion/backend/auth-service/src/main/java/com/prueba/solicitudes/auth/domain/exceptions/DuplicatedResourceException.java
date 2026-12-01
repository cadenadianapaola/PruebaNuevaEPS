package com.prueba.solicitudes.auth.domain.exceptions;

public class DuplicatedResourceException extends BusinessException {

    public DuplicatedResourceException(String code) {
        super(code);
    }
}
