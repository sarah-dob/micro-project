package at.htl.workloads.menuitem;

import java.math.BigDecimal;
import java.util.List;

public interface MenuItemRepository {

    List<MenuItem> findAll();

    MenuItem findById(Long id);

    void add(MenuItem menuItem);

    MenuItem update(MenuItem menuItem);

    void deleteById(Long id);

    List<MenuItem> findByCategoryId(Long categoryId);

    List<MenuItem> findByAvailable(Boolean available);

    List<MenuItem> findByPriceLessThan(BigDecimal price);

    List<Object[]> findPopularItems(Integer minimumQuantity);
}
