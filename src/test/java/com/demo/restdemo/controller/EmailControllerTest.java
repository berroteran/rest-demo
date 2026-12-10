package com.demo.restdemo.controller;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.demo.restdemo.AbstractIntegrationTest;

/** Envio en modo "log" (perfil test): el flujo completo sin servidor SMTP. */
class EmailControllerTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/emails";

    @Test
    void sendEmail_returnsSentAndIsStoredInTheLog() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("to", Arrays.asList("ana@demo.com", "luis@demo.com"));
        payload.put("cc", Collections.singletonList("rrhh@demo.com"));
        payload.put("subject", "Bienvenida");
        payload.put("body", "<h1>Hola</h1>");
        payload.put("html", true);

        MvcResult result = mockMvc.perform(post(URL + "/send").contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK-200"))
                .andExpect(jsonPath("$.data.status").value("SENT"))
                .andExpect(jsonPath("$.data.to[1]").value("luis@demo.com"))
                .andExpect(jsonPath("$.data.sentAt", notNullValue()))
                .andReturn();
        long id = objectMapper.readTree(result.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.subject").value("Bienvenida"));
        mockMvc.perform(get(URL).param("status", "SENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].id", hasItem((int) id)));
    }

    /** Un elemento de una lista se reporta con su indice: "to[1]". */
    @Test
    void sendEmail_withInvalidPayload_returnsDE400WithIndexedFields() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("to", Arrays.asList("ana@demo.com", "esto-no-es-correo"));
        payload.put("subject", "");
        payload.put("body", "Hola");

        mockMvc.perform(post(URL + "/send").contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$", aMapWithSize(1)))
                .andExpect(jsonPath("$['DE-400'][0]", aMapWithSize(2)))
                .andExpect(jsonPath("$['DE-400'][0]['to[1]']")
                        .value("El campo no cumple formato"))
                .andExpect(jsonPath("$['DE-400'][0].subject").value("El campo no puede quedar vacio"));
    }

    @Test
    void sendEmail_withoutRecipients_returnsDE400() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("subject", "Sin destinatarios");
        payload.put("body", "Hola");

        mockMvc.perform(post(URL + "/send").contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].to").value("El campo no puede quedar vacio"));
    }

    @Test
    void getEmail_whenMissing_returnsNF404() throws Exception {
        mockMvc.perform(get(URL + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("BE-301"))
                .andExpect(jsonPath("$.mensaje").value("No se encontro el recurso solicitado"));
    }
}
