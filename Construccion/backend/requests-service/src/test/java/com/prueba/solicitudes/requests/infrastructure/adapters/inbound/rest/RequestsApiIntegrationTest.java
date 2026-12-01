package com.prueba.solicitudes.requests.infrastructure.adapters.inbound.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.prueba.solicitudes.requests.TestcontainersConfiguration;
import com.prueba.solicitudes.requests.domain.exceptions.ErrorCodes;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RequestsApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Value("${app.security.jwt.secret}")
    private String secret;

    @Test
    void requiresAValidToken() throws Exception {
        mockMvc.perform(get("/medicamentos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_TOKEN_MISSING));

        mockMvc.perform(get("/medicamentos").header("Authorization", "Bearer " + tokenFor(1L, Instant.now().minusSeconds(60))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_TOKEN_EXPIRED));

        mockMvc.perform(get("/solicitudes").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_TOKEN_INVALID));
    }

    @Test
    void listsTheSeededActiveMedications() throws Exception {
        mockMvc.perform(get("/medicamentos").header("Authorization", bearer(newUser())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9))
                .andExpect(jsonPath("$[?(@.nombre=='Adalimumab 40 mg/0.8 mL solución inyectable')].esPos").value(false))
                .andExpect(jsonPath("$[?(@.nombre=='Losartán 50 mg tabletas')].esPos").value(true));
    }

    @Test
    void createsPosAndNonPosRequestsAndEnforcesTheNonPosFields() throws Exception {
        String auth = bearer(newUser());
        long pos = medicationId("Losartán 50 mg tabletas");
        long nonPos = medicationId("Rituximab 500 mg/50 mL solución inyectable");

        mockMvc.perform(post("/solicitudes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medicamentoId\":" + pos + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.esNoPos").value(false))
                .andExpect(jsonPath("$.estado").value("RADICADA"))
                .andExpect(jsonPath("$.numeroOrden").doesNotExist())
                .andExpect(jsonPath("$.creadoEn").isNotEmpty());

        mockMvc.perform(post("/solicitudes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medicamentoId\":" + nonPos + ",\"numeroOrden\":\"\",\"telefono\":\"abc\",\"correoElectronico\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.REQUEST_NON_POS_DATA_REQUIRED))
                .andExpect(jsonPath("$.details[?(@.field=='numeroOrden')].code").value(ErrorCodes.FIELD_REQUIRED))
                .andExpect(jsonPath("$.details[?(@.field=='direccion')].code").value(ErrorCodes.FIELD_REQUIRED))
                .andExpect(jsonPath("$.details[?(@.field=='telefono')].code").value(ErrorCodes.FIELD_INVALID_FORMAT))
                .andExpect(jsonPath("$.details[?(@.field=='correoElectronico')].code").value(ErrorCodes.FIELD_INVALID_EMAIL));

        mockMvc.perform(post("/solicitudes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medicamentoId\":" + nonPos + ",\"numeroOrden\":\"ORD-9\",\"direccion\":\"Calle 1 # 2-3\","
                                + "\"telefono\":\"3001234567\",\"correoElectronico\":\"paciente@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.esNoPos").value(true))
                .andExpect(jsonPath("$.numeroOrden").value("ORD-9"))
                .andExpect(jsonPath("$.correoElectronico").value("paciente@example.com"));
    }

    @Test
    void rejectsMissingOrUnknownMedications() throws Exception {
        String auth = bearer(newUser());

        mockMvc.perform(post("/solicitudes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.VALIDATION_ERROR))
                .andExpect(jsonPath("$.details[?(@.field=='medicamentoId')].code").value(ErrorCodes.FIELD_REQUIRED));

        mockMvc.perform(post("/solicitudes").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medicamentoId\":999999}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCodes.MEDICATION_NOT_FOUND));
    }

    @Test
    void listsOnlyTheCallersRequestsPaginatedNewestFirst() throws Exception {
        long owner = newUser();
        long other = newUser();
        long pos = medicationId("Metformina 850 mg tabletas");
        for (int i = 0; i < 3; i++) {
            createPos(owner, pos);
        }
        createPos(other, pos);

        mockMvc.perform(get("/solicitudes?page=0&size=2").header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/solicitudes?page=1&size=2").header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        mockMvc.perform(get("/solicitudes").header("Authorization", bearer(other)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(10));

        mockMvc.perform(get("/solicitudes?page=-4&size=1000").header("Authorization", bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(50));

        mockMvc.perform(get("/solicitudes?page=abc").header("Authorization", bearer(owner)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCodes.MALFORMED_REQUEST));
    }

    @Test
    void rejectsRequestsForUsersThatDoNotExist() throws Exception {
        mockMvc.perform(post("/solicitudes").header("Authorization", bearer(987654321L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medicamentoId\":" + medicationId("Losartán 50 mg tabletas") + "}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ErrorCodes.AUTH_TOKEN_INVALID));
    }

    private void createPos(long userId, long medicationId) throws Exception {
        mockMvc.perform(post("/solicitudes").header("Authorization", bearer(userId))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"medicamentoId\":" + medicationId + "}"))
                .andExpect(status().isCreated());
    }

    private long medicationId(String name) {
        Long id = jdbc.queryForObject("SELECT id FROM requests.medicamentos WHERE nombre = ?", Long.class, name);
        return id;
    }

    private long newUser() {
        Long id = jdbc.queryForObject("INSERT INTO auth.usuarios DEFAULT VALUES RETURNING id", Long.class);
        return id;
    }

    private String bearer(long userId) {
        return "Bearer " + tokenFor(userId, Instant.now().plusSeconds(600));
    }

    private String tokenFor(long userId, Instant expiresAt) {
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256")));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.valueOf(userId))
                .issuedAt(expiresAt.minusSeconds(3600))
                .expiresAt(expiresAt)
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
