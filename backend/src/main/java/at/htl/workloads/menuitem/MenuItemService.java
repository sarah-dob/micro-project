package at.htl.workloads.menuitem;

import at.htl.model.menuitem.MenuItemDTO;
import at.htl.model.menuitem.MenuItemRequest;

import java.math.BigDecimal;
import java.util.List;

public interface MenuItemService {
    MenuItemDTO createMenuItem(MenuItemRequest request);
    List<MenuItemDTO> getAllMenuItems();
    MenuItemDTO getMenuItem(Long id);
    MenuItemDTO updateMenuItem(Long id, MenuItemRequest request);
    void deleteMenuItem(Long id);

    List<MenuItemDTO> getMenuItemsByCategory(Long categoryId);
    List<MenuItemDTO> getAvailableMenuItems();
    List<MenuItemDTO> getMenuItemsCheaperThan(BigDecimal price);
    List<Object[]> getPopularMenuItems(Integer minimumQuantity);
}
