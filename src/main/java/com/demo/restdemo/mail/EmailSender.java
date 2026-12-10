package com.demo.restdemo.mail;

import com.demo.restdemo.exception.CommunicationException;

/**
 * Puerto de salida para el envio de correo. El servicio de negocio no conoce el
 * mecanismo (SMTP, log, un proveedor HTTP...), solo este contrato.
 */
public interface EmailSender {

    /**
     * @throws CommunicationException si el correo no pudo entregarse al servidor
     */
    void send(EmailMessage message);
}
