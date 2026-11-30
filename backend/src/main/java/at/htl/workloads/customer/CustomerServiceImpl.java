package at.htl.workloads.customer;

import at.htl.model.customer.CustomerDTO;
import at.htl.model.customer.CustomerRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject
;
import java.util.List;

@ApplicationScoped
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepositoryImpl customerRepository;
    private final CustomerMapper customerMapper;

    @Inject
    public CustomerServiceImpl(CustomerRepositoryImpl customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override
    public CustomerDTO createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customerRepository.add(customer);
        return customerMapper.toDto(customer);
    }

    @Override
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream().map(customerMapper::toDto).toList();
    }

    @Override
    public CustomerDTO getCustomer(Long id) {
        Customer customer = customerRepository.findById(id);
        return customer == null ? null : customerMapper.toDto(customer);
    }

    @Override
    public CustomerDTO updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) return null;
        customerRepository.update(customer);
        return customerMapper.toDto(customer);
    }

    @Override
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
}
