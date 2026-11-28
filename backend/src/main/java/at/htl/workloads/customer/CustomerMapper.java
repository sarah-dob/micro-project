package at.htl.workloads.customer;

import at.htl.model.customer.CustomerDTO;

public class CustomerMapper {
    public static CustomerDTO toDto(Customer customer) {
        if (customer == null) return null;

        return new CustomerDTO(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getLoyaltyPoints(),
                customer.getRegisteredSince()
        );
    }

    public static Customer toEntity(CustomerDTO dto) {
        if (dto == null) return null;

        Customer customer = new Customer();
        customer.setId(dto.id());
        customer.setFirstName(dto.firstName());
        customer.setLastName(dto.lastName());
        customer.setEmail(dto.email());
        customer.setPhone(dto.phone());
        customer.setLoyaltyPoints(dto.loyaltyPoints());
        customer.setRegisteredSince(dto.registeredSince());

        return customer;
    }

    public static void updateEntity(Customer customer, CustomerDTO dto) {
        customer.setFirstName(dto.firstName());
        customer.setLastName(dto.lastName());
        customer.setEmail(dto.email());
        customer.setPhone(dto.phone());
        customer.setLoyaltyPoints(dto.loyaltyPoints());
        customer.setRegisteredSince(dto.registeredSince());
    }
}
