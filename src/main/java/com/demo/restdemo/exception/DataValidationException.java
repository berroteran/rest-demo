package com.demo.restdemo.exception;

import java.util.List;

import com.demo.restdemo.response.ErrorDetail;

/** Datos invalidos detectados por el servicio (validaciones que no cubre Bean Validation). */
public class DataValidationException extends ApiException {

    private static final long serialVersionUID = 1L;

    public DataValidationException(ErrorCode errorCode, String message) {
        super(errorCode, message, null, null);
    }

    public DataValidationException(ErrorCode errorCode, String message, List<ErrorDetail> details) {
        super(errorCode, message, details, null);
    }
}
