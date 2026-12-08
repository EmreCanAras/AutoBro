package application.ports;
import domain.entities.RepairJob;

import java.util.Arrays;
import java.util.List;

public interface IRepairJobRepository {

    boolean save(RepairJob repairJob);
    RepairJob findById(String id);

    List<RepairJob> findByShopId(String rawShopId);

    List<RepairJob> findAll();
}
