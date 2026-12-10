package com.demo.restdemo.dto.email;

import java.util.List;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

import com.demo.restdemo.validation.ValidationMessages;

import lombok.Data;

@Data
public class EmailRequest {

    /** Entre 1 y 20 destinatarios. */
    @NotEmpty(message = ValidationMessages.REQUIRED)
    @Size(max = 20, message = ValidationMessages.LENGTH)
    private List<@NotBlank(message = ValidationMessages.REQUIRED)
            @Email(message = ValidationMessages.FORMAT) String> to;

    @Size(max = 20, message = ValidationMessages.LENGTH)
    private List<@NotBlank(message = ValidationMessages.REQUIRED)
            @Email(message = ValidationMessages.FORMAT) String> cc;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(max = 200, message = ValidationMessages.LENGTH)
    private String subject;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(max = 4000, message = ValidationMessages.LENGTH)
    private String body;

    /** true = el cuerpo es HTML; por defecto texto plano. */
    private boolean html;
}
