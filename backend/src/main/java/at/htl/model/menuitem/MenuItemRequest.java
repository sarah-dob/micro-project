package at.htl.model.menuitem;

import java.math.BigDecimal;

public record MenuItemRequest(
        String name,
        BigDecimal price,
        Boolean available,
        Long categoryId
) {
}
