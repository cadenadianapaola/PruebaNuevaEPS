package com.prueba.solicitudes.auth.infrastructure.common.mapper;

import org.springframework.stereotype.Component;

import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.infrastructure.adapters.outbound.persistence.entity.UserEntity;

@Component
public class UserEntityMapper {

    public UserEntity toEntity(User user) {
        return new UserEntity(user.id(), user.name(), user.email(), user.passwordHash(), user.role());
    }

    public User toDomain(UserEntity entity) {
        return new User(entity.getId(), entity.getNombre(), entity.getEmail(), entity.getPasswordHash(),
                entity.getRol());
    }
}
