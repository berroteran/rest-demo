package com.demo.restdemo.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Expediente de empleado. Cada usuario puede tener como maximo un expediente. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employee_files", uniqueConstraints = {
        @UniqueConstraint(name = "uk_employee_files_file_number", columnNames = "file_number"),
        @UniqueConstraint(name = "uk_employee_files_user", columnNames = "user_id")
})
public class EmployeeFile extends BaseEntity {

    @Column(name = "file_number", nullable = false, length = 20)
    private String fileNumber;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_employee_files_user"))
    private User user;

    @Column(name = "position", nullable = false, length = 100)
    private String position;

    @Column(name = "department", nullable = false, length = 100)
    private String department;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "salary", nullable = false, precision = 12, scale = 2)
    private BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false, length = 15)
    private ContractType contractType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private EmployeeFileStatus status;

    @Column(name = "notes", length = 1000)
    private String notes;
}
