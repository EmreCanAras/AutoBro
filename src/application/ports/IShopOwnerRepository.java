package application.ports;

import domain.actors.ShopOwner;

/**
 * Output Port: Defines the contract for ShopOwner data persistence operations.
 * The Application layer uses this interface without knowing the underlying storage mechanism.
 */
public interface IShopOwnerRepository {

    /**
     * Retrieves a Shop Owner by their unique raw String ID.
     * * @param rawId The string representation of the OwnerId (e.g., "own_12345678")
     * @return The ShopOwner entity if found, or null if it does not exist
     */
    ShopOwner findById(String rawId);

    /**
     * Saves a new Shop Owner or updates an existing one in the repository.
     * * @param shopOwner The ShopOwner entity to persist
     * @return true if the operation was successful, false otherwise
     */
    boolean save(ShopOwner shopOwner);
}