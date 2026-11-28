package at.htl.workloads.customer;

import java.util.List;

public interface CustomerRepository {

    List<Customer> findAll();

    Customer findById(Long id);

    void add(Customer customer);

    Customer update(Customer customer);

    void deleteById(Long id);

    List<Customer> findByEmail(String email);
}
