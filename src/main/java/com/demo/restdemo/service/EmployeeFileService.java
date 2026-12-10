package com.demo.restdemo.service;

import com.demo.restdemo.dto.employeefile.EmployeeFileRequest;
import com.demo.restdemo.dto.employeefile.EmployeeFileResponse;

public interface EmployeeFileService {

    EmployeeFileResponse create(EmployeeFileRequest request);

    EmployeeFileResponse findById(Long id);

    EmployeeFileResponse findByFileNumber(String fileNumber);

    EmployeeFileResponse findByUserId(Long userId);
}
