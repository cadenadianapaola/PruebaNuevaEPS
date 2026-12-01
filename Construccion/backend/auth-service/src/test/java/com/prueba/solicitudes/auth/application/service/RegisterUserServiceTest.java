package com.prueba.solicitudes.auth.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.prueba.solicitudes.auth.domain.exceptions.DuplicatedResourceException;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.auth.domain.models.user.RegisterUserCommand;
import com.prueba.solicitudes.auth.domain.models.user.RegisteredUser;
import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.domain.ports.outbound.PasswordHasherPort;
import com.prueba.solicitudes.auth.domain.ports.outbound.UserPersistencePort;

@ExtendWith(MockitoExtension.class)
class RegisterUserServiceTest {

    @Mock
    private UserPersistencePort users;

    @Mock
    private PasswordHasherPort passwordHasher;

    @InjectMocks
    private RegisterUserService service;

    @Test
    void storesNormalizedEmailAndHashedPassword() {
        when(users.existsByEmail("ana@example.com")).thenReturn(false);
        when(passwordHasher.hash("Secreta123")).thenReturn("hashed");
        when(users.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return new User(7L, u.name(), u.email(), u.passwordHash(), u.role());
        });

        RegisteredUser result = service.register(new RegisterUserCommand("  Ana  ", " Ana@Example.COM ", "Secreta123"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertThat(saved.getValue().passwordHash()).isEqualTo("hashed");
        assertThat(saved.getValue().email()).isEqualTo("ana@example.com");
        assertThat(saved.getValue().name()).isEqualTo("Ana");
        assertThat(saved.getValue().role()).isEqualTo(User.ROLE_USER);
        assertThat(result).isEqualTo(new RegisteredUser(7L, "Ana", "ana@example.com"));
    }

    @Test
    void rejectsAnEmailThatIsAlreadyRegistered() {
        when(users.existsByEmail("ana@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterUserCommand("Ana", "ANA@example.com", "Secreta123")))
                .isInstanceOf(DuplicatedResourceException.class)
                .extracting("code").isEqualTo(ErrorCodes.AUTH_EMAIL_ALREADY_REGISTERED);
        verify(users, never()).save(any());
    }
}
