package at.htl.model.employee;

import at.htl.workloads.employee.EmployeeRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Email String email,
        String phone,
        LocalDate hireDate,
        @PositiveOrZero BigDecimal hourlyWage,
        @NotNull EmployeeRole role
) {}
