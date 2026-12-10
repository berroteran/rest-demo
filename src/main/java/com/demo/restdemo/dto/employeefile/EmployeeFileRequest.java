package com.demo.restdemo.dto.employeefile;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

import com.demo.restdemo.entity.ContractType;
import com.demo.restdemo.validation.ValidationMessages;

import lombok.Data;

@Data
public class EmployeeFileRequest {

    @NotNull(message = ValidationMessages.REQUIRED)
    @Positive(message = ValidationMessages.RANGE)
    private Long userId;

    /** Opcional, formato EXP-AAAA-NNNNNN. Si no se envia, el servicio genera el numero. */
    @Pattern(regexp = "^EXP-[0-9]{4}-[0-9]{6}$", message = ValidationMessages.FORMAT)
    private String fileNumber;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(max = 100, message = ValidationMessages.LENGTH)
    private String position;

    @NotBlank(message = ValidationMessages.REQUIRED)
    @Size(max = 100, message = ValidationMessages.LENGTH)
    private String department;

    /** No puede ser una fecha futura. */
    @NotNull(message = ValidationMessages.REQUIRED)
    @PastOrPresent(message = ValidationMessages.INVALID)
    private LocalDate hireDate;

    /** Mayor a cero, hasta 10 enteros y 2 decimales. */
    @NotNull(message = ValidationMessages.REQUIRED)
    @DecimalMin(value = "0.01", message = ValidationMessages.RANGE)
    @Digits(integer = 10, fraction = 2, message = ValidationMessages.RANGE)
    private BigDecimal salary;

    @NotNull(message = ValidationMessages.REQUIRED)
    private ContractType contractType;

    @Size(max = 1000, message = ValidationMessages.LENGTH)
    private String notes;
}
