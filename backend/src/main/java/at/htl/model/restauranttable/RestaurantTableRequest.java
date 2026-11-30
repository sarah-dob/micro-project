package at.htl.model.restauranttable;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RestaurantTableRequest(
        @NotNull @Positive Integer tableNumber,
        @NotNull @Positive Integer seats,
        @NotNull Long areaId
) {}
