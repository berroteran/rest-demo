package com.demo.restdemo.dto.employeefile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.demo.restdemo.entity.ContractType;
import com.demo.restdemo.entity.EmployeeFileStatus;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmployeeFileResponse {

    private final Long id;
    private final String fileNumber;
    private final Long userId;
    private final String employeeName;
    private final String employeeEmail;
    private final String employeeDocumentNumber;
    private final String position;
    private final String department;
    private final LocalDate hireDate;
    private final BigDecimal salary;
    private final ContractType contractType;
    private final EmployeeFileStatus status;
    private final String notes;
    private final LocalDateTime createdAt;
}
