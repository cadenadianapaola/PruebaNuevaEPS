package com.prueba.solicitudes.auth.domain.ports.outbound;

import com.prueba.solicitudes.auth.domain.models.user.AuthToken;
import com.prueba.solicitudes.auth.domain.models.user.User;

public interface TokenIssuerPort {

    AuthToken issue(User user);
}
