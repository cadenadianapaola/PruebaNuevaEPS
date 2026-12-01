package com.prueba.solicitudes.auth.application.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.solicitudes.auth.domain.exceptions.AuthenticationFailedException;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.auth.domain.models.user.AuthToken;
import com.prueba.solicitudes.auth.domain.models.user.LoginCommand;
import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.domain.ports.inbound.LoginUseCase;
import com.prueba.solicitudes.auth.domain.ports.outbound.PasswordHasherPort;
import com.prueba.solicitudes.auth.domain.ports.outbound.TokenIssuerPort;
import com.prueba.solicitudes.auth.domain.ports.outbound.UserPersistencePort;

@Service
public class LoginService implements LoginUseCase {

    private final UserPersistencePort users;
    private final PasswordHasherPort passwordHasher;
    private final TokenIssuerPort tokenIssuer;

    public LoginService(UserPersistencePort users, PasswordHasherPort passwordHasher, TokenIssuerPort tokenIssuer) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthToken login(LoginCommand command) {
        String email = command.email().trim().toLowerCase(Locale.ROOT);

        // Same error for unknown email and wrong password so the response does not reveal which one failed.
        User user = users.findByEmail(email)
                .filter(found -> passwordHasher.matches(command.password(), found.passwordHash()))
                .orElseThrow(() -> new AuthenticationFailedException(ErrorCodes.AUTH_INVALID_CREDENTIALS));

        return tokenIssuer.issue(user);
    }
}
