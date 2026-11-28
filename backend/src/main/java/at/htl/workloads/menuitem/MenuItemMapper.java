package at.htl.workloads.menuitem;

import at.htl.model.menuitem.MenuItemDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MenuItemMapper {
    public MenuItemDTO toDto(MenuItem item) {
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

    public void updateEntity(
            MenuItem item,
            MenuItemDTO dto) {

        item.setName(dto.name());
        item.setPrice(dto.price());
        item.setAvailable(dto.available());
    }
}
