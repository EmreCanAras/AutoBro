package application.usecases;

import application.ports.IRepairJobRepository;
import application.ports.IShopOwnerRepository;
import domain.entities.RepairJob;
import domain.actors.ShopOwner;
import domain.enums.RepairJobStatus;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Use Case: Allows a Shop Owner to track all active repair jobs in their shop.
 * Enforces strict authorization to ensure owners only see their own shop's data.
 * Filters out completed or cancelled jobs to provide a clean ERP view.
 */
public class TrackActiveJobsUseCase {

    // Output Ports
    private final IRepairJobRepository repairJobRepo;
    private final IShopOwnerRepository shopOwnerRepo;

    // Constructor Injection
    public TrackActiveJobsUseCase(IRepairJobRepository repairJobRepo, IShopOwnerRepository shopOwnerRepo) {
        this.repairJobRepo = repairJobRepo;
        this.shopOwnerRepo = shopOwnerRepo;
    }

    /**
     * Executes the tracking process.
     * * @param rawShopOwnerId The ID of the Shop Owner making the request
     * @param rawShopId      The ID of the shop to fetch jobs for
     * @return A list of active RepairJob entities
     */
    public List<RepairJob> execute(String rawShopOwnerId, String rawShopId) {

        // 1. Fetch the Shop Owner (Referential Integrity)
        ShopOwner owner = shopOwnerRepo.findById(rawShopOwnerId);
        if (owner == null) {
            throw new IllegalArgumentException("The specified Shop Owner could not be found.");
        }

        // 2. Authorization Check (Domain Logic Security)
        // This is crucial for ERP systems: Multi-tenant data protection
        if (!owner.isAuthorizedFor(rawShopId)) {
            throw new SecurityException("Unauthorized access: You can only view jobs belonging to your registered shop.");
        }

        // 3. Fetch all jobs for the specific shop from the repository
        // Note: IRepairJobRepository will need a 'findByShopId(String shopId)' method in its interface!
        List<RepairJob> allShopJobs = repairJobRepo.findByShopId(rawShopId);

        // 4. Business Logic: Filter out inactive jobs (Completed or Cancelled)
        // We use Java Streams to keep the code clean and performant
        List<RepairJob> activeJobs = allShopJobs.stream()
                .filter(job -> job.getStatus() != RepairJobStatus.COMPLETED &&
                        job.getStatus() != RepairJobStatus.CANCELLED)
                .collect(Collectors.toList());

        // 5. Return the filtered list to the CLI Controller for presentation
        return activeJobs;
    }
}