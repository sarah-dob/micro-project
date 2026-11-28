package at.htl.workloads.customer;

import at.htl.model.customer.CustomerDTO;
import at.htl.model.customer.CustomerRequest;

import java.util.List;

public interface CustomerService {

    CustomerDTO createCustomer(CustomerRequest request);

    List<CustomerDTO> getAllCustomers();

    CustomerDTO getCustomer(Long id);

    CustomerDTO updateCustomer(Long id, CustomerRequest request);

    void deleteCustomer(Long id);
}
