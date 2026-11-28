package at.htl.workloads.area;

import java.util.List;

public interface AreaRepository {

    List<Area> findAll();

    Area findById(Long id);

    void add(Area area);

    Area update(Area area);

    void deleteById(Long id);

    List<Area> findByName(String name);
}
