package com.demo.restdemo.validation;

/**
 * Mensajes de validacion que recibe el consumidor, uno por tipo de regla.
 *
 * <p>Dicen QUE tipo de regla incumple el campo, no la regla exacta (longitudes, expresion
 * regular, lista de valores aceptados...). La regla concreta queda en el log.</p>
 */
public final class ValidationMessages {

    public static final String REQUIRED = "El campo no puede quedar vacio";
    public static final String FORMAT = "El campo no cumple formato";
    public static final String NUMERIC = "El campo debe ser numerico";
    public static final String LENGTH = "El campo no cumple la longitud permitida";
    public static final String RANGE = "El campo esta fuera del rango permitido";
    public static final String INVALID = "El campo no es valido";
    public static final String NOT_ALLOWED = "El campo no esta permitido";

    private ValidationMessages() {
    }
}
