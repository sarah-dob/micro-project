package at.htl.workloads.area;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AreaRepositoryImpl implements AreaRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<Area> findAll() {
        return entityManager.createQuery("select a from Area a", Area.class)
                .getResultList();
    }

    @Override
    public Area findById(Long id) {
        return entityManager.find(Area.class, id);
    }

    @Override
    public void add(Area area) {
        entityManager.persist(area);
    }

    @Override
    public Area update(Area area) {
        var merged = entityManager.merge(area);
        entityManager.flush();
        return merged;
    }

    @Override
    public void deleteById(Long id) {
        Area area = entityManager.find(Area.class, id);
        if (area != null){
            entityManager.remove(area);
            entityManager.flush();
        }
    }

    @Override
    public List<Area> findByName(String name) {
        return entityManager.createQuery("select a from Area a where a.name = :name", Area.class)
                .setParameter("name", name)
                .getResultList();
    }
}
