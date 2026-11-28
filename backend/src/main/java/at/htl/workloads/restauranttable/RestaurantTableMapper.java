package at.htl.workloads.restauranttable;

import at.htl.model.restauranttable.RestaurantTableDTO;

public class RestaurantTableMapper {
    public static RestaurantTableDTO toDto(RestaurantTable table) {
        if (table == null) return null;

        return new RestaurantTableDTO(
                table.getId(),
                table.getTableNumber(),
                table.getSeats(),
                table.getArea() != null
                        ? table.getArea().getId()
                        : null
        );
    }

    public static void updateEntity(
            RestaurantTable table,
            RestaurantTableDTO dto) {

        table.setTableNumber(dto.tableNumber());
        table.setSeats(dto.seats());
    }
}
