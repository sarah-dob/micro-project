package at.htl.workloads.orderitem;

import at.htl.model.orderitem.OrderItemDTO;
import at.htl.model.orderitem.OrderItemRequest;

import java.util.List;

public interface OrderItemService {
    OrderItemDTO createOrderItem(OrderItemRequest request);
    List<OrderItemDTO> getAllOrderItems();
    OrderItemDTO getOrderItem(Long orderId, Long menuItemId);
    OrderItemDTO updateOrderItem(
            Long orderId, Long menuItemId, OrderItemRequest request);
    void deleteOrderItem(Long orderId, Long menuItemId);

    List<OrderItemDTO> getOrderItemsByOrder(Long orderId);
    List<OrderItemDTO> getOrderItemsByMenuItem(Long menuItemId);
}
