package com.demo.restdemo.service;

import com.demo.restdemo.dto.email.EmailRequest;
import com.demo.restdemo.dto.email.EmailResponse;
import com.demo.restdemo.entity.EmailStatus;
import com.demo.restdemo.response.PageResponse;

public interface EmailService {

    EmailResponse send(EmailRequest request);

    EmailResponse findById(Long id);

    PageResponse<EmailResponse> search(EmailStatus status, int page, int size);
}
