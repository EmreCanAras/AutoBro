package infrastructure.repositories;

import application.ports.IAppointmentRepository;
import domain.entities.Appointment;
import domain.enums.AppointmentStatus;
import domain.valueobjects.AppointmentId;
import domain.valueobjects.CustomerId;
import domain.valueobjects.ShopId;
import domain.valueobjects.VehicleId;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class FileAppointmentRepositoryImpl extends AbstractFileRepository<Appointment, String> implements IAppointmentRepository {

    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public FileAppointmentRepositoryImpl() {
        super("database/appointments.txt");
    }

    @Override
    protected Appointment mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);

        // Eğer dosyada 7'den fazla parça varsa ve "null" değilse iptal sebebini al, yoksa null ata
        String cancellationReason = (parts.length > 7 && !parts[7].equals("null")) ? parts[7] : null;

        return new Appointment(
                new AppointmentId(parts[0]),
                new CustomerId(parts[1]),
                new ShopId(parts[2]),
                new VehicleId(parts[3]),
                parts[4],
                LocalDateTime.parse(parts[5], formatter),
                Boolean.parseBoolean(parts[7]),      // isCrashScenario (Constructor'da yeri değişti)
                AppointmentStatus.valueOf(parts[6]), // status
                cancellationReason                   // Yeni eklenen parametre
        );
    }

    @Override
    protected String mapToText(Appointment a) {
        // İptal sebebi null ise dosyaya "null" string'i olarak yazıyoruz ki okurken sorun çıkmasın
        return String.join(DELIMITER,
                a.getId().getValue(),
                a.getCustomerId().getValue(),
                a.getShopId().getValue(),
                a.getVehicleId().getValue(),
                a.getCustomerComplaint(),
                a.getScheduledDate().format(formatter),
                a.getStatus().name(),
                String.valueOf(a.isCrashScenario()),
                a.getCancellationReason() != null ? a.getCancellationReason() : "null"
        );
    }

    @Override
    protected String getIdOf(Appointment a) {
        return a.getId().getValue();
    }

    @Override
    public List<Appointment> findByDate(LocalDateTime date) {
        // Basitlik adına sadece aynı güne ait olanları filtreliyoruz
        return findAll().stream()
                .filter(a -> a.getScheduledDate().toLocalDate().equals(date.toLocalDate()))
                .collect(Collectors.toList());
    }
}