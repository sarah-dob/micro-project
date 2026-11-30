package at.htl.workloads.order;

import at.htl.model.restaurantorder.RestaurantOrderDTO;
import at.htl.model.restaurantorder.RestaurantOrderRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface RestaurantOrderService {
    RestaurantOrderDTO createOrder(RestaurantOrderRequest request);
    List<RestaurantOrderDTO> getAllOrders();
    RestaurantOrderDTO getOrder(Long id);
    RestaurantOrderDTO updateOrder(Long id, RestaurantOrderRequest request);
    void deleteOrder(Long id);

    List<RestaurantOrderDTO> getOrdersByTable(Long tableId);
    List<RestaurantOrderDTO> getOrdersByWaiter(Long waiterId);
    List<RestaurantOrderDTO> getOrdersByCustomer(Long customerId);
    List<RestaurantOrderDTO> getOrdersByStatus(OrderStatus status);

    List<Object[]> getRevenueByWaiter(
            LocalDateTime from, LocalDateTime to, BigDecimal minimumRevenue);
}
