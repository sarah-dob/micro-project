package at.htl.workloads.order;

import at.htl.model.restaurantorder.RestaurantOrderDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RestaurantOrderMapper {
    public RestaurantOrderDTO toDto(RestaurantOrder order) {
        if (order == null) return null;

        return new RestaurantOrderDTO(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getTable() != null
                        ? order.getTable().getId()
                        : null,
                order.getWaiter() != null
                        ? order.getWaiter().getId()
                        : null,
                order.getCustomer() != null
                        ? order.getCustomer().getId()
                        : null
        );
    }

    public void updateEntity(
            RestaurantOrder order,
            RestaurantOrderDTO dto) {

        order.setStatus(dto.status());
    }
}
