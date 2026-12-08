package application.usecases;

import application.ports.IAppointmentRepository;
import application.ports.IShopRepository;
import application.ports.ICustomerRepository;
import application.ports.IVehicleRepository;
import domain.entities.Appointment;
import domain.actors.Customer;
import domain.entities.Shop;
import domain.entities.Vehicle;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Use Case: Handles the creation of a service appointment.
 * Fetches existing domain entities to ensure referential integrity
 * before generating and saving the new Appointment entity.
 */
public class CreateAppointmentUseCase {

    private final IAppointmentRepository appointmentRepo;
    private final IShopRepository shopRepo;
    private final ICustomerRepository customerRepo;
    private final IVehicleRepository vehicleRepo;

    // Constructor Injection (Tüm gerekli portlar içeri alınıyor)
    public CreateAppointmentUseCase(IAppointmentRepository appointmentRepo,
                                    IShopRepository shopRepo,
                                    ICustomerRepository customerRepo,
                                    IVehicleRepository vehicleRepo) {
        this.appointmentRepo = appointmentRepo;
        this.shopRepo = shopRepo;
        this.customerRepo = customerRepo;
        this.vehicleRepo = vehicleRepo;
    }

    /**
     * @param rawCustomerId Raw string ID from the CLI Controller
     * @param rawShopId     Raw string ID from the CLI Controller
     * @param rawVehicleId  Raw string ID from the CLI Controller
     */
    public Appointment execute(String rawCustomerId, String rawShopId, String rawVehicleId,String customerComplaint, LocalDateTime date, boolean isCrash) {

        // 1. Fetch and Validate allsc actors/entities (Referential Integrity)
        // Eğer bu ID'lere sahip varlıklar yoksa, anında hata fırlatılır. (Fail-Fast)
        Customer targetCustomer = customerRepo.findById(rawCustomerId);
        if (targetCustomer == null) {
            throw new IllegalArgumentException("Customer could not be found in the system.");
        }

        Shop targetShop = shopRepo.findShopById(rawShopId);
        if (targetShop == null) {
            throw new IllegalArgumentException("Target shop could not be found in the system.");
        }

        Vehicle targetVehicle = vehicleRepo.findById(rawVehicleId);
        if (targetVehicle == null) {
            throw new IllegalArgumentException("Vehicle could not be found in the system.");
        }

        // 2. Check for date availability (Conflict Validation)
        List<Appointment> existingAppointments = appointmentRepo.findByDate(date);

        boolean isTimeSlotTaken = existingAppointments.stream()
                .anyMatch(appt -> appt.getShopId().equals(targetShop.getId())
                        && appt.getStatus().name().equals("SCHEDULED"));

        if (isTimeSlotTaken) {
            throw new IllegalStateException("The selected date is fully booked for this shop. Please choose another time.");
        }

        // 3. Create the Domain Entity using ACTUAL Value Objects from fetched entities
        Appointment newAppointment = new Appointment(
                targetCustomer.getId(),
                targetShop.getId(),
                targetVehicle.getId(),
                customerComplaint,
                date,
                isCrash
        );

        // 4. Persist the entity via the output port
        appointmentRepo.save(newAppointment);

        return newAppointment;
    }
}