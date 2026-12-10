package com.demo.restdemo.controller;

import java.net.URI;

import javax.validation.Valid;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.restdemo.dto.employeefile.EmployeeFileRequest;
import com.demo.restdemo.dto.employeefile.EmployeeFileResponse;
import com.demo.restdemo.response.ApiResponse;
import com.demo.restdemo.validation.ValidationMessages;
import com.demo.restdemo.service.EmployeeFileService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Expedientes", description = "Creacion y consulta de expedientes de empleado")
@Validated
@RestController
@RequestMapping("/api/v1/employee-files")
@RequiredArgsConstructor
public class EmployeeFileController {

    private final EmployeeFileService employeeFileService;

    @Operation(summary = "Crear el expediente de un empleado")
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeFileResponse>> create(@Valid @RequestBody EmployeeFileRequest request) {
        EmployeeFileResponse created = employeeFileService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/employee-files/" + created.getId()))
                .body(ApiResponse.created("Expediente creado correctamente", created));
    }

    @Operation(summary = "Consultar un expediente por id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeFileResponse>> findById(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Expediente encontrado", employeeFileService.findById(id)));
    }

    @Operation(summary = "Consultar un expediente por su numero (EXP-AAAA-NNNNNN)")
    @GetMapping("/number/{fileNumber}")
    public ResponseEntity<ApiResponse<EmployeeFileResponse>> findByFileNumber(
            @PathVariable @Pattern(regexp = "^EXP-[0-9]{4}-[0-9]{6}$", flags = Pattern.Flag.CASE_INSENSITIVE,
                    message = ValidationMessages.FORMAT) String fileNumber) {
        return ResponseEntity.ok(ApiResponse.ok("Expediente encontrado",
                employeeFileService.findByFileNumber(fileNumber)));
    }

    @Operation(summary = "Consultar el expediente de un usuario")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<EmployeeFileResponse>> findByUserId(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("Expediente encontrado", employeeFileService.findByUserId(userId)));
    }
}
