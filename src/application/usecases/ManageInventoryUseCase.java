package application.usecases;

import application.ports.IInventoryRepository;
import domain.entities.InventoryItem;

/**
 * Use Case: Allows a Shop Owner (or Admin) to restock inventory items.
 * Ensures the stock quantities are safely increased and persisted.
 */
public class ManageInventoryUseCase {

    // Output Port
    private final IInventoryRepository inventoryRepo;

    // Constructor Injection
    public ManageInventoryUseCase(IInventoryRepository inventoryRepo) {
        this.inventoryRepo = inventoryRepo;
    }

    /**
     * Executes the inventory restocking process.
     * * @param rawItemId The ID of the inventory item to restock
     * @param amount    The quantity received from the supplier
     * @return The updated InventoryItem entity
     */
    public InventoryItem execute(String rawItemId, int amount) {

        // 1. Fetch the Inventory Item (Referential Integrity)
        InventoryItem item = inventoryRepo.findById(rawItemId);
        if (item == null) {
            throw new IllegalArgumentException("The specified inventory item could not be found.");
        }

        // 2. Execute Domain Logic (Encapsulated in the Entity)
        // The addStock method already validates that the amount is greater than zero
        item.addStock(amount);

        // 3. Persist the updated state
        boolean isSaved = inventoryRepo.save(item);
        if (!isSaved) {
            throw new RuntimeException("A critical error occurred while saving the updated inventory to the repository.");
        }

        // 4. Return the updated item
        return item;
    }
}