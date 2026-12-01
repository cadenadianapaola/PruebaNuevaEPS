package com.prueba.solicitudes.requests.infrastructure.common.exception;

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

import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;
import com.prueba.solicitudes.requests.domain.exceptions.InvalidBusinessRuleException;
import com.prueba.solicitudes.requests.domain.exceptions.ResourceNotFoundException;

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
    void mapsBusinessRuleToBadRequestWithCodeAndNoMessage() throws Exception {
        mockMvc.perform(get("/test/business-rule"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value(ErrorCodes.REQUEST_NON_POS_DATA_REQUIRED))
                .andExpect(jsonPath("$.path").value("/test/business-rule"))
                .andExpect(jsonPath("$.message").doesNotExist());
    }

    @Test
    void mapsNotFoundToNotFound() throws Exception {
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCodes.MEDICATION_NOT_FOUND));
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

        @GetMapping("/test/business-rule")
        void businessRule() {
            throw new InvalidBusinessRuleException(ErrorCodes.REQUEST_NON_POS_DATA_REQUIRED);
        }

        @GetMapping("/test/not-found")
        void notFound() {
            throw new ResourceNotFoundException(ErrorCodes.MEDICATION_NOT_FOUND);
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
