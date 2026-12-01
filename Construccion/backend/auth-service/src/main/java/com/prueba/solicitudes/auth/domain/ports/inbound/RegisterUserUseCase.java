package com.prueba.solicitudes.auth.domain.ports.inbound;

import com.prueba.solicitudes.auth.domain.models.user.RegisterUserCommand;
import com.prueba.solicitudes.auth.domain.models.user.RegisteredUser;

public interface RegisterUserUseCase {

    RegisteredUser register(RegisterUserCommand command);
}
