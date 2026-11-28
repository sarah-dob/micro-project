package at.htl.model.customer;

import java.time.LocalDate;

public record CustomerDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Integer loyaltyPoints,
        LocalDate registeredSince
) {
}
