package com.prueba.solicitudes.auth.domain.ports.outbound;

import java.util.Optional;

import com.prueba.solicitudes.auth.domain.models.user.User;

public interface UserPersistencePort {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    /** Persists a new user; throws DuplicatedResourceException if the email is already taken. */
    User save(User user);
}
