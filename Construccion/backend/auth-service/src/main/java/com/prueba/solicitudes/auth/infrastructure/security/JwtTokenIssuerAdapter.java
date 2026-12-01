package com.prueba.solicitudes.auth.infrastructure.security;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.prueba.solicitudes.auth.domain.models.user.AuthToken;
import com.prueba.solicitudes.auth.domain.models.user.User;
import com.prueba.solicitudes.auth.domain.ports.outbound.TokenIssuerPort;

/** Issues HS256 JWTs; requests-service validates them with the same shared secret. */
@Component
public class JwtTokenIssuerAdapter implements TokenIssuerPort {

    private static final String TOKEN_TYPE = "Bearer";

    private final JwtEncoder jwtEncoder;
    private final Duration expiration;

    public JwtTokenIssuerAdapter(JwtEncoder jwtEncoder,
            @Value("${app.security.jwt.expiration-minutes}") long expirationMinutes) {
        this.jwtEncoder = jwtEncoder;
        this.expiration = Duration.ofMinutes(expirationMinutes);
    }

    @Override
    public AuthToken issue(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.valueOf(user.id()))
                .claim("email", user.email())
                .claim("rol", user.role())
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .build();

        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new AuthToken(token, TOKEN_TYPE, expiration.toSeconds());
    }
}
