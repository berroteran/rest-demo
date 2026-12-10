package com.demo.restdemo.exception;

/** Fallo al grabar o leer en la base de datos. */
public class DataPersistenceException extends ApiException {

    private static final long serialVersionUID = 1L;

    public DataPersistenceException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, null, null, cause);
    }

    public DataPersistenceException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, null, cause);
    }
}
