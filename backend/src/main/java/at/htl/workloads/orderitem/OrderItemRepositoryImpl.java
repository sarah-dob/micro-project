package at.htl.workloads.orderitem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import jakarta.inject.Inject
;
import java.util.List;

@ApplicationScoped
public class OrderItemRepositoryImpl implements OrderItemRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<OrderItem> findAll() {
        return entityManager.createQuery("select oi from OrderItem oi", OrderItem.class)
                .getResultList();
    }

    @Override
    public OrderItem findById(OrderItemId id) {
        return entityManager.find(OrderItem.class, id);
    }

    @Override
    public void add(OrderItem orderItem) {
        entityManager.persist(orderItem);
    }

    @Override
    public OrderItem update(OrderItem orderItem) {
        return entityManager.merge(orderItem);
    }

    @Override
    public void deleteById(OrderItemId id) {
        OrderItem orderItem = entityManager.find(OrderItem.class, id);
        if (orderItem != null){
            entityManager.remove(orderItem);
        }
    }

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return entityManager
                .createQuery("select oi from OrderItem oi where oi.order.id = :orderId", OrderItem.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }

    @Override
    public List<OrderItem> findByMenuItemId(Long menuItemId) {
        return entityManager
                .createQuery("select oi from OrderItem oi where oi.menuItem.id = :menuItemId", OrderItem.class)
                .setParameter("menuItemId", menuItemId)
                .getResultList();
    }
}
