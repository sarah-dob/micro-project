package at.htl.model.restauranttable;

public record RestaurantTableRequest(
        Integer tableNumber,
        Integer seats,
        Long areaId
) {}
