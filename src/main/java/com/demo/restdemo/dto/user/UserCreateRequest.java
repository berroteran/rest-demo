package com.demo.restdemo.dto.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import com.demo.restdemo.validation.ValidationMessages;

import lombok.Data;

@Data
public class UserCreateRequest {

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(min = 4, max = 30, message = ValidationMessages.LENGTH)
    @Pattern(regexp = "^[A-Za-z0-9._-]*$", message = ValidationMessages.FORMAT)
    private String username;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(max = 80, message = ValidationMessages.LENGTH)
    private String firstName;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(max = 80, message = ValidationMessages.LENGTH)
    private String lastName;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Email(message = ValidationMessages.FORMAT)
    @Size(max = 120, message = ValidationMessages.LENGTH)
    private String email;

    /** Entre 5 y 20 caracteres: letras, numeros o guion. */
    @NotBlank(message = ValidationMessages.REQUIRED)
    @Pattern(regexp = "^[A-Za-z0-9-]{5,20}$", message = ValidationMessages.FORMAT)
    private String documentNumber;

    @Pattern(regexp = "^\\+?[0-9 -]{7,20}$", message = ValidationMessages.FORMAT)
    private String phone;
}
