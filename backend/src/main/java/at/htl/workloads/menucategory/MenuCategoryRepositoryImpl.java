package at.htl.workloads.menucategory;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MenuCategoryRepositoryImpl implements MenuCategoryRepository{

    @Inject
    EntityManager entityManager;

    @Override
    public List<MenuCategory> findAll() {
        return entityManager.createQuery("select c from MenuCategory c", MenuCategory.class)
                .getResultList();
    }

    @Override
    public MenuCategory findById(Long id) {
        return entityManager.find(MenuCategory.class, id);
    }

    @Override
    @Transactional
    public void add(MenuCategory menuCategory) {
        entityManager.persist(menuCategory);
    }

    @Override
    @Transactional
    public MenuCategory update(MenuCategory menuCategory) {
        return entityManager.merge(menuCategory);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        MenuCategory menuCategory = entityManager.find(MenuCategory.class, id);
        if (menuCategory != null){
            entityManager.remove(menuCategory);
        }
    }

    @Override
    public MenuCategory findByName(String name) {
        List<MenuCategory> result = entityManager
                .createQuery("select c from MenuCategory c where c.name = :name", MenuCategory.class)
                .setParameter("name", name)
                .getResultList();

        return result.isEmpty() ? null : result.getFirst();
    }

    @Override
    public List<Object[]> findMenuItemCountByCategory() {
        return entityManager.createQuery(
                "select c, COUNT(m) " +
                "from MenuCategory c " +
                "left join c.menuItems m " +
                "group by c", Object[].class)
                .getResultList();
    }
}
