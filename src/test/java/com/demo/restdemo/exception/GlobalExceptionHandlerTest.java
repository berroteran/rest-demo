package com.demo.restdemo.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import com.demo.restdemo.response.ErrorResponse;

/**
 * Errores de infraestructura que no se pueden provocar desde la API con una base sana.
 * Se comprueba que el consumidor recibe codigo + mensaje generico y que el texto tecnico
 * de la excepcion (SQL, tablas, restricciones, clases) nunca llega a la respuesta.
 */
class GlobalExceptionHandlerTest {

    private static final String PROCESS_ERROR = "Tenemos un problema en el proceso de esta solicitud";

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void queryReturningMoreThanOneRecord_isBE902WithGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleIncorrectResultSize(
                new IncorrectResultSizeDataAccessException("query did not return a unique result: 2", 1, 2));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertBody(response, "BE-902", PROCESS_ERROR);
    }

    @Test
    void constraintViolationFromTheDatabase_doesNotLeakTableOrConstraintNames() {
        ResponseEntity<ErrorResponse> response = handler.handleDataIntegrity(new DataIntegrityViolationException(
                "could not execute statement; SQL [n/a]; constraint [PUBLIC.UK_USERS_EMAIL_INDEX_4 ON PUBLIC.USERS(EMAIL)]"));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        assertBody(response, "BE-901", "No fue posible procesar la solicitud con los datos enviados");
    }

    @Test
    void databaseFailure_isBE903WithGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleDataAccess(
                new QueryTimeoutException("select u.* from users u inner join employee_files f on f.user_id = u.id"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertBody(response, "BE-903", PROCESS_ERROR);
    }

    @Test
    void unexpectedException_isBE999WithGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(
                new IllegalStateException("NullPointer en UserServiceImpl.persist, columna DOCUMENT_NUMBER"),
                new MockHttpServletRequest("GET", "/api/v1/users/1"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertBody(response, "BE-999", PROCESS_ERROR);
    }

    /** El cuerpo es exactamente { codigo, mensaje }: no hay donde se cuele el texto de la excepcion. */
    private void assertBody(ResponseEntity<ErrorResponse> response, String code, String message) {
        Map<String, Object> body = response.getBody().getBody();
        assertEquals(2, body.size());
        assertEquals(code, body.get("codigo"));
        assertEquals(message, body.get("mensaje"));
        String text = body.toString().toLowerCase();
        assertFalse(text.contains("users") || text.contains("sql") || text.contains("constraint")
                || text.contains("serviceimpl"), "la respuesta expone detalle interno: " + text);
    }
}
