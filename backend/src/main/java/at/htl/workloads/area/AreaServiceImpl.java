package at.htl.workloads.area;

import at.htl.model.area.AreaDTO;
import at.htl.model.area.AreaRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
@Transactional
public class AreaServiceImpl implements AreaService{

    private final AreaRepositoryImpl areaRepository;
    private final AreaMapper areaMapper;

    @Inject
    public AreaServiceImpl(AreaRepositoryImpl areaRepository, AreaMapper areaMapper) {
        this.areaRepository = areaRepository;
        this.areaMapper = areaMapper;
    }


    @Override
    public AreaDTO createArea(AreaRequest request) {
        Area area = new Area();
        area.setName(request.name());
        area.setSmokingAllowed(Boolean.TRUE.equals(request.smokingAllowed()));

        areaRepository.add(area);
        return areaMapper.toDto(area);
    }

    @Override
    public List<AreaDTO> getAllAreas() {
        return areaRepository.findAll()
                .stream()
                .map(areaMapper::toDto)
                .toList();
    }

    @Override
    public AreaDTO getArea(Long id) {
        Area area = areaRepository.findById(id);
        return area == null ? null : areaMapper.toDto(area);
    }

    @Override
    public AreaDTO updateArea(Long id, AreaRequest request) {
        Area area = areaRepository.findById(id);

        if (area == null) return null;

        area.setName(request.name());
        area.setSmokingAllowed(Boolean.TRUE.equals(request.smokingAllowed()));

        areaRepository.update(area);
        return areaMapper.toDto(area);
    }

    @Override
    public void deleteArea(Long id) {
        areaRepository.deleteById(id);
    }
}
