package com.prueba.solicitudes.auth.application.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.solicitudes.auth.domain.exceptions.DuplicatedResourceException;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.auth.domain.models.user.RegisterUserCommand;
import com.prueba.solicitudes.auth.domain.models.user.RegisteredUser;
import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.domain.ports.inbound.RegisterUserUseCase;
import com.prueba.solicitudes.auth.domain.ports.outbound.PasswordHasherPort;
import com.prueba.solicitudes.auth.domain.ports.outbound.UserPersistencePort;

@Service
public class RegisterUserService implements RegisterUserUseCase {

    private final UserPersistencePort users;
    private final PasswordHasherPort passwordHasher;

    public RegisterUserService(UserPersistencePort users, PasswordHasherPort passwordHasher) {
        this.users = users;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public RegisteredUser register(RegisterUserCommand command) {
        String email = command.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new DuplicatedResourceException(ErrorCodes.AUTH_EMAIL_ALREADY_REGISTERED);
        }

        User saved = users.save(new User(null, command.name().trim(), email,
                passwordHasher.hash(command.password()), User.ROLE_USER));
        return new RegisteredUser(saved.id(), saved.name(), saved.email());
    }
}
