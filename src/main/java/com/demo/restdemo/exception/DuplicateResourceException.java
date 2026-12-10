package com.demo.restdemo.exception;

/** Clave o registro duplicado. El mensaje es detalle interno (solo log): al consumidor nunca se le confirma que el dato existe. */
public class DuplicateResourceException extends ApiException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(ErrorCode errorCode) {
        super(errorCode, null, null, null);
    }

    public DuplicateResourceException(ErrorCode errorCode, String message) {
        super(errorCode, message, null, null);
    }

    public DuplicateResourceException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, null, null, cause);
    }
}
