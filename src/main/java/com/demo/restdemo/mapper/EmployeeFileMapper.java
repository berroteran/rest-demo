package com.demo.restdemo.mapper;

import org.springframework.stereotype.Component;

import com.demo.restdemo.dto.employeefile.EmployeeFileResponse;
import com.demo.restdemo.entity.EmployeeFile;
import com.demo.restdemo.entity.User;

@Component
public class EmployeeFileMapper {

    public EmployeeFileResponse toResponse(EmployeeFile file) {
        User user = file.getUser();
        return EmployeeFileResponse.builder()
                .id(file.getId())
                .fileNumber(file.getFileNumber())
                .userId(user.getId())
                .employeeName(user.getFullName())
                .employeeEmail(user.getEmail())
                .employeeDocumentNumber(user.getDocumentNumber())
                .position(file.getPosition())
                .department(file.getDepartment())
                .hireDate(file.getHireDate())
                .salary(file.getSalary())
                .contractType(file.getContractType())
                .status(file.getStatus())
                .notes(file.getNotes())
                .createdAt(file.getCreatedAt())
                .build();
    }
}
