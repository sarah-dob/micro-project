package at.htl.model.menucategory;

import jakarta.validation.constraints.NotBlank;

public record MenuCategoryRequest(
        @NotBlank String name
) {
}
