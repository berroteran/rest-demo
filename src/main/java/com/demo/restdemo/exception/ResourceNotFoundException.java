package com.demo.restdemo.exception;

/** No se encontro el dato solicitado. El mensaje es detalle interno (solo log). */
public class ResourceNotFoundException extends ApiException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(ErrorCode errorCode) {
        super(errorCode, null, null, null);
    }

    public ResourceNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message, null, null);
    }
}
