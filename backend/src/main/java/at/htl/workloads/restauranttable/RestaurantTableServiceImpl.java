package at.htl.workloads.restauranttable;

import at.htl.model.restauranttable.RestaurantTableDTO;
import at.htl.model.restauranttable.RestaurantTableRequest;
import at.htl.workloads.area.Area;
import at.htl.workloads.area.AreaRepository;
import at.htl.workloads.area.AreaRepositoryImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
@Transactional
public class RestaurantTableServiceImpl implements RestaurantTableService{

    private final RestaurantTableRepositoryImpl restaurantTableRepository;
    private final RestaurantTableMapper restaurantTableMapper;
    private final AreaRepositoryImpl areaRepository;

    @Inject
    public RestaurantTableServiceImpl(RestaurantTableRepositoryImpl restaurantTableRepository, RestaurantTableMapper restaurantTableMapper,
                                      AreaRepositoryImpl areaRepository) {
        this.restaurantTableRepository = restaurantTableRepository;
        this.restaurantTableMapper = restaurantTableMapper;
        this.areaRepository = areaRepository;
    }


    @Override
    public RestaurantTableDTO createTable(RestaurantTableRequest request) {
        Area area = areaRepository.findById(request.areaId());

        if (area == null) {
            throw new IllegalArgumentException("Bereich nicht gefunden");
        }

        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.tableNumber());
        table.setSeats(request.seats());
        table.setArea(area);

        restaurantTableRepository.add(table);
        return restaurantTableMapper.toDto(table);
    }

    @Override
    public List<RestaurantTableDTO> getAllTables() {
        return restaurantTableRepository.findAll()
                .stream().map(restaurantTableMapper::toDto).toList();
    }

    @Override
    public RestaurantTableDTO getTable(Long id) {
        RestaurantTable table = restaurantTableRepository.findById(id);
        return table == null ? null : restaurantTableMapper.toDto(table);
    }

    @Override
    public RestaurantTableDTO updateTable(Long id, RestaurantTableRequest request) {
        RestaurantTable table = restaurantTableRepository.findById(id);
        if (table == null) return null;

        Area area = areaRepository.findById(request.areaId());
        if (area == null) {
            throw new IllegalArgumentException("Bereich nicht gefunden");
        }

        table.setTableNumber(request.tableNumber());
        table.setSeats(request.seats());
        table.setArea(area);

        restaurantTableRepository.update(table);
        return restaurantTableMapper.toDto(table);
    }

    @Override
    public void deleteTable(Long id) {
        restaurantTableRepository.deleteById(id);
    }

    @Override
    public RestaurantTableDTO getTableByNumber(Integer tableNumber) {
        RestaurantTable table = restaurantTableRepository.findByTableNumber(tableNumber);
        return table == null ? null : restaurantTableMapper.toDto(table);
    }

    @Override
    public List<RestaurantTableDTO> getTablesByArea(Long areaId) {
        return restaurantTableRepository.findByAreaId(areaId)
                .stream().map(restaurantTableMapper::toDto).toList();
    }

    @Override
    public List<RestaurantTableDTO> getTablesWithMinimumSeats(Integer minimumSeats) {
        return restaurantTableRepository.findByMinimumSeats(minimumSeats)
                .stream().map(restaurantTableMapper::toDto).toList();
    }
}
