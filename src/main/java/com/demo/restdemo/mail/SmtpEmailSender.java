package com.demo.restdemo.mail;

import java.nio.charset.StandardCharsets;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.demo.restdemo.exception.CommunicationException;
import com.demo.restdemo.exception.ErrorCode;

/** Envio real por SMTP (app.mail.mode=smtp, valor por defecto). */
@Component
@ConditionalOnProperty(name = "app.mail.mode", havingValue = "smtp", matchIfMissing = true)
public class SmtpEmailSender implements EmailSender {

    private final JavaMailSender mailSender;
    private final String from;

    public SmtpEmailSender(JavaMailSender mailSender, @Value("${app.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public void send(EmailMessage message) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(message.getTo().toArray(new String[0]));
            if (message.getCc() != null && !message.getCc().isEmpty()) {
                helper.setCc(message.getCc().toArray(new String[0]));
            }
            helper.setSubject(message.getSubject());
            helper.setText(message.getBody(), message.isHtml());
            mailSender.send(mimeMessage);
        } catch (MailException | MessagingException ex) {
            // Servidor caido, timeout, autenticacion rechazada, direccion rechazada, etc.
            throw new CommunicationException(ErrorCode.EMAIL_SEND_ERROR, ex);
        }
    }
}
