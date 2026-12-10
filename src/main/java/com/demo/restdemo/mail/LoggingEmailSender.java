package com.demo.restdemo.mail;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Modo desarrollo (app.mail.mode=log): no se conecta a ningun servidor, solo escribe
 * el correo en el log. Permite probar el flujo completo sin tener un SMTP disponible.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "log")
public class LoggingEmailSender implements EmailSender {

    @Override
    public void send(EmailMessage message) {
        log.info("[MAIL-LOG] to={} cc={} subject='{}' html={} ({} caracteres)", message.getTo(), message.getCc(),
                message.getSubject(), message.isHtml(), message.getBody().length());
    }
}
