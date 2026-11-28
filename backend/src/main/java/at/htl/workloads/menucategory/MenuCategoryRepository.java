package at.htl.workloads.menucategory;

import java.util.List;

public interface MenuCategoryRepository {

    List<MenuCategory> findAll();

    MenuCategory findById(Long id);

    void add(MenuCategory menuCategory);

    MenuCategory update(MenuCategory menuCategory);

    void deleteById(Long id);

    MenuCategory findByName(String name);

    List<Object[]> findMenuItemCountByCategory();
}
