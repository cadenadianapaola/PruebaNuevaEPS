package com.prueba.solicitudes.requests.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class SecurityErrorHandlerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final SecurityErrorHandler handler = new SecurityErrorHandler(jsonMapper);

    @Test
    void returnsTokenMissingWhenNoCredentialsWereSent() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.commence(new MockHttpServletRequest("GET", "/x"), response,
                new InsufficientAuthenticationException("no token"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(body(response).get("code").asString()).isEqualTo(ErrorCodes.AUTH_TOKEN_MISSING);
    }

    @Test
    void returnsTokenExpiredWhenJwtIsExpired() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        OAuth2AuthenticationException ex = new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token", "Jwt expired at 2020-01-01T00:00:00Z", null));

        handler.commence(new MockHttpServletRequest("GET", "/x"), response, ex);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(body(response).get("code").asString()).isEqualTo(ErrorCodes.AUTH_TOKEN_EXPIRED);
    }

    @Test
    void returnsTokenInvalidForOtherJwtErrors() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        OAuth2AuthenticationException ex = new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token", "Signed JWT rejected", null));

        handler.commence(new MockHttpServletRequest("GET", "/x"), response, ex);

        assertThat(body(response).get("code").asString()).isEqualTo(ErrorCodes.AUTH_TOKEN_INVALID);
    }

    @Test
    void returnsForbiddenOnAccessDenied() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(new MockHttpServletRequest("GET", "/x"), response, new AccessDeniedException("denied"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(body(response).get("code").asString()).isEqualTo(ErrorCodes.FORBIDDEN);
    }

    private JsonNode body(MockHttpServletResponse response) throws Exception {
        return jsonMapper.readTree(response.getContentAsString());
    }
}
