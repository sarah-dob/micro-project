package at.htl.workloads.menucategory;

import at.htl.model.menucategory.MenuCategoryDTO;

public class MenuCategoryMapper {
    public static MenuCategoryDTO toDto(MenuCategory category) {
        if (category == null) return null;

        return new MenuCategoryDTO(
                category.getId(),
                category.getName()
        );
    }

    public static MenuCategory toEntity(MenuCategoryDTO dto) {
        if (dto == null) return null;

        MenuCategory category = new MenuCategory();
        category.setId(dto.id());
        category.setName(dto.name());

        return category;
    }

    public static void updateEntity(
            MenuCategory category,
            MenuCategoryDTO dto) {

        category.setName(dto.name());
    }
}
