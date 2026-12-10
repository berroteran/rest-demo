package com.demo.restdemo.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * Catalogo unico de errores del microservicio.
 *
 * <p>Cada error tiene dos caras:</p>
 * <ul>
 *   <li><b>Lo que ve el consumidor</b>: el {@code code} y un {@code publicMessage} generico.
 *       El codigo no dice nada por si solo; solo lo entiende quien tiene este catalogo.</li>
 *   <li><b>Lo que queda en el log</b>: el codigo, el nombre de la constante, la
 *       {@code description} y el detalle concreto del caso (ids, valores, causa tecnica).</li>
 * </ul>
 *
 * <pre>
 *  DE-400   Data Exception: validacion del payload y de los parametros
 *  BE-1xx   Usuarios
 *  BE-2xx   Expedientes
 *  BE-3xx   Correo
 *  BE-9xx   Generales e infraestructura
 * </pre>
 *
 * Un codigo publicado no se reutiliza ni se renumera: los nuevos se agregan al final de su rango.
 */
@Getter
public enum ErrorCode {

    // ---------- DE-400: datos de entrada ----------
    VALIDATION_ERROR("DE-400", HttpStatus.BAD_REQUEST, PublicMessage.INVALID_DATA,
            "Uno o mas campos del payload no cumplen las validaciones"),
    MALFORMED_PAYLOAD("DE-400", HttpStatus.BAD_REQUEST, PublicMessage.INVALID_DATA,
            "El cuerpo no se puede leer: JSON mal formado, tipo de dato incorrecto o campo desconocido"),
    INVALID_PARAMETER("DE-400", HttpStatus.BAD_REQUEST, PublicMessage.INVALID_DATA,
            "Un parametro de ruta o de consulta no cumple su validacion"),
    MISSING_PARAMETER("DE-400", HttpStatus.BAD_REQUEST, PublicMessage.INVALID_DATA,
            "Falta un parametro obligatorio"),

    // ---------- BE-1xx: usuarios ----------
    USER_USERNAME_DUPLICATED("BE-100", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "Ya existe un usuario con ese username"),
    USER_EMAIL_DUPLICATED("BE-101", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "Ya existe un usuario con ese correo"),
    USER_DOCUMENT_DUPLICATED("BE-102", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "Ya existe un usuario con ese numero de documento"),
    USER_NOT_FOUND("BE-103", HttpStatus.NOT_FOUND, PublicMessage.NOT_FOUND,
            "No existe el usuario solicitado"),
    USER_INACTIVE("BE-104", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "El usuario esta inactivo y la operacion exige un usuario activo"),
    USER_HAS_EMPLOYEE_FILE("BE-105", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "El usuario tiene un expediente asociado y no puede eliminarse"),
    USER_SAVE_ERROR("BE-106", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Error de base de datos al grabar el usuario"),
    USER_DELETE_ERROR("BE-107", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Error de base de datos al eliminar el usuario"),

    // ---------- BE-2xx: expedientes ----------
    EMPLOYEE_FILE_NUMBER_DUPLICATED("BE-200", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "Ya existe un expediente con ese numero"),
    EMPLOYEE_FILE_USER_DUPLICATED("BE-201", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "El usuario ya tiene un expediente"),
    EMPLOYEE_FILE_NOT_FOUND("BE-202", HttpStatus.NOT_FOUND, PublicMessage.NOT_FOUND,
            "No existe el expediente solicitado"),
    EMPLOYEE_FILE_SAVE_ERROR("BE-203", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Error de base de datos al insertar el expediente"),

    // ---------- BE-3xx: correo ----------
    EMAIL_SEND_ERROR("BE-300", HttpStatus.BAD_GATEWAY, PublicMessage.UNAVAILABLE,
            "El servidor de correo rechazo el envio o no respondio"),
    EMAIL_NOT_FOUND("BE-301", HttpStatus.NOT_FOUND, PublicMessage.NOT_FOUND,
            "No existe el registro de correo solicitado"),
    EMAIL_LOG_SAVE_ERROR("BE-302", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Error de base de datos al grabar la bitacora de correo"),

    // ---------- BE-9xx: generales e infraestructura ----------
    BUSINESS_RULE_VIOLATION("BE-900", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "La operacion incumple una regla de negocio"),
    DATA_INTEGRITY_VIOLATION("BE-901", HttpStatus.UNPROCESSABLE_ENTITY, PublicMessage.UNPROCESSABLE,
            "La base de datos rechazo la operacion por una restriccion (clave unica o llave foranea)"),
    NON_UNIQUE_RESULT("BE-902", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Una consulta que esperaba un unico registro devolvio una cantidad distinta (datos duplicados)"),
    DATA_ACCESS_ERROR("BE-903", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Error de acceso a la base de datos"),
    COMMUNICATION_ERROR("BE-904", HttpStatus.BAD_GATEWAY, PublicMessage.UNAVAILABLE,
            "Fallo la comunicacion con un servicio externo"),
    ENDPOINT_NOT_FOUND("BE-905", HttpStatus.NOT_FOUND, PublicMessage.NOT_FOUND,
            "La ruta solicitada no existe en el servicio"),
    METHOD_NOT_ALLOWED("BE-906", HttpStatus.METHOD_NOT_ALLOWED, PublicMessage.NOT_SUPPORTED,
            "El metodo HTTP no esta soportado para esa ruta"),
    UNSUPPORTED_MEDIA_TYPE("BE-907", HttpStatus.UNSUPPORTED_MEDIA_TYPE, PublicMessage.NOT_SUPPORTED,
            "El Content-Type de la peticion no esta soportado"),
    INTERNAL_ERROR("BE-999", HttpStatus.INTERNAL_SERVER_ERROR, PublicMessage.PROCESS_ERROR,
            "Error no controlado");

    /** Codigo que viaja en la respuesta. */
    private final String code;

    private final HttpStatus httpStatus;

    /** Mensaje generico que viaja en la respuesta (siempre uno de {@link PublicMessage}). */
    private final String publicMessage;

    /** Significado real del error. Solo para el log y para este catalogo; nunca se responde. */
    private final String description;

    ErrorCode(String code, HttpStatus httpStatus, String publicMessage, String description) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.publicMessage = publicMessage;
        this.description = description;
    }
}
