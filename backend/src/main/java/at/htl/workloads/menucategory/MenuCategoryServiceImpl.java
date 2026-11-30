package at.htl.workloads.menucategory;

import at.htl.model.menucategory.MenuCategoryDTO;
import at.htl.model.menucategory.MenuCategoryRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject
;
import java.util.List;

@ApplicationScoped
@Transactional
public class MenuCategoryServiceImpl implements MenuCategoryService{

    private final MenuCategoryRepositoryImpl menuCategoryRepository;
    private final MenuCategoryMapper menuCategoryMapper;

    @Inject
    public MenuCategoryServiceImpl(MenuCategoryRepositoryImpl menuCategoryRepository, MenuCategoryMapper menuCategoryMapper) {
        this.menuCategoryRepository = menuCategoryRepository;
        this.menuCategoryMapper = menuCategoryMapper;
    }


    @Override
    public MenuCategoryDTO createMenuCategory(MenuCategoryRequest request) {
        MenuCategory category = new MenuCategory();
        category.setName(request.name());

        menuCategoryRepository.add(category);
        return menuCategoryMapper.toDto(category);
    }

    @Override
    public List<MenuCategoryDTO> getAllMenuCategories() {
        return menuCategoryRepository.findAll()
                .stream().map(menuCategoryMapper::toDto).toList();
    }

    @Override
    public MenuCategoryDTO getMenuCategory(Long id) {
        MenuCategory category = menuCategoryRepository.findById(id);
        return category == null ? null : menuCategoryMapper.toDto(category);
    }

    @Override
    public MenuCategoryDTO updateMenuCategory(
            Long id, MenuCategoryRequest request) {
        MenuCategory category = menuCategoryRepository.findById(id);
        if (category == null) return null;

        category.setName(request.name());

        menuCategoryRepository.update(category);
        return menuCategoryMapper.toDto(category);
    }

    @Override
    public void deleteMenuCategory(Long id) {
        menuCategoryRepository.deleteById(id);
    }

    @Override
    public MenuCategoryDTO getMenuCategoryByName(String name) {
        MenuCategory category = menuCategoryRepository.findByName(name);
        return category == null ? null : menuCategoryMapper.toDto(category);
    }

    @Override
    public List<Object[]> getMenuItemCountByCategory() {
        return menuCategoryRepository.findMenuItemCountByCategory();
    }
}
