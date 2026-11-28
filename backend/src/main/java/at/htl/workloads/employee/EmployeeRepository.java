package at.htl.workloads.employee;

import java.math.BigDecimal;
import java.util.List;

public interface EmployeeRepository {

    List<Employee> findAll();

    Employee findById(Long id);

    void add(Employee employee);

    Employee update(Employee employee);

    void deleteById(Long id);


    List<Employee> findByRole(EmployeeRole role);

    List<Employee> findByLastName(String lastName);

    List<Employee> findByHourlyWageGreaterThan(BigDecimal wage);
}
