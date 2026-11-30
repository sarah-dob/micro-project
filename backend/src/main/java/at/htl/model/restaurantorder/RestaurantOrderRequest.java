package at.htl.model.restaurantorder;

import at.htl.workloads.order.OrderStatus;

import java.time.LocalDateTime;

public record RestaurantOrderRequest(
        LocalDateTime createdAt,
        OrderStatus status,
        Long tableId,
        Long waiterId,
        Long customerId
) {
}
