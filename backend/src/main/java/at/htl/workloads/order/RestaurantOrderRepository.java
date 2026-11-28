package at.htl.workloads.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface RestaurantOrderRepository {

    List<RestaurantOrder> findAll();

    RestaurantOrder findById(Long id);

    void add(RestaurantOrder restaurantOrder);

    RestaurantOrder update(RestaurantOrder restaurantOrder);

    void deleteById(Long id);

    List<RestaurantOrder> findByTableId(Long tableId);

    List<RestaurantOrder> findByWaiterId(Long waiterId);

    List<RestaurantOrder> findByCustomerId(Long customerId);

    List<RestaurantOrder> findByStatus(OrderStatus status);

    List<Object[]> findRevenueByWaiter(LocalDateTime from, LocalDateTime to, BigDecimal minimumRevenue);
}
