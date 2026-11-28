package at.htl.workloads.orderitem;

import java.util.List;

public interface OrderItemRepository {

    List<OrderItem> findAll();

    OrderItem findById(OrderItemId id);

    void add(OrderItem orderItem);

    OrderItem update(OrderItem orderItem);

    void deleteById(OrderItemId id);

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByMenuItemId(Long menuItemId);
}
