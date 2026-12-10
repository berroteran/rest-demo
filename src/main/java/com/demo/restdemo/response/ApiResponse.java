package com.demo.restdemo.response;

import java.time.OffsetDateTime;

import lombok.Builder;
import lombok.Getter;

/** Formato estandar de toda respuesta exitosa. */
@Getter
@Builder
public class ApiResponse<T> {

    public static final String CODE_OK = "OK-200";
    public static final String CODE_CREATED = "OK-201";

    private final boolean success;
    private final String code;
    private final String message;
    private final T data;
    private final OffsetDateTime timestamp;

    public static <T> ApiResponse<T> ok(String message, T data) {
        return of(CODE_OK, message, data);
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return of(CODE_CREATED, message, data);
    }

    private static <T> ApiResponse<T> of(String code, String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .code(code)
                .message(message)
                .data(data)
                .timestamp(OffsetDateTime.now())
                .build();
    }
}
