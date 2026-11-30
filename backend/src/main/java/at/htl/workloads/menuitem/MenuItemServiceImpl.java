package at.htl.workloads.menuitem;

import at.htl.model.menuitem.MenuItemDTO;
import at.htl.model.menuitem.MenuItemRequest;
import at.htl.workloads.menucategory.MenuCategory;
import at.htl.workloads.menucategory.MenuCategoryRepositoryImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
@Transactional
public class MenuItemServiceImpl implements MenuItemService{

    private final MenuItemRepositoryImpl menuItemRepository;
    private final MenuCategoryRepositoryImpl menuCategoryRepository;
    private final MenuItemMapper menuItemMapper;

    @Inject
    public MenuItemServiceImpl(MenuItemRepositoryImpl menuItemRepository, MenuCategoryRepositoryImpl menuCategoryRepository,
                               MenuItemMapper menuItemMapper) {
        this.menuItemRepository = menuItemRepository;
        this.menuCategoryRepository = menuCategoryRepository;
        this.menuItemMapper = menuItemMapper;
    }

    @Override
    public MenuItemDTO createMenuItem(MenuItemRequest request) {
        MenuCategory category = menuCategoryRepository.findById(request.categoryId());

        if (category == null) {
            throw new IllegalArgumentException("Kategorie nicht gefunden");
        }

        MenuItem menuItem = new MenuItem();
        menuItem.setName(request.name());
        menuItem.setPrice(request.price());
        menuItem.setAvailable(request.available() == null || request.available());
        menuItem.setCategory(category);

        menuItemRepository.add(menuItem);
        return menuItemMapper.toDto(menuItem);
    }

    @Override
    public List<MenuItemDTO> getAllMenuItems() {
        return menuItemRepository.findAll()
                .stream().map(menuItemMapper::toDto).toList();
    }

    @Override
    public MenuItemDTO getMenuItem(Long id) {
        MenuItem menuItem = menuItemRepository.findById(id);
        return menuItem == null ? null : menuItemMapper.toDto(menuItem);
    }

    @Override
    public MenuItemDTO updateMenuItem(Long id, MenuItemRequest request) {
        MenuItem menuItem = menuItemRepository.findById(id);
        if (menuItem == null) return null;

        MenuCategory category = menuCategoryRepository.findById(request.categoryId());
        if (category == null) {
            throw new IllegalArgumentException("Kategorie nicht gefunden");
        }

        menuItem.setName(request.name());
        menuItem.setPrice(request.price());
        menuItem.setAvailable(request.available() == null || request.available());
        menuItem.setCategory(category);

        menuItemRepository.update(menuItem);
        return menuItemMapper.toDto(menuItem);
    }

    @Override
    public void deleteMenuItem(Long id) {
        menuItemRepository.deleteById(id);
    }

    @Override
    public List<MenuItemDTO> getMenuItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryId(categoryId)
                .stream().map(menuItemMapper::toDto).toList();
    }

    @Override
    public List<MenuItemDTO> getAvailableMenuItems() {
        return menuItemRepository.findByAvailable(true)
                .stream().map(menuItemMapper::toDto).toList();
    }

    @Override
    public List<MenuItemDTO> getMenuItemsCheaperThan(BigDecimal price) {
        return menuItemRepository.findByPriceLessThan(price)
                .stream().map(menuItemMapper::toDto).toList();
    }

    @Override
    public List<Object[]> getPopularMenuItems(Integer minimumQuantity) {
        return menuItemRepository.findPopularItems(minimumQuantity);
    }
}
