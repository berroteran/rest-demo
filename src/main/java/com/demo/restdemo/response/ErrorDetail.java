package com.demo.restdemo.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Un error puntual: que campo fallo y por que. */
@Getter
@AllArgsConstructor
public class ErrorDetail {

    /** Ruta del campo tal como viaja en el payload: {@code email}, {@code to[0]}, {@code items[0].name}. */
    private final String field;
    private final String message;
}
