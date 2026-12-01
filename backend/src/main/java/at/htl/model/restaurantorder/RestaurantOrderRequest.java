package at.htl.model.restaurantorder;

import at.htl.workloads.order.OrderStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RestaurantOrderRequest(
        LocalDateTime createdAt,
        @NotNull OrderStatus status,
        @NotNull Long tableId,
        @NotNull Long waiterId,
        Long customerId
) {
}
