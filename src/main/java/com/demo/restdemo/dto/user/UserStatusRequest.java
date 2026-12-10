package com.demo.restdemo.dto.user;

import javax.validation.constraints.NotNull;

import com.demo.restdemo.entity.UserStatus;

import lombok.Data;

@Data
public class UserStatusRequest {

    @NotNull(message = com.demo.restdemo.validation.ValidationMessages.REQUIRED)
    private UserStatus status;
}
