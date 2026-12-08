package application.usecases;

import application.ports.IAppointmentRepository;
import application.ports.IShopOwnerRepository;
import domain.entities.Appointment;
import domain.actors.ShopOwner;

/**
 * Use Case: Allows a Shop Owner to dispatch a tow truck for a crash scenario.
 * Confirms the appointment and signals that help is on the way.
 */
public class HandleTowDispatchUseCase {

    // Output Ports
    private final IAppointmentRepository appointmentRepo;
    private final IShopOwnerRepository shopOwnerRepo;

    // Constructor Injection
    public HandleTowDispatchUseCase(IAppointmentRepository appointmentRepo, IShopOwnerRepository shopOwnerRepo) {
        this.appointmentRepo = appointmentRepo;
        this.shopOwnerRepo = shopOwnerRepo;
    }

    /**
     * Executes the tow dispatch process.
     * * @param rawShopOwnerId   The ID of the Shop Owner dispatching the truck
     * @param rawAppointmentId The ID of the crash/tow appointment
     * @return The updated Appointment entity
     */
    public Appointment execute(String rawShopOwnerId, String rawAppointmentId) {

        // 1. Fetch entities
        ShopOwner owner = shopOwnerRepo.findById(rawShopOwnerId);
        if (owner == null) {
            throw new IllegalArgumentException("Shop Owner could not be found.");
        }

        Appointment appointment = appointmentRepo.findById(rawAppointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment could not be found.");
        }

        // 2. Authorization Check
        if (!owner.isAuthorizedFor(appointment.getShopId().getValue())) {
            throw new SecurityException("Unauthorized: You can only dispatch tow trucks for appointments directed to your shop.");
        }

        // 3. Domain Logic: Confirm the appointment to signify the tow truck is dispatched
        // According to our Statechart, a SCHEDULED appointment becomes CONFIRMED by the shop
        appointment.confirm();

        // 4. Persist the changes
        boolean isSaved = appointmentRepo.save(appointment);
        if (!isSaved) {
            throw new RuntimeException("Failed to update the appointment status in the repository.");
        }

        return appointment;
    }
}