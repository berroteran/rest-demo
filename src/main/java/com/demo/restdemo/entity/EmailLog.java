package com.demo.restdemo.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Bitacora de cada intento de envio de correo (enviado o fallido). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "email_logs")
public class EmailLog extends BaseEntity {

    /** Destinatarios separados por coma. */
    @Column(name = "recipients", nullable = false, length = 2000)
    private String recipients;

    @Column(name = "cc_recipients", length = 2000)
    private String ccRecipients;

    @Column(name = "subject", nullable = false, length = 200)
    private String subject;

    @Column(name = "body", nullable = false, length = 4000)
    private String body;

    @Column(name = "html", nullable = false)
    private boolean html;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private EmailStatus status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;
}
