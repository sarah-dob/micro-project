package at.htl.workloads.orderitem;

import at.htl.model.orderitem.OrderItemDTO;

public class OrderItemMapper {
    public static OrderItemDTO toDto(OrderItem orderItem) {
        if (orderItem == null) return null;

        return new OrderItemDTO(
                orderItem.getOrder() != null
                        ? orderItem.getOrder().getId()
                        : null,
                orderItem.getMenuItem() != null
                        ? orderItem.getMenuItem().getId()
                        : null,
                orderItem.getQuantity(),
                orderItem.getUnitPrice(),
                orderItem.getNote()
        );
    }

    public static void updateEntity(
            OrderItem orderItem,
            OrderItemDTO dto) {

        orderItem.setQuantity(dto.quantity());
        orderItem.setUnitPrice(dto.unitPrice());
        orderItem.setNote(dto.note());
    }
}
