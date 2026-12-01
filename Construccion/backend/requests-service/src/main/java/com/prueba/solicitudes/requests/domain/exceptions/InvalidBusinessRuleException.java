package com.prueba.solicitudes.requests.domain.exceptions;

import java.util.List;

public class InvalidBusinessRuleException extends BusinessException {

    private final transient List<FieldViolation> violations;

    public InvalidBusinessRuleException(String code) {
        this(code, List.of());
    }

    public InvalidBusinessRuleException(String code, List<FieldViolation> violations) {
        super(code);
        this.violations = List.copyOf(violations);
    }

    public List<FieldViolation> getViolations() {
        return violations;
    }
}
