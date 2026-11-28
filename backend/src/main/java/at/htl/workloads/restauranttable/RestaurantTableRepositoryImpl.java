package at.htl.workloads.restauranttable;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class RestaurantTableRepositoryImpl implements RestaurantTableRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<RestaurantTable> findAll() {
        return entityManager.createQuery("select t from RestaurantTable t", RestaurantTable.class)
                .getResultList();
    }

    @Override
    public RestaurantTable findById(Long id) {
        return entityManager.find(RestaurantTable.class, id);
    }

    @Override
    @Transactional
    public void add(RestaurantTable restaurantTable) {
        entityManager.persist(restaurantTable);
    }

    @Override
    @Transactional
    public RestaurantTable update(RestaurantTable restaurantTable) {
        return entityManager.merge(restaurantTable);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        RestaurantTable restaurantTable = entityManager.find(RestaurantTable.class, id);
        if (restaurantTable != null){
            entityManager.remove(restaurantTable);
        }
    }

    @Override
    public RestaurantTable findByTableNumber(Integer tableNumber) {
        List<RestaurantTable> result = entityManager
                .createQuery("select t from RestaurantTable t where t.tableNumber = :tableNumber", RestaurantTable.class)
                .setParameter("tableNumber", tableNumber)
                .getResultList();

        return result.isEmpty() ? null : result.getFirst();
    }

    @Override
    public List<RestaurantTable> findByAreaId(Long areaId) {
        return entityManager
                .createQuery("select t from RestaurantTable t where t.area.id = :areaId", RestaurantTable.class)
                .setParameter("areaId", areaId)
                .getResultList();
    }

    @Override
    public List<RestaurantTable> findByMinimumSeats(Integer minimumSeats) {
        return entityManager
                .createQuery("select t from RestaurantTable t where t.seats >= :minimumSeats", RestaurantTable.class)
                .setParameter("minimumSeats", minimumSeats)
                .getResultList();
    }
}
