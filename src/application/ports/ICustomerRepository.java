package application.ports;

import domain.actors.Customer;

/**
 * Output Port: Defines the contract for Customer data persistence operations.
 * The Application layer uses this interface to abstract away the database details.
 */
public interface ICustomerRepository {

    /**
     * Retrieves a Customer by their unique raw String ID.
     * @param rawId The string representation of the CustomerId (e.g., "cmr_12345678")
     * @return The Customer entity if found, or null if it does not exist
     */
    Customer findById(String rawId);

    /**
     * Saves a new Customer or updates an existing one in the repository.
     * @param customer The Customer entity to persist
     * @return true if the operation was successful, false otherwise
     */
    boolean save(Customer customer);
}