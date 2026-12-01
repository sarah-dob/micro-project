package at.htl.workloads.orderitem;

import at.htl.model.orderitem.OrderItemDTO;
import at.htl.model.orderitem.OrderItemRequest;
import at.htl.workloads.menuitem.MenuItem;
import at.htl.workloads.menuitem.MenuItemRepositoryImpl;
import at.htl.workloads.order.RestaurantOrder;
import at.htl.workloads.order.RestaurantOrderRepositoryImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
@Transactional
public class OrderItemServiceImpl implements OrderItemService{

    private final OrderItemRepositoryImpl orderItemRepository;
    private final RestaurantOrderRepositoryImpl restaurantOrderRepository;
    private final MenuItemRepositoryImpl menuItemRepository;
    private final OrderItemMapper orderItemMapper;

    @Inject
    public OrderItemServiceImpl(OrderItemRepositoryImpl orderItemRepository, RestaurantOrderRepositoryImpl restaurantOrderRepository,
                                MenuItemRepositoryImpl menuItemRepository, OrderItemMapper orderItemMapper) {
        this.orderItemRepository = orderItemRepository;
        this.restaurantOrderRepository = restaurantOrderRepository;
        this.menuItemRepository = menuItemRepository;
        this.orderItemMapper = orderItemMapper;
    }


    @Override
    public OrderItemDTO createOrderItem(OrderItemRequest request) {
        RestaurantOrder order = restaurantOrderRepository.findById(request.orderId());
        MenuItem menuItem = menuItemRepository.findById(request.menuItemId());

        if (order == null || menuItem == null) {
            throw new IllegalArgumentException("Bestellung oder Gericht nicht gefunden");
        }

        OrderItemId id = new OrderItemId();
        id.setOrderId(request.orderId());
        id.setMenuItemId(request.menuItemId());

        OrderItem orderItem = new OrderItem();
        orderItem.setId(id);
        orderItem.setOrder(order);
        orderItem.setMenuItem(menuItem);
        orderItem.setQuantity(request.quantity());
        orderItem.setUnitPrice(request.unitPrice());
        orderItem.setNote(request.note());

        orderItemRepository.add(orderItem);
        return orderItemMapper.toDto(orderItem);
    }

    @Override
    public List<OrderItemDTO> getAllOrderItems() {
        return orderItemRepository.findAll()
                .stream().map(orderItemMapper::toDto).toList();
    }

    @Override
    public OrderItemDTO getOrderItem(Long orderId, Long menuItemId) {
        OrderItemId id = new OrderItemId();
        id.setOrderId(orderId);
        id.setMenuItemId(menuItemId);

        OrderItem orderItem = orderItemRepository.findById(id);
        return orderItem == null ? null : orderItemMapper.toDto(orderItem);
    }

    @Override
    public OrderItemDTO updateOrderItem(
            Long orderId, Long menuItemId, OrderItemRequest request) {

        OrderItemId id = new OrderItemId();
        id.setOrderId(orderId);
        id.setMenuItemId(menuItemId);

        OrderItem orderItem = orderItemRepository.findById(id);
        if (orderItem == null) return null;

        orderItem.setQuantity(request.quantity());
        orderItem.setUnitPrice(request.unitPrice());
        orderItem.setNote(request.note());

        orderItemRepository.update(orderItem);
        return orderItemMapper.toDto(orderItem);
    }

    @Override
    public void deleteOrderItem(Long orderId, Long menuItemId) {
        OrderItemId id = new OrderItemId();
        id.setOrderId(orderId);
        id.setMenuItemId(menuItemId);
        orderItemRepository.deleteById(id);
    }

    @Override
    public List<OrderItemDTO> getOrderItemsByOrder(Long orderId) {
        return orderItemRepository.findByOrderId(orderId)
                .stream().map(orderItemMapper::toDto).toList();
    }

    @Override
    public List<OrderItemDTO> getOrderItemsByMenuItem(Long menuItemId) {
        return orderItemRepository.findByMenuItemId(menuItemId)
                .stream().map(orderItemMapper::toDto).toList();
    }
}
