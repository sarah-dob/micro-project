package at.htl.model.orderitem;

import java.math.BigDecimal;

public record OrderItemRequest(
        Long orderId,
        Long menuItemId,
        Integer quantity,
        BigDecimal unitPrice,
        String note
) {
}
