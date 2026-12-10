package com.demo.restdemo.exception;

/** La peticion es valida pero incumple una regla de negocio. El mensaje es detalle interno (solo log). */
public class BusinessException extends ApiException {

    private static final long serialVersionUID = 1L;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode, null, null, null);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode, message, null, null);
    }

    public BusinessException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, null, cause);
    }
}
