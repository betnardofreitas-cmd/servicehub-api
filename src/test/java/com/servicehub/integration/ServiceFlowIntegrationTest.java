package com.servicehub.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Reproduz os 15 passos da bancada da disciplina: cadastro, login, serviço, ordem,
 * mudanças de status, avaliação pública e os erros 401 / 403 / 409 em ProblemDetail.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ServiceFlowIntegrationTest {

    private static final String PROBLEM = "application/problem+json";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void cicloCompleto_comoNaBancada() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String providerEmail = "prestador." + suffix + "@bancada.servicehub";
        String clientEmail = "cliente." + suffix + "@bancada.servicehub";

        mockMvc.perform(get("/api/v1/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));

        long providerId = register("João Prestador", providerEmail, "PROVIDER");
        register("Maria Cliente", clientEmail, "CLIENT");
        String providerToken = login(providerEmail);
        String clientToken = login(clientEmail);

        JsonNode service = json(mockMvc.perform(auth(post("/api/v1/services"), providerToken)
                        .content("{\"title\":\"Instalação elétrica residencial\",\"description\":\"Tomadas\","
                                + "\"price\":150.0,\"category\":\"ELETRICA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.providerId").value(providerId))
                .andReturn());
        long serviceId = service.get("id").asLong();

        String scheduledAt = LocalDateTime.now().plusDays(7).withNano(0).toString();
        JsonNode order = json(mockMvc.perform(auth(post("/api/v1/service-requests"), clientToken)
                        .content("{\"serviceId\":" + serviceId + ",\"scheduledAt\":\"" + scheduledAt
                                + "\",\"notes\":\"Apartamento 302\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalPrice").value(150.0))
                .andReturn());
        long requestId = order.get("id").asLong();

        for (String status : new String[]{"ACCEPTED", "IN_PROGRESS", "COMPLETED"}) {
            mockMvc.perform(auth(patch("/api/v1/service-requests/" + requestId + "/status"), providerToken)
                            .content("{\"status\":\"" + status + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(status));
        }

        mockMvc.perform(auth(post("/api/v1/service-requests/" + requestId + "/reviews"), clientToken)
                        .content("{\"rating\":5,\"comment\":\"Pontual e caprichoso.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(get("/api/v1/services/" + serviceId + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].rating").value(5));

        // 401 sem token
        mockMvc.perform(post("/api/v1/services").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Teste\",\"price\":10,\"category\":\"OUTROS\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.type").value(org.hamcrest.Matchers.endsWith("unauthorized")));

        // 403 cliente publicando
        mockMvc.perform(auth(post("/api/v1/services"), clientToken)
                        .content("{\"title\":\"Teste\",\"price\":10,\"category\":\"OUTROS\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.type").value(org.hamcrest.Matchers.endsWith("forbidden")));

        // 409 ordem concluída voltando a PENDING
        mockMvc.perform(auth(patch("/api/v1/service-requests/" + requestId + "/status"), providerToken)
                        .content("{\"status\":\"PENDING\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.type").value(org.hamcrest.Matchers.endsWith("invalid-transition")));

        // avaliação duplicada -> 409
        mockMvc.perform(auth(post("/api/v1/service-requests/" + requestId + "/reviews"), clientToken)
                        .content("{\"rating\":4}"))
                .andExpect(status().isConflict());
    }

    private long register(String fullName, String email, String role) throws Exception {
        JsonNode body = json(mockMvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"" + fullName + "\",\"email\":\"" + email
                                + "\",\"password\":\"Senha123\",\"role\":\"" + role + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value(role))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("password"))))
                .andReturn());
        return body.get("id").asLong();
    }

    private String login(String email) throws Exception {
        return json(mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Senha123\"}"))
                .andExpect(status().isOk())
                .andReturn()).get("accessToken").asText();
    }

    private MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder builder, String token) {
        return builder.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    private JsonNode json(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString());
    }
}
