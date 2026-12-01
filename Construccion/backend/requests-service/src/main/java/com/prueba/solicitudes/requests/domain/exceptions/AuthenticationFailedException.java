package com.prueba.solicitudes.requests.domain.exceptions;

public class AuthenticationFailedException extends BusinessException {

    public AuthenticationFailedException(String code) {
        super(code);
    }
}
