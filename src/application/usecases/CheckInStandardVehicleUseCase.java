package application.usecases;

import application.ports.IAppointmentRepository;
import application.ports.IRepairJobRepository;
import domain.entities.Appointment;
import domain.entities.RepairJob;
import domain.enums.AppointmentStatus;


public class CheckInStandardVehicleUseCase {

    private final IAppointmentRepository appointmentRepo;
    private final IRepairJobRepository repairJobRepo;

    public CheckInStandardVehicleUseCase(IAppointmentRepository appointmentRepo, IRepairJobRepository repairJobRepo) {
        this.appointmentRepo = appointmentRepo;
        this.repairJobRepo = repairJobRepo;
    }

    public void execute(String appointmentId) {
        // 1. Randevuyu bul
        Appointment appointment = appointmentRepo.findById(appointmentId);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }

        // 2. Randevunun durumunu kontrol et (Sadece normal randevular)
        if (appointment.isCrashScenario()) {
            throw new IllegalStateException("This is a crash scenario. Please use the Tow Arrival menu.");
        }
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException("Only SCHEDULED appointments can be checked in.");
        }

        // 3. Randevuyu tamamlandı/onaylandı olarak işaretle
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointmentRepo.save(appointment);


        RepairJob newJob = new RepairJob(
                appointment.getVehicleId(),
                appointment.getShopId(),
                appointment.getCustomerComplaint()
        );

        repairJobRepo.save(newJob);
    }
}