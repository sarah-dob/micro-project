package at.htl.workloads.restauranttable;

import at.htl.model.restauranttable.RestaurantTableDTO;
import at.htl.model.restauranttable.RestaurantTableRequest;

import java.util.List;

public interface RestaurantTableService {
    RestaurantTableDTO createTable(RestaurantTableRequest request);
    List<RestaurantTableDTO> getAllTables();
    RestaurantTableDTO getTable(Long id);
    RestaurantTableDTO updateTable(Long id, RestaurantTableRequest request);
    void deleteTable(Long id);

    RestaurantTableDTO getTableByNumber(Integer tableNumber);
    List<RestaurantTableDTO> getTablesByArea(Long areaId);
    List<RestaurantTableDTO> getTablesWithMinimumSeats(Integer minimumSeats);
}
