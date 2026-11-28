package at.htl.model.restauranttable;

public record RestaurantTableDTO(
        Long id,
        Integer tableNumber,
        Integer seats,
        Long areaId
) {
}
