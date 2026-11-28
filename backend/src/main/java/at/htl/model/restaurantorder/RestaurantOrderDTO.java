package at.htl.model.restaurantorder;

import at.htl.workloads.order.OrderStatus;

import java.time.LocalDateTime;

public record RestaurantOrderDTO(
        Long id,
        LocalDateTime createdAt,
        OrderStatus status,
        Long tableId,
        Long waiterId,
        Long customerId
) {
}
