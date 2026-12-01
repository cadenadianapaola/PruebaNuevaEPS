package com.prueba.solicitudes.auth.domain.exceptions;

public class AuthenticationFailedException extends BusinessException {

    public AuthenticationFailedException(String code) {
        super(code);
    }
}
