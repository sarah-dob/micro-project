package at.htl.model.employee;

import at.htl.workloads.employee.EmployeeRole;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate hireDate,
        BigDecimal hourlyWage,
        EmployeeRole role
) {
}
