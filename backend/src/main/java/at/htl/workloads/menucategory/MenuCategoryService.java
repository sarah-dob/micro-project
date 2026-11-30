package at.htl.workloads.menucategory;

import at.htl.model.menucategory.MenuCategoryDTO;
import at.htl.model.menucategory.MenuCategoryRequest;

import java.util.List;

public interface MenuCategoryService {
    MenuCategoryDTO createMenuCategory(MenuCategoryRequest request);
    List<MenuCategoryDTO> getAllMenuCategories();
    MenuCategoryDTO getMenuCategory(Long id);
    MenuCategoryDTO updateMenuCategory(Long id, MenuCategoryRequest request);
    void deleteMenuCategory(Long id);

    MenuCategoryDTO getMenuCategoryByName(String name);
    List<Object[]> getMenuItemCountByCategory();
}
