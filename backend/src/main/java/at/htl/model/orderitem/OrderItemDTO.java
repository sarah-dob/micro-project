package at.htl.model.orderitem;

import java.math.BigDecimal;

public record OrderItemDTO(
        Long orderId,
        Long menuItemId,
        Integer quantity,
        BigDecimal unitPrice,
        String note
) {
}
