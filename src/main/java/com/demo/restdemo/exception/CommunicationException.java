package com.demo.restdemo.exception;

import java.util.List;

import com.demo.restdemo.response.ErrorDetail;

/** Fallo al comunicarse con un sistema externo (servidor SMTP, otro servicio, etc.). */
public class CommunicationException extends ApiException {

    private static final long serialVersionUID = 1L;

    public CommunicationException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, null, null, cause);
    }

    public CommunicationException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, null, cause);
    }

    public CommunicationException(ErrorCode errorCode, String message, List<ErrorDetail> details, Throwable cause) {
        super(errorCode, message, details, cause);
    }
}
