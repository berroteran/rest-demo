package com.demo.restdemo.controller;

import java.net.URI;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.restdemo.dto.user.UserCreateRequest;
import com.demo.restdemo.dto.user.UserResponse;
import com.demo.restdemo.dto.user.UserStatusRequest;
import com.demo.restdemo.dto.user.UserUpdateRequest;
import com.demo.restdemo.entity.UserStatus;
import com.demo.restdemo.response.ApiResponse;
import com.demo.restdemo.response.PageResponse;
import com.demo.restdemo.validation.ValidationMessages;
import com.demo.restdemo.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Usuarios", description = "CRUD de usuarios")
@Validated
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Crear un usuario")
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody UserCreateRequest request) {
        UserResponse created = userService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/users/" + created.getId()))
                .body(ApiResponse.created("Usuario creado correctamente", created));
    }

    @Operation(summary = "Consultar un usuario por id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> findById(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Usuario encontrado", userService.findById(id)));
    }

    @Operation(summary = "Listar usuarios con filtros opcionales y paginacion")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> search(
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = ValidationMessages.RANGE) int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = ValidationMessages.RANGE)
            @Max(value = 100, message = ValidationMessages.RANGE) int size) {
        return ResponseEntity.ok(ApiResponse.ok("Consulta realizada", userService.search(status, search, page, size)));
    }

    @Operation(summary = "Actualizar los datos de un usuario")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> update(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Usuario actualizado correctamente", userService.update(id, request)));
    }

    @Operation(summary = "Activar o inactivar un usuario")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> changeStatus(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long id,
            @Valid @RequestBody UserStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Estado actualizado correctamente",
                userService.changeStatus(id, request.getStatus())));
    }

    @Operation(summary = "Eliminar un usuario")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable @Positive(message = ValidationMessages.RANGE) Long id) {
        userService.delete(id);
        return ResponseEntity.ok(ApiResponse.<Void>ok("Usuario eliminado correctamente", null));
    }
}
