package com.demo.restdemo.controller;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import com.demo.restdemo.AbstractIntegrationTest;

/**
 * Envio real por SMTP contra un puerto donde no escucha nadie: debe responder 502 con
 * BE-300 y un mensaje generico, y dejar el intento grabado como FAILED.
 */
@TestPropertySource(properties = {
        "app.mail.mode=smtp",
        "spring.mail.host=127.0.0.1",
        "spring.mail.port=1",
        "spring.mail.properties.mail.smtp.connectiontimeout=2000"
})
class EmailSendFailureTest extends AbstractIntegrationTest {

    @Test
    void sendEmail_whenSmtpIsUnreachable_returnsCE502AndStoresFailedLog() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("to", Collections.singletonList("ana@demo.com"));
        payload.put("subject", "No va a salir");
        payload.put("body", "Hola");

        mockMvc.perform(post("/api/v1/emails/send").contentType(MediaType.APPLICATION_JSON)
                        .content(json(payload)))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.codigo").value("BE-300"))
                .andExpect(jsonPath("$.mensaje").value("No fue posible completar la solicitud en este momento, intente mas tarde"))
                // ni el host, ni el puerto, ni la causa tecnica
                .andExpect(content().string(not(containsString("127.0.0.1"))))
                .andExpect(content().string(not(containsString("onnect"))));

        // Este contexto tiene su propia base en memoria: el unico registro es el intento fallido.
        // La causa tecnica queda guardada en la tabla, pero la bitacora publica no la expone.
        mockMvc.perform(get("/api/v1/emails").param("status", "FAILED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].subject").value("No va a salir"))
                .andExpect(jsonPath("$.data.content[0].status").value("FAILED"))
                .andExpect(jsonPath("$.data.content[0].errorMessage").doesNotExist())
                .andExpect(content().string(not(containsString("onnect"))));
    }
}
