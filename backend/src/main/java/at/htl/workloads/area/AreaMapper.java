package at.htl.workloads.area;

import at.htl.model.area.AreaDTO;

public class AreaMapper {
    public static AreaDTO toDto(Area area) {
        if (area == null) {
            return null;
        }

        return new AreaDTO(
                area.getId(),
                area.getName(),
                area.getSmokingAllowed()
        );
    }

    public static Area toEntity(AreaDTO dto) {
        if (dto == null) {
            return null;
        }

        Area area = new Area();
        area.setId(dto.id());
        area.setName(dto.name());
        area.setSmokingAllowed(dto.smokingAllowed());

        return area;
    }

    public static void updateEntity(Area area, AreaDTO dto) {
        area.setName(dto.name());
        area.setSmokingAllowed(dto.smokingAllowed());
    }
}
