package at.htl.workloads.menuitem;

import at.htl.model.menuitem.MenuItemDTO;

public class MenuItemMapper {
    public static MenuItemDTO toDto(MenuItem item) {
        if (item == null) return null;

        return new MenuItemDTO(
                item.getId(),
                item.getName(),
                item.getPrice(),
                item.getAvailable(),
                item.getCategory() != null
                        ? item.getCategory().getId()
                        : null
        );
    }

    public static void updateEntity(
            MenuItem item,
            MenuItemDTO dto) {

        item.setName(dto.name());
        item.setPrice(dto.price());
        item.setAvailable(dto.available());
    }
}
