package at.htl.workloads.area;

import at.htl.model.area.AreaDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AreaMapper {
    public AreaDTO toDto(Area area) {
        if (area == null) {
            return null;
        }

        return new AreaDTO(
                area.getId(),
                area.getName(),
                area.getSmokingAllowed()
        );
    }

    public Area toEntity(AreaDTO dto) {
        if (dto == null) {
            return null;
        }

        Area area = new Area();
        area.setId(dto.id());
        area.setName(dto.name());
        area.setSmokingAllowed(dto.smokingAllowed());

        return area;
    }

    public void updateEntity(Area area, AreaDTO dto) {
        area.setName(dto.name());
        area.setSmokingAllowed(dto.smokingAllowed());
    }
}
