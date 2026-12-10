package com.demo.restdemo.controller;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.restdemo.dto.email.EmailRequest;
import com.demo.restdemo.dto.email.EmailResponse;
import com.demo.restdemo.entity.EmailStatus;
import com.demo.restdemo.response.ApiResponse;
import com.demo.restdemo.response.PageResponse;
import com.demo.restdemo.validation.ValidationMessages;
import com.demo.restdemo.service.EmailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Correo", description = "Envio de correo y consulta de la bitacora de envios")
@Validated
@RestController
@RequestMapping("/api/v1/emails")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @Operation(summary = "Enviar un correo")
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<EmailResponse>> send(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Correo enviado correctamente", emailService.send(request)));
    }

    @Operation(summary = "Consultar un envio por id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmailResponse>> findById(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Registro encontrado", emailService.findById(id)));
    }

    @Operation(summary = "Listar la bitacora de envios, opcionalmente por estado")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<EmailResponse>>> search(
            @RequestParam(required = false) EmailStatus status,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = ValidationMessages.RANGE) int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = ValidationMessages.RANGE)
            @Max(value = 100, message = ValidationMessages.RANGE) int size) {
        return ResponseEntity.ok(ApiResponse.ok("Consulta realizada", emailService.search(status, page, size)));
    }
}
