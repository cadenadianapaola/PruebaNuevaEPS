package com.prueba.solicitudes.auth.infrastructure.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.prueba.solicitudes.auth.domain.exceptions.AuthenticationFailedException;
import com.prueba.solicitudes.auth.domain.exceptions.DuplicatedResourceException;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.auth.domain.exceptions.ResourceNotFoundException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void mapsDuplicatedResourceToConflictWithCode() throws Exception {
        mockMvc.perform(get("/test/duplicated"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_EMAIL_ALREADY_REGISTERED))
                .andExpect(jsonPath("$.path").value("/test/duplicated"))
                .andExpect(jsonPath("$.message").doesNotExist());
    }

    @Test
    void mapsAuthenticationFailedToUnauthorized() throws Exception {
        mockMvc.perform(get("/test/unauthorized"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_INVALID_CREDENTIALS));
    }

    @Test
    void mapsNotFoundToNotFound() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCodes.RESOURCE_NOT_FOUND));
    }

    @Test
    void mapsValidationErrorsToDetailsWithFieldCodes() throws Exception {
        mockMvc.perform(post("/test/validate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.VALIDATION_ERROR))
                .andExpect(jsonPath("$.details[?(@.field=='name')].code").value(ErrorCodes.FIELD_REQUIRED))
                .andExpect(jsonPath("$.details[?(@.field=='email')].code").value(ErrorCodes.FIELD_INVALID_EMAIL));
    }

    @Test
    void mapsMalformedBodyToMalformedRequest() throws Exception {
        mockMvc.perform(post("/test/validate").contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.MALFORMED_REQUEST));
    }

    @Test
    void hidesUnexpectedErrorsBehindInternalErrorCode() throws Exception {
        mockMvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(ErrorCodes.INTERNAL_ERROR))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    record ValidatedBody(@NotBlank(message = ErrorCodes.FIELD_REQUIRED) String name,
            @Email(message = ErrorCodes.FIELD_INVALID_EMAIL) String email) {
    }

    @RestController
    static class ThrowingController {

        @GetMapping("/test/duplicated")
        void duplicated() {
            throw new DuplicatedResourceException(ErrorCodes.AUTH_EMAIL_ALREADY_REGISTERED);
        }

        @GetMapping("/test/unauthorized")
        void unauthorized() {
            throw new AuthenticationFailedException(ErrorCodes.AUTH_INVALID_CREDENTIALS);
        }

        @GetMapping("/test/not-found")
        void notFound() {
            throw new ResourceNotFoundException(ErrorCodes.RESOURCE_NOT_FOUND);
        }

        @GetMapping("/test/boom")
        void boom() {
            throw new IllegalStateException("internal detail that must not leak");
        }

        @PostMapping("/test/validate")
        void validate(@Valid @RequestBody ValidatedBody body) {
        }
    }
}
