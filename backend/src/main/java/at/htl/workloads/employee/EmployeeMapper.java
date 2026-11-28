package at.htl.workloads.employee;

import at.htl.model.employee.EmployeeDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EmployeeMapper {
    public EmployeeDTO toDto(Employee employee) {
        if (employee == null) return null;

        return new EmployeeDTO(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getHireDate(),
                employee.getHourlyWage(),
                employee.getRole()
        );
    }

    public Employee toEntity(EmployeeDTO dto) {
        if (dto == null) return null;

        Employee employee = new Employee();
        employee.setId(dto.id());
        employee.setFirstName(dto.firstName());
        employee.setLastName(dto.lastName());
        employee.setEmail(dto.email());
        employee.setPhone(dto.phone());
        employee.setHireDate(dto.hireDate());
        employee.setHourlyWage(dto.hourlyWage());
        employee.setRole(dto.role());

        return employee;
    }

    public void updateEntity(Employee employee, EmployeeDTO dto) {
        employee.setFirstName(dto.firstName());
        employee.setLastName(dto.lastName());
        employee.setEmail(dto.email());
        employee.setPhone(dto.phone());
        employee.setHireDate(dto.hireDate());
        employee.setHourlyWage(dto.hourlyWage());
        employee.setRole(dto.role());
    }
}
