package com.prueba.solicitudes.auth.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.prueba.solicitudes.auth.domain.exceptions.AuthenticationFailedException;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.auth.domain.models.user.AuthToken;
import com.prueba.solicitudes.auth.domain.models.user.LoginCommand;
import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.domain.ports.outbound.PasswordHasherPort;
import com.prueba.solicitudes.auth.domain.ports.outbound.TokenIssuerPort;
import com.prueba.solicitudes.auth.domain.ports.outbound.UserPersistencePort;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    private static final User USER = new User(7L, "Ana", "ana@example.com", "hashed", User.ROLE_USER);

    @Mock
    private UserPersistencePort users;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private TokenIssuerPort tokenIssuer;

    @InjectMocks
    private LoginService service;

    @Test
    void issuesATokenWhenCredentialsAreValid() {
        AuthToken token = new AuthToken("jwt", "Bearer", 3600);
        when(users.findByEmail("ana@example.com")).thenReturn(Optional.of(USER));
        when(passwordHasher.matches("Secreta123", "hashed")).thenReturn(true);
        when(tokenIssuer.issue(USER)).thenReturn(token);

        assertThat(service.login(new LoginCommand(" Ana@Example.com ", "Secreta123"))).isEqualTo(token);
    }

    @Test
    void failsWithInvalidCredentialsWhenThePasswordIsWrong() {
        when(users.findByEmail("ana@example.com")).thenReturn(Optional.of(USER));
        when(passwordHasher.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginCommand("ana@example.com", "wrong")))
                .isInstanceOf(AuthenticationFailedException.class)
                .extracting("code").isEqualTo(ErrorCodes.AUTH_INVALID_CREDENTIALS);
        verifyNoInteractions(tokenIssuer);
    }

    @Test
    void failsWithTheSameCodeWhenTheEmailDoesNotExist() {
        when(users.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginCommand("nobody@example.com", "whatever1")))
                .isInstanceOf(AuthenticationFailedException.class)
                .extracting("code").isEqualTo(ErrorCodes.AUTH_INVALID_CREDENTIALS);
    }
}
