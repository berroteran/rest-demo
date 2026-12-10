package com.demo.restdemo.mail;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

/** Correo listo para enviar, independiente del mecanismo de envio. */
@Getter
@Builder
public class EmailMessage {

    private final List<String> to;
    private final List<String> cc;
    private final String subject;
    private final String body;
    private final boolean html;
}
