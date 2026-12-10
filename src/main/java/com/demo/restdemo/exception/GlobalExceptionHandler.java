package com.demo.restdemo.exception;

import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Path;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mail.MailException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.demo.restdemo.response.ErrorDetail;
import com.demo.restdemo.response.ErrorResponse;
import com.demo.restdemo.validation.ValidationMessages;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import lombok.extern.slf4j.Slf4j;

/**
 * Punto unico donde cualquier excepcion se convierte en respuesta. Aqui se aplica la
 * regla de seguridad del servicio:
 *
 * <ul>
 *   <li><b>Al consumidor</b>: el codigo del catalogo y un mensaje generico. Nunca el mensaje
 *       de la excepcion, ni datos enviados, ni nombres de tablas, columnas o clases.</li>
 *   <li><b>Al log</b>: codigo, nombre del error, su descripcion y el detalle completo del
 *       caso, mas el stack trace cuando es un fallo interno. El traceId de la linea de log
 *       es el mismo que viaja en el header X-Trace-Id de la respuesta.</li>
 * </ul>
 *
 * <pre>
 * validacion de campos:  { "DE-400": [ { "campo": "mensaje", "otroCampo": "mensaje" } ] }
 * cualquier otra:        { "codigo": "BE-101", "mensaje": "mensaje generico" }
 * </pre>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // =====================================================================
    // Excepciones propias: el servicio ya eligio el codigo del catalogo
    // =====================================================================

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        logError(ex.getErrorCode(), ex.getMessage(), ex);
        return build(ex.getErrorCode(), ex.getDetails());
    }

    // =====================================================================
    // DE-400: validacion de datos
    // =====================================================================

    /** Campos del payload que no cumplen las anotaciones de validacion (@Valid @RequestBody). */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException ex) {
        List<ErrorDetail> details = new ArrayList<>();
        List<String> rules = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            details.add(new ErrorDetail(fieldError.getField(), fieldError.getDefaultMessage()));
            rules.add(fieldError.getField() + ":" + fieldError.getCode());
        }
        logError(ErrorCode.VALIDATION_ERROR, "reglas incumplidas (campo:regla) " + rules, null);
        return build(ErrorCode.VALIDATION_ERROR, details);
    }

    /** Parametros de ruta / query que no cumplen sus restricciones (@Validated en el controller). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<ErrorDetail> details = new ArrayList<>();
        List<String> rules = new ArrayList<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String field = lastNode(violation.getPropertyPath());
            details.add(new ErrorDetail(field, violation.getMessage()));
            rules.add(field + ":" + violation.getConstraintDescriptor().getAnnotation().annotationType()
                    .getSimpleName());
        }
        logError(ErrorCode.INVALID_PARAMETER, "reglas incumplidas (parametro:regla) " + rules, null);
        return build(ErrorCode.INVALID_PARAMETER, details);
    }

    /** JSON ilegible, tipo de dato incorrecto, valor de enum inexistente o campo desconocido. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        List<ErrorDetail> details = new ArrayList<>();

        if (cause instanceof UnrecognizedPropertyException) {
            UnrecognizedPropertyException upe = (UnrecognizedPropertyException) cause;
            details.add(new ErrorDetail(fieldPath(upe.getPath()), ValidationMessages.NOT_ALLOWED));
        } else if (cause instanceof InvalidFormatException) {
            InvalidFormatException ife = (InvalidFormatException) cause;
            details.add(new ErrorDetail(fieldPath(ife.getPath()), typeMessage(ife.getTargetType())));
        } else if (cause instanceof MismatchedInputException) {
            MismatchedInputException mie = (MismatchedInputException) cause;
            details.add(new ErrorDetail(fieldPath(mie.getPath()), typeMessage(mie.getTargetType())));
        }
        // El mensaje de Jackson nombra clases y valores internos: solo va al log.
        logError(ErrorCode.MALFORMED_PAYLOAD, ex.getMostSpecificCause().getMessage(), null);
        return build(ErrorCode.MALFORMED_PAYLOAD, details);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ErrorDetail detail = new ErrorDetail(ex.getName(), typeMessage(ex.getRequiredType()));
        logError(ErrorCode.INVALID_PARAMETER, "parametro '" + ex.getName() + "' con valor '" + ex.getValue()
                + "' no convertible a " + ex.getRequiredType(), null);
        return build(ErrorCode.INVALID_PARAMETER, Collections.singletonList(detail));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        ErrorDetail detail = new ErrorDetail(ex.getParameterName(), ValidationMessages.REQUIRED);
        logError(ErrorCode.MISSING_PARAMETER, "falta el parametro '" + ex.getParameterName() + "'", null);
        return build(ErrorCode.MISSING_PARAMETER, Collections.singletonList(detail));
    }

    // =====================================================================
    // Problemas de la peticion HTTP
    // =====================================================================

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {
        logError(ErrorCode.METHOD_NOT_ALLOWED, ex.getMethod() + " " + request.getRequestURI(), null);
        return build(ErrorCode.METHOD_NOT_ALLOWED, null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        logError(ErrorCode.UNSUPPORTED_MEDIA_TYPE, "Content-Type recibido: " + ex.getContentType(), null);
        return build(ErrorCode.UNSUPPORTED_MEDIA_TYPE, null);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFound(NoHandlerFoundException ex) {
        logError(ErrorCode.ENDPOINT_NOT_FOUND, ex.getHttpMethod() + " " + ex.getRequestURL(), null);
        return build(ErrorCode.ENDPOINT_NOT_FOUND, null);
    }

    // =====================================================================
    // Red de seguridad: errores de infraestructura que un servicio no haya traducido.
    // Sus mensajes traen SQL, tablas, restricciones y hosts: jamas se responden.
    // =====================================================================

    /** Una consulta que esperaba un unico registro devolvio mas de uno (datos duplicados). */
    @ExceptionHandler(IncorrectResultSizeDataAccessException.class)
    public ResponseEntity<ErrorResponse> handleIncorrectResultSize(IncorrectResultSizeDataAccessException ex) {
        logError(ErrorCode.NON_UNIQUE_RESULT, "se esperaba " + ex.getExpectedSize() + " registro(s) y la consulta"
                + " devolvio " + ex.getActualSize() + ": " + ex.getMessage(), ex);
        return build(ErrorCode.NON_UNIQUE_RESULT, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        logError(ErrorCode.DATA_INTEGRITY_VIOLATION, ex.getMostSpecificCause().getMessage(), ex);
        return build(ErrorCode.DATA_INTEGRITY_VIOLATION, null);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException ex) {
        logError(ErrorCode.DATA_ACCESS_ERROR, ex.getMostSpecificCause().getMessage(), ex);
        return build(ErrorCode.DATA_ACCESS_ERROR, null);
    }

    @ExceptionHandler(MailException.class)
    public ResponseEntity<ErrorResponse> handleMail(MailException ex) {
        logError(ErrorCode.EMAIL_SEND_ERROR, ex.getMessage(), ex);
        return build(ErrorCode.EMAIL_SEND_ERROR, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        logError(ErrorCode.INTERNAL_ERROR, request.getMethod() + " " + request.getRequestURI() + " - " + ex, ex);
        return build(ErrorCode.INTERNAL_ERROR, null);
    }

    // =====================================================================
    // Respuesta y log
    // =====================================================================

    /**
     * Unica via de salida de un error. Solo usa datos del catalogo: es imposible que un
     * mensaje de excepcion llegue al consumidor por aqui.
     * <ul>
     *   <li>Hay campos invalidos: {@code { "<codigo>": [ { campo: mensaje, ... } ] }}.</li>
     *   <li>Cualquier otro caso: {@code { "codigo": "<codigo>", "mensaje": "<generico>" }}.</li>
     * </ul>
     */
    private ResponseEntity<ErrorResponse> build(ErrorCode errorCode, List<ErrorDetail> details) {
        // Campos y mensajes ordenados: la respuesta es estable y sin mensajes repetidos.
        Map<String, TreeSet<String>> byField = new TreeMap<>();
        if (details != null) {
            for (ErrorDetail detail : details) {
                if (detail.getField() == null) {
                    continue; // no atribuible a un campo: se responde con codigo + mensaje
                }
                String message = detail.getMessage() != null ? detail.getMessage() : ValidationMessages.INVALID;
                byField.computeIfAbsent(detail.getField(), key -> new TreeSet<>()).add(message);
            }
        }
        ErrorResponse body;
        if (byField.isEmpty()) {
            body = ErrorResponse.of(errorCode.getCode(), errorCode.getPublicMessage());
        } else {
            Map<String, String> fieldErrors = new TreeMap<>();
            byField.forEach((field, messages) -> fieldErrors.put(field, String.join("; ", messages)));
            body = ErrorResponse.ofFields(errorCode.getCode(), fieldErrors);
        }
        return ResponseEntity.status(errorCode.getHttpStatus()).body(body);
    }

    /**
     * Linea de log con toda la informacion del error. Los fallos internos (5xx) van como
     * ERROR con stack trace; los errores atribuibles a la peticion (4xx), como WARN.
     */
    private void logError(ErrorCode errorCode, String detail, Throwable ex) {
        String pattern = "{} {} | {} | detalle: {}";
        if (errorCode.getHttpStatus().is5xxServerError()) {
            log.error(pattern, errorCode.getCode(), errorCode.name(), errorCode.getDescription(), sanitize(detail),
                    ex);
        } else {
            log.warn(pattern, errorCode.getCode(), errorCode.name(), errorCode.getDescription(), sanitize(detail));
        }
    }

    /** El detalle puede contener texto enviado por el cliente: sin saltos de linea no puede falsificar el log. */
    private String sanitize(String value) {
        return value == null ? null : value.replaceAll("[\\r\\n\\t]+", " ");
    }

    private String lastNode(Path path) {
        String name = null;
        for (Path.Node node : path) {
            name = node.getName();
        }
        return name;
    }

    /** Convierte la ruta de Jackson en la notacion del payload: {@code to[0]}, {@code items[0].name}. */
    private String fieldPath(List<JsonMappingException.Reference> path) {
        StringBuilder sb = new StringBuilder();
        for (JsonMappingException.Reference ref : path) {
            if (ref.getFieldName() != null) {
                if (sb.length() > 0) {
                    sb.append('.');
                }
                sb.append(ref.getFieldName());
            } else if (ref.getIndex() >= 0) {
                sb.append('[').append(ref.getIndex()).append(']');
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    /** Mensaje generico segun el tipo esperado; no revela clases ni la lista de valores aceptados. */
    private String typeMessage(Class<?> targetType) {
        if (targetType == null) {
            return ValidationMessages.INVALID;
        }
        boolean numericPrimitive = targetType.isPrimitive() && targetType != boolean.class
                && targetType != char.class;
        if (Number.class.isAssignableFrom(targetType) || numericPrimitive) {
            return ValidationMessages.NUMERIC;
        }
        if (Temporal.class.isAssignableFrom(targetType)) {
            return ValidationMessages.FORMAT;
        }
        return ValidationMessages.INVALID;
    }
}
