package at.htl.model.menuitem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record MenuItemRequest(
        @NotBlank String name,
        @NotNull @PositiveOrZero BigDecimal price,
        Boolean available,
        @NotNull Long categoryId
) {
}
