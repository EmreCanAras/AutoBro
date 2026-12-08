package application.ports;

import domain.actors.Technician;
import java.util.List;

/**
 * Output Port: Defines the contract for Technician data persistence operations.
 */
public interface ITechnicianRepository {

    /**
     * Retrieves a Technician by their unique raw String ID.
     * * @param rawId The string representation of the TechnicianId (e.g., "tech_12345678")
     * @return The Technician entity if found, or null if it does not exist
     */
    Technician findById(String rawId);

    /**
     * Saves a new Technician or updates an existing one (e.g., changing availability status).
     * * @param technician The Technician entity to persist
     * @return true if the operation was successful, false otherwise
     */
    boolean save(Technician technician);

    /**
     * Retrieves all technicians associated with a specific shop.
     * Useful for the Shop Owner ERP functionalities.
     * * @param rawShopId The string representation of the ShopId
     * @return A list of technicians working in the specified shop
     */
    List<Technician> findByShopId(String rawShopId);
}