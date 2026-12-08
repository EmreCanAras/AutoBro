package application.ports;

import domain.entities.Vehicle;
import java.util.List;

/**
 * Output Port: Defines the contract for Vehicle data persistence operations.
 */
public interface IVehicleRepository {

    /**
     * Retrieves a Vehicle by its unique raw String ID.
     * @param rawId The string representation of the VehicleId (e.g., "veh_12345678")
     * @return The Vehicle entity if found, or null if it does not exist
     */
    Vehicle findById(String rawId);

    /**
     * Saves a new Vehicle or updates an existing one (e.g., updating the plate number).
     * @param vehicle The Vehicle entity to persist
     * @return true if the operation was successful, false otherwise
     */
    boolean save(Vehicle vehicle);

    /**
     * Retrieves all registered vehicles belonging to a specific customer.
     * This is essential for the UI to display a list of vehicles for the user to choose from.
     * @param rawCustomerId The string representation of the CustomerId
     * @return A list of Vehicle entities owned by the customer
     */
    List<Vehicle> findByCustomerId(String rawCustomerId);
}