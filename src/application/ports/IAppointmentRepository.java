package application.ports;
import domain.entities.Appointment;

import java.time.LocalDateTime;
import java.util.List;

public interface IAppointmentRepository {
    boolean save(Appointment appointment);
    Appointment findById(String id);
    List<Appointment> findByDate(LocalDateTime date);
    List<Appointment> findAll();
}
