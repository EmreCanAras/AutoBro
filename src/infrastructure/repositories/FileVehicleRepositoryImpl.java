package infrastructure.repositories;

import application.ports.IVehicleRepository;
import domain.entities.Vehicle;
import domain.valueobjects.CustomerId;
import domain.valueobjects.VehicleId;

import java.util.List;
import java.util.stream.Collectors;
//(Format: ID;OwnerId;Plate;Brand)
public class FileVehicleRepositoryImpl extends AbstractFileRepository<Vehicle, String> implements IVehicleRepository {

    public FileVehicleRepositoryImpl() {
        super("database/vehicles.txt");
    }

    @Override
    protected Vehicle mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);
        return new Vehicle(
                new VehicleId(parts[0]),
                new CustomerId(parts[1]),
                parts[2],
                parts[3]
        );
    }

    @Override
    protected String mapToText(Vehicle v) {
        return String.join(DELIMITER,
                v.getId().getValue(),
                v.getOwnerId().getValue(),
                v.getPlate(),
                v.getBrand());
    }

    @Override
    protected String getIdOf(Vehicle v) {
        return v.getId().getValue();
    }

    // to list of vehicles of a customer
    @Override
    public List<Vehicle> findByCustomerId(String rawCustomerId) {
        return findAll().stream()
                .filter(v -> v.getOwnerId().getValue().equals(rawCustomerId))
                .collect(Collectors.toList());
    }
}