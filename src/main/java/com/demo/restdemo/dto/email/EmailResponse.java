package com.demo.restdemo.dto.email;

import java.time.LocalDateTime;
import java.util.List;

import com.demo.restdemo.entity.EmailStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmailResponse {

    private final Long id;
    private final List<String> to;
    private final List<String> cc;
    private final String subject;
    private final boolean html;
    private final EmailStatus status;
    // La causa tecnica de un envio fallido (email_logs.error_message) no se expone: es dato interno.
    private final LocalDateTime sentAt;
    private final LocalDateTime createdAt;
}
