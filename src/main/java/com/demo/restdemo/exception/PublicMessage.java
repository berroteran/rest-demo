package com.demo.restdemo.exception;

/**
 * Los UNICOS textos que puede recibir quien consume el servicio cuando hay un error.
 *
 * <p>Son genericos a proposito: describen la naturaleza del problema, nunca el motivo
 * exacto. No confirman si un registro existe, no nombran tablas, columnas ni consultas,
 * y no repiten los datos enviados. El motivo exacto se identifica con el codigo del
 * catalogo ({@link ErrorCode}) y queda escrito, con todo el detalle, en el log.</p>
 */
public final class PublicMessage {

    /** 400 - el payload o los parametros no se pueden interpretar. */
    public static final String INVALID_DATA = "La solicitud contiene datos que no son validos";

    /** 422 - los datos son legibles pero la operacion no procede (regla de negocio, duplicado...). */
    public static final String UNPROCESSABLE = "No fue posible procesar la solicitud con los datos enviados";

    /** 404 */
    public static final String NOT_FOUND = "No se encontro el recurso solicitado";

    /** 405 / 415 */
    public static final String NOT_SUPPORTED = "La operacion solicitada no esta soportada";

    /** 500 - cualquier fallo interno (base de datos, error inesperado). */
    public static final String PROCESS_ERROR = "Tenemos un problema en el proceso de esta solicitud";

    /** 502 - fallo al comunicarse con un sistema externo. */
    public static final String UNAVAILABLE = "No fue posible completar la solicitud en este momento, intente mas tarde";

    private PublicMessage() {
    }
}
