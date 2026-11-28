package at.htl.workloads.customer;

import at.htl.model.customer.CustomerDTO;
import at.htl.model.customer.CustomerRequest;
import jakarta.enterprise.context.ApplicationScoped;

import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CustomerServiceImpl implements CustomerService{

    private final CustomerRepositoryImpl customerRepository;
    private final CustomerMapper customerMapper;

    @Inject
    public CustomerServiceImpl(CustomerRepositoryImpl customerRepository, CustomerMapper customerMapper){
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }


    @Override
    public CustomerDTO createCustomer(CustomerRequest request) {
        return null;
    }

    @Override
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream().map(customerMapper::toDto).toList();
    }

    @Override
    public CustomerDTO getCustomer(Long id) {
        return null;
    }

    @Override
    public CustomerDTO updateCustomer(Long id, CustomerRequest request) {
        return null;
    }

    @Override
    public void deleteCustomer(Long id) {

    }
}
