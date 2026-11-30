package at.htl.workloads.area;

import at.htl.model.area.AreaDTO;
import at.htl.model.area.AreaRequest;

import java.util.List;

public interface AreaService {
    AreaDTO createArea(AreaRequest request);
    List<AreaDTO> getAllAreas();
    AreaDTO getArea(Long id);
    AreaDTO updateArea(Long id, AreaRequest request);
    void deleteArea(Long id);
}
