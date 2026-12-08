package application.usecases;

import application.ports.IRepairJobRepository;
import application.ports.IShopOwnerRepository;
import application.ports.ITechnicianRepository;
import domain.entities.RepairJob;
import domain.actors.ShopOwner;
import domain.actors.Technician;
import domain.enums.RepairJobStatus;

/**
 * Use Case: Allows a Shop Owner to assign an available technician to a pending repair job.
 * Enforces authorization checks and state transitions for both the job and the technician.
 */
public class AssignTechnicianUseCase {

    // Output Ports
    private final IRepairJobRepository repairJobRepo;
    private final ITechnicianRepository technicianRepo;
    private final IShopOwnerRepository shopOwnerRepo;

    // Constructor Injection
    public AssignTechnicianUseCase(IRepairJobRepository repairJobRepo,
                                   ITechnicianRepository technicianRepo,
                                   IShopOwnerRepository shopOwnerRepo) {
        this.repairJobRepo = repairJobRepo;
        this.technicianRepo = technicianRepo;
        this.shopOwnerRepo = shopOwnerRepo;
    }

    /**
     * Executes the assignment process.
     * * @param rawShopOwnerId  The ID of the Shop Owner making the request
     * @param rawRepairJobId  The ID of the PENDING repair job
     * @param rawTechnicianId The ID of the technician being assigned
     * @return The updated RepairJob entity
     */
    public RepairJob execute(String rawShopOwnerId, String rawRepairJobId, String rawTechnicianId) {

        // 1. Fetch all required entities (Referential Integrity)
        ShopOwner owner = shopOwnerRepo.findById(rawShopOwnerId);
        if (owner == null) {
            throw new IllegalArgumentException("The specified Shop Owner could not be found.");
        }

        RepairJob targetJob = repairJobRepo.findById(rawRepairJobId);
        if (targetJob == null) {
            throw new IllegalArgumentException("The specified Repair Job could not be found.");
        }

        Technician targetTechnician = technicianRepo.findById(rawTechnicianId);
        if (targetTechnician == null) {
            throw new IllegalArgumentException("The specified Technician could not be found.");
        }

        // 2. Authorization Check (Domain Logic)
        // Ensure the owner actually owns the shop where the repair job is located
        if (!owner.isAuthorizedFor(targetJob.getShopId().getValue())) {
            throw new SecurityException("Unauthorized action: You can only assign technicians to jobs within your own shop.");
        }

        // 3. State Validations
        if (targetJob.getStatus() != RepairJobStatus.PENDING) {
            throw new IllegalStateException("Technicians can only be assigned to PENDING jobs. Current state: " + targetJob.getStatus());
        }

        if (!targetTechnician.isAvailable()) {
            throw new IllegalStateException("The selected technician is currently busy with another job.");
        }

        // 4. Execute Domain Logic (State Transitions)
        // Mark the technician as busy and assign them to the job
        targetTechnician.markAsBusy();
        targetJob.assignTechnician(targetTechnician.getId().getValue());

        // 5. Persist the updated entities via Output Ports
        boolean isJobSaved = repairJobRepo.save(targetJob);
        boolean isTechSaved = technicianRepo.save(targetTechnician);

        if (!isJobSaved || !isTechSaved) {
            // If one fails, we throw an error. (In a real DB, this would be wrapped in a Transaction)
            throw new RuntimeException("A critical error occurred while saving the assignment to the repository.");
        }

        // 6. Return the successfully updated job
        return targetJob;
    }
}