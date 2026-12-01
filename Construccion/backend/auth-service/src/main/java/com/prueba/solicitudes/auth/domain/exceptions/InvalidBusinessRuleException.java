package com.prueba.solicitudes.auth.domain.exceptions;

public class InvalidBusinessRuleException extends BusinessException {

    public InvalidBusinessRuleException(String code) {
        super(code);
    }
}
