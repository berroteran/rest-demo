package com.demo.restdemo.service;

import com.demo.restdemo.dto.user.UserCreateRequest;
import com.demo.restdemo.dto.user.UserResponse;
import com.demo.restdemo.dto.user.UserUpdateRequest;
import com.demo.restdemo.entity.UserStatus;
import com.demo.restdemo.response.PageResponse;

public interface UserService {

    UserResponse create(UserCreateRequest request);

    UserResponse findById(Long id);

    PageResponse<UserResponse> search(UserStatus status, String search, int page, int size);

    UserResponse update(Long id, UserUpdateRequest request);

    UserResponse changeStatus(Long id, UserStatus status);

    void delete(Long id);
}
