package com.demo.restdemo.exception;

import java.util.Collections;
import java.util.List;

import com.demo.restdemo.response.ErrorDetail;

import lombok.Getter;

/**
 * Excepcion base del microservicio. Toda excepcion controlada lleva un {@link ErrorCode}
 * que define el codigo, el status HTTP y el mensaje generico que recibe el consumidor.
 *
 * <p><b>Importante:</b> {@link #getMessage()} es el detalle INTERNO del caso (ids, valores,
 * causa). Se escribe en el log y nunca viaja en la respuesta, asi que debe ser tan
 * especifico como haga falta para diagnosticar el problema.</p>
 */
@Getter
public abstract class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode errorCode;

    /** Campos invalidos a reportar al consumidor (solo validaciones de datos). */
    private final transient List<ErrorDetail> details;

    protected ApiException(ErrorCode errorCode, String internalDetail, List<ErrorDetail> details, Throwable cause) {
        super(internalDetail != null ? internalDetail : errorCode.getDescription(), cause);
        this.errorCode = errorCode;
        this.details = details != null ? details : Collections.<ErrorDetail>emptyList();
    }
}
