package application.usecases;

import application.ports.IInventoryRepository;
import domain.entities.InventoryItem;
import domain.valueobjects.InventoryItemId;

import java.util.UUID;

public class AddNewInventoryItemUseCase {
    private final IInventoryRepository inventoryRepo;

    public AddNewInventoryItemUseCase(IInventoryRepository inventoryRepo) {
        this.inventoryRepo = inventoryRepo;
    }

    public InventoryItem execute(String name, int initialStock,int criticalLevel, double unitPrice) {

        InventoryItem newItem = new InventoryItem(
                name,
                initialStock,
                criticalLevel,
                unitPrice
        );

        boolean isSaved = inventoryRepo.save(newItem);
        if (!isSaved) {
            throw new RuntimeException("There was an error saving the new inventory item.");
        }

        return newItem;
    }
}