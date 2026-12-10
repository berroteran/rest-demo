package com.demo.restdemo.response;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

/**
 * Formato estandar de TODA respuesta de error. Hay dos formas y solo dos:
 *
 * <p><b>1. Validacion de datos</b> (uno o mas campos invalidos): una unica clave con el
 * codigo y, dentro, un objeto {@code campo -> mensaje}.</p>
 * <pre>
 * {
 *   "DE-400": [
 *     {
 *       "email": "El campo no cumple formato",
 *       "to[0]": "El campo no puede quedar vacio"
 *     }
 *   ]
 * }
 * </pre>
 *
 * <p><b>2. Cualquier otra excepcion</b>: el codigo del catalogo y un mensaje generico.</p>
 * <pre>
 * {
 *   "codigo": "BE-101",
 *   "mensaje": "No fue posible procesar la solicitud con los datos enviados"
 * }
 * </pre>
 *
 * Ninguna de las dos formas lleva el motivo exacto del error: ese queda en el log.
 */
public final class ErrorResponse {

    public static final String CODE_KEY = "codigo";
    public static final String MESSAGE_KEY = "mensaje";

    private final Map<String, Object> body;

    private ErrorResponse(Map<String, Object> body) {
        this.body = body;
    }

    /** Forma 1: errores por campo. */
    public static ErrorResponse ofFields(String code, Map<String, String> fieldErrors) {
        return new ErrorResponse(Collections.<String, Object>singletonMap(code,
                Collections.singletonList(fieldErrors)));
    }

    /** Forma 2: codigo + mensaje. */
    public static ErrorResponse of(String code, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put(CODE_KEY, code);
        body.put(MESSAGE_KEY, message);
        return new ErrorResponse(body);
    }

    @JsonAnyGetter
    public Map<String, Object> getBody() {
        return body;
    }
}
