package at.htl.model.menuitem;

import java.math.BigDecimal;

public record MenuItemDTO(
        Long id,
        String name,
        BigDecimal price,
        Boolean available,
        Long categoryId
) {
}
