package com.demo.restdemo.mapper;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.demo.restdemo.dto.email.EmailResponse;
import com.demo.restdemo.entity.EmailLog;

@Component
public class EmailMapper {

    private static final String SEPARATOR = ",";

    public EmailResponse toResponse(EmailLog emailLog) {
        return EmailResponse.builder()
                .id(emailLog.getId())
                .to(split(emailLog.getRecipients()))
                .cc(split(emailLog.getCcRecipients()))
                .subject(emailLog.getSubject())
                .html(emailLog.isHtml())
                .status(emailLog.getStatus())
                .sentAt(emailLog.getSentAt())
                .createdAt(emailLog.getCreatedAt())
                .build();
    }

    public String join(List<String> addresses) {
        return addresses == null || addresses.isEmpty() ? null : String.join(SEPARATOR, addresses);
    }

    private List<String> split(String addresses) {
        return StringUtils.hasText(addresses) ? Arrays.asList(addresses.split(SEPARATOR)) : null;
    }
}
