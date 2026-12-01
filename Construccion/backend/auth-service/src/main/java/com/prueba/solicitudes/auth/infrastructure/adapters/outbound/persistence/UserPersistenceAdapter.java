package com.prueba.solicitudes.auth.infrastructure.adapters.outbound.persistence;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.prueba.solicitudes.auth.domain.exceptions.DuplicatedResourceException;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.domain.ports.outbound.UserPersistencePort;
import com.prueba.solicitudes.auth.infrastructure.adapters.outbound.persistence.repository.UserJpaRepository;
import com.prueba.solicitudes.auth.infrastructure.common.mapper.UserEntityMapper;

@Component
public class UserPersistenceAdapter implements UserPersistencePort {

    private final UserJpaRepository repository;
    private final UserEntityMapper mapper;

    public UserPersistenceAdapter(UserJpaRepository repository, UserEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public User save(User user) {
        try {
            return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(user)));
        } catch (DataIntegrityViolationException ex) {
            // The only unique constraint on insert is the email; this covers concurrent registrations.
            throw new DuplicatedResourceException(ErrorCodes.AUTH_EMAIL_ALREADY_REGISTERED);
        }
    }
}
