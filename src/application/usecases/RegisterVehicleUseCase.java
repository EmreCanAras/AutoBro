package application.usecases;

import application.ports.ICustomerRepository;
import application.ports.IVehicleRepository;
import domain.actors.Customer;
import domain.entities.Vehicle;
import domain.valueobjects.CustomerId;

/**
 * Use Case: Allows a Customer to register a new vehicle to their account.
 */
public class RegisterVehicleUseCase {

    private final IVehicleRepository vehicleRepo;
    private final ICustomerRepository customerRepo;

    public RegisterVehicleUseCase(IVehicleRepository vehicleRepo, ICustomerRepository customerRepo) {
        this.vehicleRepo = vehicleRepo;
        this.customerRepo = customerRepo;
    }

    public Vehicle execute(String rawCustomerId, String plate, String brand) {
        // 1. Verify Customer exists
        Customer owner = customerRepo.findById(rawCustomerId);
        if (owner == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        // 2. Create the Domain Entity (ID is auto-generated inside)
        Vehicle newVehicle = new Vehicle(owner.getId(), plate, brand);

        // 3. Persist the vehicle
        boolean isSaved = vehicleRepo.save(newVehicle);
        if (!isSaved) {
            throw new RuntimeException("Failed to save the vehicle to the database.");
        }

        return newVehicle;
    }
}