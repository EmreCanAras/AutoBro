package application.usecases;

import application.ports.IShopOwnerRepository;
import application.ports.IShopRepository;
import application.ports.ITechnicianRepository;
import domain.entities.Shop;
import domain.actors.ShopOwner;
import domain.actors.Technician;

/**
 * Use Case: Allows an authorized Shop Owner to hire a new Technician.
 * Creates the technician, adds them to the shop's aggregate list,
 * and persists the changes securely.
 */
public class HireTechnicianUseCase {

    // Output Ports
    private final IShopOwnerRepository shopOwnerRepo;
    private final IShopRepository shopRepo;
    private final ITechnicianRepository technicianRepo;

    // Constructor Injection
    public HireTechnicianUseCase(IShopOwnerRepository shopOwnerRepo,
                                 IShopRepository shopRepo,
                                 ITechnicianRepository technicianRepo) {
        this.shopOwnerRepo = shopOwnerRepo;
        this.shopRepo = shopRepo;
        this.technicianRepo = technicianRepo;
    }

    /**
     * Executes the hiring process.
     * @param rawShopOwnerId The ID of the owner making the request
     * @param rawShopId      The ID of the shop where the tech will work
     * @param technicianName The full name of the new technician
     * @param expertise      The fault group they specialize in (e.g., "Engine")
     * @return The newly created Technician entity
     */
    public Technician execute(String rawShopOwnerId, String rawShopId, String technicianName, String expertise) {

        // 1. Fetch the Shop Owner and Shop (Referential Integrity)
        ShopOwner owner = shopOwnerRepo.findById(rawShopOwnerId);
        if (owner == null) {
            throw new IllegalArgumentException("The specified Shop Owner could not be found.");
        }

        Shop targetShop = shopRepo.findShopById(rawShopId);
        if (targetShop == null) {
            throw new IllegalArgumentException("The specified Shop could not be found.");
        }

        // 2. Authorization Check (Crucial for multi-tenant systems)
        if (!owner.isAuthorizedFor(rawShopId)) {
            throw new SecurityException("Unauthorized action: You can only hire technicians for your own shop.");
        }

        // 3. Domain Logic: Create the brand new Technician entity
        // The constructor auto-generates the ID and sets isAvailable to true
        Technician newTechnician = new Technician(technicianName, expertise, targetShop.getId());

        // 4. Update the Aggregate Root (Shop)
        // We must link the technician to the shop in the domain layer
        targetShop.addTechnician(newTechnician);

        // 5. Persist the entities via Output Ports
        // We save the new Technician first, then update the Shop that contains them
        boolean isTechSaved = technicianRepo.save(newTechnician);
        boolean isShopSaved = shopRepo.save(targetShop);

        if (!isTechSaved || !isShopSaved) {
            throw new RuntimeException("A critical error occurred while saving the new technician and updating the shop.");
        }

        // 6. Return the newly minted entity back to the Controller
        return newTechnician;
    }
}