package infrastructure.repositories;

import application.ports.IInventoryRepository;
import application.ports.IRepairJobRepository;
import domain.entities.RepairJob;
import domain.entities.InventoryItem;
import domain.enums.RepairJobStatus;
import domain.valueobjects.*;

import java.util.List;
import java.util.stream.Collectors;

public class FileRepairJobRepositoryImpl extends AbstractFileRepository<RepairJob, String> implements IRepairJobRepository {

    private final IInventoryRepository inventoryRepository = new FileInventoryRepositoryImpl();

    public FileRepairJobRepositoryImpl() {
        super("database/repair_jobs.txt");
    }

    @Override
    protected RepairJob mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);

        RepairJobId id = new RepairJobId(parts[0]);
        ShopId shopId = new ShopId(parts[1]);
        VehicleId vehicleId = new VehicleId(parts[2]);
        String technicianId = parts[3].equals("null") ? null : parts[3];
        RepairJobStatus status = RepairJobStatus.valueOf(parts[4]);
        double laborFee = Double.parseDouble(parts[5]);

        RepairJob job = new RepairJob(id, vehicleId, shopId, technicianId, status, new java.util.ArrayList<>(), null, laborFee, parts[7]);

        // Reconstruct Used Parts (Skeleton objects for cost calculation)
        if (parts.length > 6 && !parts[6].isEmpty()) {
            String[] partData = parts[6].split(",");
            for (String p : partData) {
                job.addPart(inventoryRepository.findById(p));
            }
        }
        return job;
    }

    @Override
    protected String mapToText(RepairJob job) {
        // We store parts as ID:Price so we don't lose the historical price when the invoice is printed later
        String partsData = job.getUsedParts().stream()
                .map(p -> p.getId().getValue())
                .collect(Collectors.joining(","));

        return String.join(DELIMITER,
                job.getId().getValue(),
                job.getShopId().getValue(),
                job.getVehicleId().getValue(),
                job.getTechnicianId() != null ? job.getTechnicianId() : "null",
                job.getStatus().name(),
                String.valueOf(job.getLaborFee()),
                partsData,
                job.getCustomerComplaint());
    }

    @Override
    protected String getIdOf(RepairJob job) {
        return job.getId().getValue();
    }

    @Override
    public List<RepairJob> findByShopId(String rawShopId) {
        return findAll().stream()
                .filter(job -> job.getShopId().getValue().equals(rawShopId))
                .collect(Collectors.toList());
    }
}