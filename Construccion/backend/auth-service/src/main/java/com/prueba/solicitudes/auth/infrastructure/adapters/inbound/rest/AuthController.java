package com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.prueba.solicitudes.auth.domain.ports.inbound.LoginUseCase;
import com.prueba.solicitudes.auth.domain.ports.inbound.RegisterUserUseCase;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.LoginRequest;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.LoginResponse;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.RegisterRequest;
import com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest.dto.RegisterResponse;
import com.prueba.solicitudes.auth.infrastructure.common.mapper.AuthRestMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final RegisterUserUseCase registerUser;
    private final LoginUseCase login;
    private final AuthRestMapper mapper;

    public AuthController(RegisterUserUseCase registerUser, LoginUseCase login, AuthRestMapper mapper) {
        this.registerUser = registerUser;
        this.login = login;
        this.mapper = mapper;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = mapper.toResponse(registerUser.register(mapper.toCommand(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(mapper.toResponse(login.login(mapper.toCommand(request))));
    }
}
