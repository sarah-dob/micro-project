package at.htl.workloads.menuitem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class MenuItemRepositoryImpl implements MenuItemRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<MenuItem> findAll() {
        return entityManager.createQuery("select m from MenuItem m", MenuItem.class)
                .getResultList();
    }

    @Override
    public MenuItem findById(Long id) {
        return entityManager.find(MenuItem.class, id);
    }

    @Override
    @Transactional
    public void add(MenuItem menuItem) {
        entityManager.persist(menuItem);
    }

    @Override
    @Transactional
    public MenuItem update(MenuItem menuItem) {
        return entityManager.merge(menuItem);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        MenuItem menuItem = entityManager.find(MenuItem.class, id);
        if (menuItem != null){
            entityManager.remove(menuItem);
        }
    }

    @Override
    public List<MenuItem> findByCategoryId(Long categoryId) {
        return entityManager
                .createQuery("select m from MenuItem m where m.category.id = :categoryId", MenuItem.class)
                .setParameter("categoryId", categoryId)
                .getResultList();
    }

    @Override
    public List<MenuItem> findByAvailable(Boolean available) {
        return entityManager
                .createQuery("select m from MenuItem m where m.available = :available", MenuItem.class)
                .setParameter("available", available)
                .getResultList();
    }

    @Override
    public List<MenuItem> findByPriceLessThan(BigDecimal price) {
        return entityManager
                .createQuery("select m from MenuItem m where m.price < :price", MenuItem.class)
                .setParameter("price", price)
                .getResultList();
    }

    @Override
    public List<Object[]> findPopularItems(Integer minimumQuantity) {
        return entityManager
                .createQuery("select m, SUM(oi.quantity) " +
                                "from MenuItem m join m.orderItems oi " +
                                "group by m " +
                                "having SUM(oi.quantity) >= :minimumQuantity " +
                                "order by SUM(oi.quantity) desc ", Object[].class)
                .setParameter("minimumQuantity", minimumQuantity)
                .getResultList();
    }
}
