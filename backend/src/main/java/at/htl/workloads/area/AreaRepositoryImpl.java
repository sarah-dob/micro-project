package at.htl.workloads.area;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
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
    @Transactional
    public void add(Area area) {
        entityManager.persist(area);
    }

    @Override
    @Transactional
    public Area update(Area area) {
        return entityManager.merge(area);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Area area = entityManager.find(Area.class, id);
        if (area != null){
            entityManager.remove(area);
        }
    }

    @Override
    public List<Area> findByName(String name) {
        return entityManager.createQuery("select a from Area a where a.name = :name", Area.class)
                .setParameter("name", name)
                .getResultList();
    }
}
