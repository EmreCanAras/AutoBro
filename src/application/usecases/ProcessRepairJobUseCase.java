package application.usecases;

import application.ports.IInventoryRepository;
import application.ports.IRepairJobRepository;
import domain.entities.InventoryItem;
import domain.entities.RepairJob;
import domain.enums.RepairJobStatus;

/**
 * Use Case: Handles the active repair process by a technician.
 * Deducts used parts from the inventory (if any) and updates the RepairJob.
 * Maps perfectly to Sequence Diagram 2.1 in the architecture report.
 */
public class ProcessRepairJobUseCase {

    // Output Ports
    private final IRepairJobRepository repairJobRepo;
    private final IInventoryRepository inventoryRepo;

    // Constructor Injection
    public ProcessRepairJobUseCase(IRepairJobRepository repairJobRepo, IInventoryRepository inventoryRepo) {
        this.repairJobRepo = repairJobRepo;
        this.inventoryRepo = inventoryRepo;
    }

    /**
     * Executes the repair process and part deduction.
     * * @param rawJobId  The ID of the repair job being worked on
     * @param rawPartId The ID of the part used (can be null if no parts are needed)
     * @param quantity  The amount of the part used
     * @return The updated RepairJob entity
     */
    public RepairJob execute(String rawJobId, String rawPartId, int quantity) {

        // 1. Fetch the RepairJob (Referential Integrity)
        RepairJob currentJob = repairJobRepo.findById(rawJobId);
        if (currentJob == null) {
            throw new IllegalArgumentException("The specified repair job could not be found.");
        }

        // 2. Validate Job State
        // Only jobs that have a technician assigned can be processed
        if (currentJob.getStatus() == RepairJobStatus.PENDING ||
                currentJob.getStatus() == RepairJobStatus.COMPLETED ||
                currentJob.getStatus() == RepairJobStatus.CANCELLED) {
            throw new IllegalStateException("Cannot process a repair job in its current state: " + currentJob.getStatus());
        }

        // Auto-transition to IN_PROGRESS if it was just diagnosing or waiting for parts
        if (currentJob.getStatus() == RepairJobStatus.DIAGNOSING ||
                currentJob.getStatus() == RepairJobStatus.WAITING_FOR_PARTS) {
            currentJob.startRepair();
        }

        // 3. Handle Part Usage
        if (rawPartId != null && !rawPartId.trim().isEmpty()) {

            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero when adding a part.");
            }

            // Fetch the inventory item
            InventoryItem part = inventoryRepo.findById(rawPartId);
            if (part == null) {
                throw new IllegalArgumentException("The specified inventory item could not be found.");
            }

            // Domain Logic Execution: Deduct stock
            // IMPORTANT: If stock is insufficient, deductStock() will automatically throw an IllegalStateException.
            // This perfectly maps to the [alt - Insufficient Stock (Error)] flow in the Sequence Diagram!
            part.deductStock(quantity);

            // Add the part to the repair job's used parts list for accurate billing
            // We loop here so the total cost calculation correctly accounts for multiple units of the same part
            for (int i = 0; i < quantity; i++) {
                currentJob.addPart(part);
            }

            // Persist the updated inventory state
            inventoryRepo.save(part);

            // Note: In a real-world scenario, here we could also check if part.isCritical() is true
            // and trigger an event/notification to the ShopOwner to reorder.
        }

        // 4. Persist the updated RepairJob state
        boolean isJobSaved = repairJobRepo.save(currentJob);
        if (!isJobSaved) {
            throw new RuntimeException("A critical error occurred while saving the repair job to the repository.");
        }

        // 5. Return success response
        return currentJob;
    }
}