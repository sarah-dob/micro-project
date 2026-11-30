package at.htl.workloads.employee;

import at.htl.model.employee.EmployeeDTO;
import at.htl.model.employee.EmployeeRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject
;
import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
@Transactional
public class EmployeeServiceImpl implements EmployeeService{

    private final EmployeeRepositoryImpl employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Inject
    public EmployeeServiceImpl(EmployeeRepositoryImpl employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }


    @Override
    public EmployeeDTO createEmployee(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setPhone(request.phone());
        employee.setHireDate(request.hireDate());
        employee.setHourlyWage(request.hourlyWage());
        employee.setRole(request.role());

        employeeRepository.add(employee);
        return employeeMapper.toDto(employee);
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(employeeMapper::toDto)
                .toList();
    }

    @Override
    public EmployeeDTO getEmployee(Long id) {
        Employee employee = employeeRepository.findById(id);
        return employee == null ? null : employeeMapper.toDto(employee);
    }

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id);

        if (employee == null) return null;

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setPhone(request.phone());
        employee.setHireDate(request.hireDate());
        employee.setHourlyWage(request.hourlyWage());
        employee.setRole(request.role());

        employeeRepository.update(employee);
        return employeeMapper.toDto(employee);
    }

    @Override
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }

    @Override
    public List<EmployeeDTO> getEmployeesByRole(EmployeeRole role) {
        return employeeRepository.findByRole(role)
                .stream().map(employeeMapper::toDto).toList();
    }

    @Override
    public List<EmployeeDTO> getEmployeesByLastName(String lastName) {
        return employeeRepository.findByLastName(lastName)
                .stream().map(employeeMapper::toDto).toList();
    }

    @Override
    public List<EmployeeDTO> getEmployeesWithHourlyWageGreaterThan(BigDecimal wage) {
        return employeeRepository.findByHourlyWageGreaterThan(wage)
                .stream().map(employeeMapper::toDto).toList();
    }
}
