package com.prueba.solicitudes.auth.infrastructure.adapters.inbound.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.prueba.solicitudes.auth.TestcontainersConfiguration;
import com.prueba.solicitudes.auth.domain.exceptions.ErrorCodes;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthControllerIntegrationTest {

    private static final String REGISTER_BODY = "{\"nombre\":\"Ana\",\"email\":\"Ana.IT@Example.com\",\"password\":\"Secreta123\"}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void registersLogsInAndRejectsDuplicatesAndBadCredentials() throws Exception {
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTER_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("ana.it@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        String stored = jdbc.queryForObject("SELECT password_hash FROM auth.usuarios WHERE email = ?", String.class,
                "ana.it@example.com");
        assertThat(stored).startsWith("$2").isNotEqualTo("Secreta123");

        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTER_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_EMAIL_ALREADY_REGISTERED));

        MvcResult login = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ANA.it@example.com\",\"password\":\"Secreta123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andReturn();

        String token = jsonMapper.readTree(login.getResponse().getContentAsString()).get("token").asString();
        Jwt jwt = jwtDecoder.decode(token);
        assertThat(jwt.getSubject()).matches("\\d+");
        assertThat(jwt.<String>getClaim("email")).isEqualTo("ana.it@example.com");
        assertThat(jwt.<String>getClaim("rol")).isEqualTo("USER");

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana.it@example.com\",\"password\":\"Otra12345\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_INVALID_CREDENTIALS));
    }

    @Test
    void reportsFieldCodesForInvalidRegistrations() throws Exception {
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"email\":\"no-es-correo\",\"password\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.VALIDATION_ERROR))
                .andExpect(jsonPath("$.details[?(@.field=='nombre')].code").value(ErrorCodes.FIELD_REQUIRED))
                .andExpect(jsonPath("$.details[?(@.field=='email')].code").value(ErrorCodes.FIELD_INVALID_EMAIL))
                .andExpect(jsonPath("$.details[?(@.field=='password')].code").value(ErrorCodes.FIELD_INVALID_SIZE));
    }

    @Test
    void rejectsPasswordsWithoutLettersAndNumbers() throws Exception {
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"fmt@example.com\",\"password\":\"solo-letras\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[?(@.field=='password')].code").value(ErrorCodes.FIELD_INVALID_FORMAT));
    }

    @Test
    void protectsEveryOtherPath() throws Exception {
        mockMvc.perform(post("/anything").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_TOKEN_MISSING));
    }
}
