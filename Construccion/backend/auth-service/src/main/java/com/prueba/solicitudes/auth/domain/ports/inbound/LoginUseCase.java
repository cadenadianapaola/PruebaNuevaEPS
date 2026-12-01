package com.prueba.solicitudes.auth.domain.ports.inbound;

import com.prueba.solicitudes.auth.domain.models.user.AuthToken;
import com.prueba.solicitudes.auth.domain.models.user.LoginCommand;

public interface LoginUseCase {

    AuthToken login(LoginCommand command);
}
