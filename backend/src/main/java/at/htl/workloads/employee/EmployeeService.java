package at.htl.workloads.employee;

import at.htl.model.employee.EmployeeDTO;
import at.htl.model.employee.EmployeeRequest;

import java.math.BigDecimal;
import java.util.List;

public interface EmployeeService {
    EmployeeDTO createEmployee(EmployeeRequest request);
    List<EmployeeDTO> getAllEmployees();
    EmployeeDTO getEmployee(Long id);
    EmployeeDTO updateEmployee(Long id, EmployeeRequest request);
    void deleteEmployee(Long id);

    List<EmployeeDTO> getEmployeesByRole(EmployeeRole role);
    List<EmployeeDTO> getEmployeesByLastName(String lastName);
    List<EmployeeDTO> getEmployeesWithHourlyWageGreaterThan(BigDecimal wage);
}
