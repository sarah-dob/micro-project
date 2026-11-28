package at.htl.workloads.order;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class RestaurantOrderRepositoryImpl implements RestaurantOrderRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<RestaurantOrder> findAll() {
        return entityManager.createQuery("select o from RestaurantOrder o", RestaurantOrder.class)
                .getResultList();
    }

    @Override
    public RestaurantOrder findById(Long id) {
        return entityManager.find(RestaurantOrder.class, id);
    }

    @Override
    @Transactional
    public void add(RestaurantOrder restaurantOrder) {
        entityManager.persist(restaurantOrder);
    }

    @Override
    @Transactional
    public RestaurantOrder update(RestaurantOrder restaurantOrder) {
        return entityManager.merge(restaurantOrder);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        RestaurantOrder restaurantOrder = entityManager.find(RestaurantOrder.class, id);
        if (restaurantOrder != null){
            entityManager.remove(restaurantOrder);
        }
    }

    @Override
    public List<RestaurantOrder> findByTableId(Long tableId) {
        return entityManager
                .createQuery("select o from RestaurantOrder o where o.table.id = :tableId", RestaurantOrder.class)
                .setParameter("tableId", tableId)
                .getResultList();
    }

    @Override
    public List<RestaurantOrder> findByWaiterId(Long waiterId) {
        return entityManager
                .createQuery("select o from RestaurantOrder o where o.waiter.id = :waiterId", RestaurantOrder.class)
                .setParameter("waiterId", waiterId)
                .getResultList();
    }

    @Override
    public List<RestaurantOrder> findByCustomerId(Long customerId) {
        return entityManager
                .createQuery("select o from RestaurantOrder o where o.customer.id = :customerId", RestaurantOrder.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

    @Override
    public List<RestaurantOrder> findByStatus(OrderStatus status) {
        return entityManager
                .createQuery("select o from RestaurantOrder o where o.status = :status", RestaurantOrder.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<Object[]> findRevenueByWaiter(LocalDateTime from, LocalDateTime to, BigDecimal minimumRevenue) {
        return entityManager
                .createQuery("select o.waiter.id, o.waiter.firstName, o.waiter.lastName, " +
                                "SUM(i.quantity * i.unitPrice) " +
                                "from RestaurantOrder o join o.items i " +
                                "where o.createdAt >= :from and o.createdAt < :to " +
                                "group by o.waiter.id, o.waiter.firstName, o.waiter.lastName " +
                                "having SUM(i.quantity * i.unitPrice) >= :minimumRevenue", Object[].class)
                .setParameter("from", from)
                .setParameter("to", to)
                .setParameter("minimumRevenue", minimumRevenue)
                .getResultList();
    }
}
