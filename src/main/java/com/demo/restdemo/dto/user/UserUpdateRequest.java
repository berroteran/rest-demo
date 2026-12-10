package com.demo.restdemo.dto.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import com.demo.restdemo.validation.ValidationMessages;

import lombok.Data;

/** Datos modificables de un usuario. El username y el documento no se pueden cambiar. */
@Data
public class UserUpdateRequest {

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

    @Pattern(regexp = "^\\+?[0-9 -]{7,20}$", message = ValidationMessages.FORMAT)
    private String phone;
}
