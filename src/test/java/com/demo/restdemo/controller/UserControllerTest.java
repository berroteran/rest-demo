package com.demo.restdemo.controller;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.demo.restdemo.AbstractIntegrationTest;

class UserControllerTest extends AbstractIntegrationTest {

    private static final String UNPROCESSABLE = "No fue posible procesar la solicitud con los datos enviados";
    private static final String NOT_FOUND = "No se encontro el recurso solicitado";

    @Test
    void createUser_returns201WithStandardEnvelope() throws Exception {
        Map<String, Object> payload = newUserPayload();

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("OK-201"))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.username").value(payload.get("username")))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    /** Patron de validacion: { "DE-400": [ { "campo": "mensaje generico", ... } ] } y nada mas. */
    @Test
    void createUser_withInvalidFields_returnsDE400WithGenericMessagePerField() throws Exception {
        Map<String, Object> payload = newUserPayload();
        payload.put("email", "no-es-un-correo");
        payload.put("username", "ab");
        payload.remove("firstName");

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(header().exists("X-Trace-Id"))
                .andExpect(jsonPath("$", aMapWithSize(1)))
                .andExpect(jsonPath("$['DE-400']", hasSize(1)))
                .andExpect(jsonPath("$['DE-400'][0]", aMapWithSize(3)))
                .andExpect(jsonPath("$['DE-400'][0].email").value("El campo no cumple formato"))
                .andExpect(jsonPath("$['DE-400'][0].username").value("El campo no cumple la longitud permitida"))
                .andExpect(jsonPath("$['DE-400'][0].firstName").value("El campo no puede quedar vacio"))
                // ni el valor rechazado ni la regla exacta viajan en la respuesta
                .andExpect(content().string(not(containsString("no-es-un-correo"))))
                .andExpect(content().string(not(containsString("30"))));
    }

    @Test
    void createUser_withSeveralViolationsOnOneField_keepsAllMessages() throws Exception {
        Map<String, Object> payload = newUserPayload();
        payload.put("username", "a b");

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0]", aMapWithSize(1)))
                .andExpect(jsonPath("$['DE-400'][0].username")
                        .value("El campo no cumple formato; El campo no cumple la longitud permitida"));
    }

    @Test
    void createUser_withBrokenJson_returnsDE400WithoutParserDetails() throws Exception {
        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content("{ \"username\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.codigo").value("DE-400"))
                .andExpect(jsonPath("$.mensaje").value("La solicitud contiene datos que no son validos"));
    }

    @Test
    void createUser_withUnknownField_returnsDE400() throws Exception {
        Map<String, Object> payload = newUserPayload();
        payload.put("role", "ADMIN");

        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].role").value("El campo no esta permitido"))
                // Jackson lista las propiedades conocidas de la clase: eso no debe salir
                .andExpect(content().string(not(containsString("documentNumber"))))
                .andExpect(content().string(not(containsString("UserCreateRequest"))));
    }

    /**
     * Anti-enumeracion: los tres duplicados responden el mismo status y el mismo mensaje;
     * solo cambia el codigo del catalogo. Nada dice "ya existe" ni repite el dato.
     */
    @Test
    void createUser_withDuplicatedData_returnsGenericMessageAndCatalogCode() throws Exception {
        Map<String, Object> first = newUserPayload();
        createUser(first);

        Map<String, Object> sameUsername = newUserPayload();
        sameUsername.put("username", first.get("username"));
        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(sameUsername)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.codigo").value("BE-100"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE))
                .andExpect(content().string(not(containsString(first.get("username").toString()))));

        Map<String, Object> sameEmail = newUserPayload();
        sameEmail.put("email", first.get("email").toString().toUpperCase());
        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(sameEmail)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("BE-101"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE))
                .andExpect(content().string(not(containsString("demo.com"))))
                .andExpect(content().string(not(containsString("existe"))));

        Map<String, Object> sameDocument = newUserPayload();
        sameDocument.put("documentNumber", first.get("documentNumber"));
        mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json(sameDocument)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("BE-102"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE));
    }

    @Test
    void getUser_whenMissing_returns404WithGenericMessage() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.codigo").value("BE-103"))
                .andExpect(jsonPath("$.mensaje").value(NOT_FOUND));
    }

    @Test
    void getUser_withInvalidId_returnsDE400() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].id").value("El campo debe ser numerico"));

        mockMvc.perform(get("/api/v1/users/{id}", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].id").value("El campo esta fuera del rango permitido"));
    }

    @Test
    void fullCrudFlow() throws Exception {
        Map<String, Object> payload = newUserPayload();
        long id = createUser(payload);

        // consultar
        mockMvc.perform(get("/api/v1/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK-200"))
                .andExpect(jsonPath("$.data.email").value(payload.get("email")));

        // actualizar
        Map<String, Object> update = new HashMap<>();
        update.put("firstName", "Maria");
        update.put("lastName", "Gomez");
        update.put("email", "nuevo-" + payload.get("email"));
        mockMvc.perform(put("/api/v1/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Maria Gomez"))
                .andExpect(jsonPath("$.data.email").value("nuevo-" + payload.get("email")));

        // buscar con filtro de texto y estado
        mockMvc.perform(get("/api/v1/users").param("search", payload.get("username").toString())
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(id));

        // listar sin filtros
        mockMvc.perform(get("/api/v1/users").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[*].id", hasItem((int) id)));

        // eliminar y comprobar que ya no existe
        mockMvc.perform(delete("/api/v1/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/v1/users/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchUsers_withInvalidParameters_returnsDE400WithoutListingAcceptedValues() throws Exception {
        mockMvc.perform(get("/api/v1/users").param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].size").value("El campo esta fuera del rango permitido"));

        mockMvc.perform(get("/api/v1/users").param("status", "DESCONOCIDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].status").value("El campo no es valido"))
                .andExpect(content().string(not(containsString("INACTIVE"))));
    }

    @Test
    void unknownRouteAndWrongMethod_useStandardErrorFormat() throws Exception {
        mockMvc.perform(get("/api/v1/no-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("BE-905"))
                .andExpect(jsonPath("$.mensaje").value(NOT_FOUND));

        mockMvc.perform(delete("/api/v1/users"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.codigo").value("BE-906"))
                .andExpect(jsonPath("$.mensaje").value("La operacion solicitada no esta soportada"));
    }
}
