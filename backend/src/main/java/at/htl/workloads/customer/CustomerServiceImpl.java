package at.htl.workloads.customer;

import at.htl.model.customer.CustomerDTO;
import at.htl.model.customer.CustomerRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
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
        apply(customer, request);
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
        apply(customer, request);
        customerRepository.update(customer);
        return customerMapper.toDto(customer);
    }

    @Override
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    private void apply(Customer customer, CustomerRequest request) {
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(blankToNull(request.email()));
        customer.setPhone(blankToNull(request.phone()));
        customer.setLoyaltyPoints(request.loyaltyPoints() == null ? 0 : request.loyaltyPoints());
        customer.setRegisteredSince(request.registeredSince());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
