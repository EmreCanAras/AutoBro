package application.usecases;

import application.ports.IAppointmentRepository;
import application.ports.IRepairJobRepository;
import domain.entities.Appointment;
import domain.entities.ExpertiseReport;
import domain.entities.RepairJob;
import domain.valueobjects.ExpertiseReportId;

/**
 * Use Case: Handles the arrival of a towed vehicle to the shop.
 * Transitions the Appointment state to FULFILLED, initializes a new RepairJob,
 * and attaches an ExpertiseReport if the vehicle was involved in a crash.
 */
public class ProcessTowRequestUseCase {

    private final IAppointmentRepository appointmentRepo;
    private final IRepairJobRepository repairJobRepo;

    // Constructor Injection
    public ProcessTowRequestUseCase(IAppointmentRepository appointmentRepo, IRepairJobRepository repairJobRepo) {
        this.appointmentRepo = appointmentRepo;
        this.repairJobRepo = repairJobRepo;
    }

    /**
     * Executes the process of accepting a towed vehicle and starting a repair job.
     * * @param rawAppointmentId The ID of the tow/service appointment
     * @param towTruckFee      The calculated fee for the tow truck service
     * @param damageDetails    Visual details of the damage (Required if it's a crash)
     * @return The newly created RepairJob entity
     */
    public RepairJob execute(String rawAppointmentId, double towTruckFee, String damageDetails) {

        // 1. Fetch the existing appointment (Referential Integrity)
        Appointment appointment = appointmentRepo.findById(rawAppointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("The specified appointment could not be found.");
        }

        // 2. State Transition (Rich Domain Model in action)
        // This validates if the appointment is in a correct state to be fulfilled.
        // It will throw an IllegalStateException if it was already CANCELLED or FULFILLED.
        appointment.fulfill();

        // 3. Create the RepairJob Entity
        // We use the already validated Value Objects (VehicleId, ShopId) directly from the Appointment!
        RepairJob newRepairJob = new RepairJob(
                appointment.getVehicleId(),
                appointment.getShopId(),
                appointment.getCustomerComplaint()
        );

        // 4. Handle Crash Scenario (Dynamic composition based on business rules)
        if (appointment.isCrashScenario()) {

            // Fail-Fast validation for crash details
            if (damageDetails == null || damageDetails.trim().isEmpty()) {
                throw new IllegalArgumentException("Damage details must be provided for crash scenarios.");
            }
            if (towTruckFee < 0) {
                throw new IllegalArgumentException("Tow truck fee cannot be negative.");
            }

            // Create the Expertise Report with its own unique auto-generated ID
            ExpertiseReport report = new ExpertiseReport(
                    new ExpertiseReportId(),
                    towTruckFee,
                    damageDetails
            );

            // Attach the report to the repair job
            newRepairJob.addExpertiseReport(report);
        }

        // 5. Persist the changes via Output Ports (Infrastructure independent)
        // We must save both the updated appointment and the new repair job.
        boolean isJobSaved = repairJobRepo.save(newRepairJob);
        boolean isApptSaved = appointmentRepo.save(appointment);

        if (!isJobSaved || !isApptSaved) {
            throw new RuntimeException("A critical error occurred while persisting the data to the repository.");
        }

        // 6. Return the ready-to-diagnose RepairJob back to the CLI Controller
        return newRepairJob;
    }
}