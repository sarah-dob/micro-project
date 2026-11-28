package at.htl.workloads.restauranttable;

import java.util.List;

public interface RestaurantTableRepository {

    List<RestaurantTable> findAll();

    RestaurantTable findById(Long id);

    void add(RestaurantTable restaurantTable);

    RestaurantTable update(RestaurantTable restaurantTable);

    void deleteById(Long id);

    RestaurantTable findByTableNumber(Integer tableNumber);

    List<RestaurantTable> findByAreaId(Long areaId);

    List<RestaurantTable> findByMinimumSeats(Integer minimumSeats);
}
