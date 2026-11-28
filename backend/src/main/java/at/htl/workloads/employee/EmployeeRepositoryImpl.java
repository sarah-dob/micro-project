package at.htl.workloads.employee;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class EmployeeRepositoryImpl implements EmployeeRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<Employee> findAll() {
        return entityManager.createQuery("select e from Employee e", Employee.class)
                .getResultList();
    }

    @Override
    public Employee findById(Long id) {
        return entityManager.find(Employee.class, id);
    }

    @Override
    @Transactional
    public void add(Employee employee) {
        entityManager.persist(employee);
    }

    @Override
    @Transactional
    public Employee update(Employee employee) {
        return entityManager.merge(employee);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Employee employee = entityManager.find(Employee.class, id);
        if (employee != null){
            entityManager.remove(employee);
        }
    }

    @Override
    public List<Employee> findByRole(EmployeeRole role) {
        return entityManager.createQuery("select e from Employee e where e.role = :role", Employee.class)
                .setParameter("role", role)
                .getResultList();
    }

    @Override
    public List<Employee> findByLastName(String lastName) {
        return entityManager.createQuery("select e from Employee e where e.lastName = :lastName", Employee.class)
                .setParameter("lastName", lastName)
                .getResultList();
    }

    @Override
    public List<Employee> findByHourlyWageGreaterThan(BigDecimal wage) {
        return entityManager.createQuery("select e from Employee e where e.hourlyWage = :wage", Employee.class)
                .setParameter("wage", wage)
                .getResultList();
    }
}
