package com.prueba.solicitudes.auth.infrastructure.common.mapper;

import org.springframework.stereotype.Component;

import com.prueba.solicitudes.auth.domain.models.user.AuthToken;
import com.prueba.solicitudes.auth.domain.models.user.LoginCommand;
import com.prueba.solicitudes.auth.domain.models.user.RegisterUserCommand;
import com.prueba.solicitudes.auth.domain.models.user.RegisteredUser;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.LoginRequest;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.LoginResponse;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.RegisterRequest;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.RegisterResponse;

@Component
public class AuthRestMapper {

    public RegisterUserCommand toCommand(RegisterRequest request) {
        return new RegisterUserCommand(request.nombre(), request.email(), request.password());
    }

    public LoginCommand toCommand(LoginRequest request) {
        return new LoginCommand(request.email(), request.password());
    }

    public RegisterResponse toResponse(RegisteredUser user) {
        return new RegisterResponse(user.id(), user.name(), user.email());
    }

    public LoginResponse toResponse(AuthToken token) {
        return new LoginResponse(token.token(), token.tokenType(), token.expiresInSeconds());
    }
}
