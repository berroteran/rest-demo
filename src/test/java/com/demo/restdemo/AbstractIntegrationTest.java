package com.demo.restdemo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

/** Base de las pruebas de integracion: contexto completo + MockMvc + H2 en memoria. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1000);

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    /** Payload valido de usuario, con datos unicos en cada llamada. */
    protected Map<String, Object> newUserPayload() {
        int n = SEQUENCE.incrementAndGet();
        Map<String, Object> payload = new HashMap<>();
        payload.put("username", "user" + n);
        payload.put("firstName", "Ana");
        payload.put("lastName", "Perez " + n);
        payload.put("email", "user" + n + "@demo.com");
        payload.put("documentNumber", "DOC-" + n);
        payload.put("phone", "+58 412 5550000");
        return payload;
    }

    protected long createUser() throws Exception {
        return createUser(newUserPayload());
    }

    protected long createUser(Map<String, Object> payload) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asLong();
    }

    protected void changeUserStatus(long userId, String status) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", status);
        mockMvc.perform(patch("/api/v1/users/{id}/status", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isOk());
    }

    protected Map<String, Object> newEmployeeFilePayload(long userId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("position", "Analista de Sistemas");
        payload.put("department", "Tecnologia");
        payload.put("hireDate", "2024-03-15");
        payload.put("salary", 2500.50);
        payload.put("contractType", "PERMANENT");
        payload.put("notes", "Ingreso por concurso");
        return payload;
    }
}
