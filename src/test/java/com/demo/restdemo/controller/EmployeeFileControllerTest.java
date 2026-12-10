package com.demo.restdemo.controller;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.demo.restdemo.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;

class EmployeeFileControllerTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/employee-files";
    private static final String UNPROCESSABLE = "No fue posible procesar la solicitud con los datos enviados";
    private static final String NOT_FOUND = "No se encontro el recurso solicitado";

    @Test
    void createEmployeeFile_generatesNumberAndCanBeQueried() throws Exception {
        long userId = createUser();

        MvcResult result = mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(newEmployeeFilePayload(userId))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("OK-201"))
                .andExpect(jsonPath("$.data.fileNumber", matchesPattern("^EXP-\\d{4}-\\d{6}$")))
                .andExpect(jsonPath("$.data.userId").value(userId))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.salary").value(2500.50))
                .andReturn();

        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
        long fileId = data.path("id").asLong();
        String fileNumber = data.path("fileNumber").asText();

        mockMvc.perform(get(URL + "/{id}", fileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fileNumber").value(fileNumber));
        mockMvc.perform(get(URL + "/number/{fileNumber}", fileNumber.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(fileId));
        mockMvc.perform(get(URL + "/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(fileId));
    }

    @Test
    void createEmployeeFile_withInvalidPayload_returnsDE400() throws Exception {
        Map<String, Object> payload = newEmployeeFilePayload(createUser());
        payload.put("hireDate", LocalDate.now().plusDays(10).toString());
        payload.put("salary", -1);
        payload.put("fileNumber", "123");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$", aMapWithSize(1)))
                .andExpect(jsonPath("$['DE-400'][0]", aMapWithSize(3)))
                .andExpect(jsonPath("$['DE-400'][0].hireDate").value("El campo no es valido"))
                .andExpect(jsonPath("$['DE-400'][0].salary").value("El campo esta fuera del rango permitido"))
                .andExpect(jsonPath("$['DE-400'][0].fileNumber").value("El campo no cumple formato"));
    }

    @Test
    void createEmployeeFile_withWrongDataTypes_returnsDE400WithoutInternalNames() throws Exception {
        Map<String, Object> badEnum = newEmployeeFilePayload(createUser());
        badEnum.put("contractType", "FREELANCE");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(badEnum)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].contractType").value("El campo no es valido"))
                // ni la lista de valores aceptados ni el nombre de la clase
                .andExpect(content().string(not(containsString("PERMANENT"))))
                .andExpect(content().string(not(containsString("ContractType"))));

        Map<String, Object> badDate = newEmployeeFilePayload(createUser());
        badDate.put("hireDate", "15/03/2024");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(badDate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].hireDate").value("El campo no cumple formato"));

        Map<String, Object> badNumber = newEmployeeFilePayload(createUser());
        badNumber.put("salary", "mucho");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(badNumber)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].salary").value("El campo debe ser numerico"));
    }

    @Test
    void createEmployeeFile_forMissingUser_returns404() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(newEmployeeFilePayload(999999))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("BE-103"))
                .andExpect(jsonPath("$.mensaje").value(NOT_FOUND));
    }

    @Test
    void createEmployeeFile_forInactiveUser_returns422WithoutRevealingTheReason() throws Exception {
        long userId = createUser();
        changeUserStatus(userId, "INACTIVE");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(newEmployeeFilePayload(userId))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$", aMapWithSize(2)))
                .andExpect(jsonPath("$.codigo").value("BE-104"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE))
                .andExpect(content().string(not(containsString("inactivo"))));
    }

    @Test
    void createEmployeeFile_twiceForSameUser_returns422() throws Exception {
        long userId = createUser();
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(newEmployeeFilePayload(userId))))
                .andExpect(status().isCreated());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(newEmployeeFilePayload(userId))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("BE-201"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE));
    }

    @Test
    void createEmployeeFile_withDuplicatedNumber_returns422() throws Exception {
        Map<String, Object> first = newEmployeeFilePayload(createUser());
        first.put("fileNumber", "EXP-2024-000777");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(first)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.fileNumber").value("EXP-2024-000777"));

        Map<String, Object> second = newEmployeeFilePayload(createUser());
        second.put("fileNumber", "EXP-2024-000777");
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(second)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("BE-200"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE))
                .andExpect(content().string(not(containsString("EXP-2024-000777"))));
    }

    @Test
    void getEmployeeFile_whenMissing_returns404() throws Exception {
        mockMvc.perform(get(URL + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("BE-202"))
                .andExpect(jsonPath("$.mensaje").value(NOT_FOUND));

        mockMvc.perform(get(URL + "/number/{fileNumber}", "EXP-1999-000001"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("BE-202"))
                .andExpect(jsonPath("$.mensaje").value(NOT_FOUND));

        mockMvc.perform(get(URL + "/number/{fileNumber}", "formato-malo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['DE-400'][0].fileNumber").value("El campo no cumple formato"));
    }

    @Test
    void deleteUser_withEmployeeFile_returns422() throws Exception {
        long userId = createUser();
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(json(newEmployeeFilePayload(userId))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("BE-105"))
                .andExpect(jsonPath("$.mensaje").value(UNPROCESSABLE))
                .andExpect(content().string(not(containsString("expediente"))));
    }
}
