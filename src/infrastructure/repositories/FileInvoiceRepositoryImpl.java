package infrastructure.repositories;

import application.ports.IInvoiceRepository;
import domain.entities.Invoice;
import domain.valueobjects.InvoiceId;
import domain.valueobjects.RepairJobId;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileInvoiceRepositoryImpl extends AbstractFileRepository<Invoice, String> implements IInvoiceRepository {

    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public FileInvoiceRepositoryImpl() {
        super("database/invoices.txt");
    }

    @Override
    protected Invoice mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);

        return new Invoice(
                new InvoiceId(parts[0]),
                new RepairJobId(parts[1]),
                Double.parseDouble(parts[2]),
                LocalDateTime.parse(parts[3], formatter),
                Boolean.parseBoolean(parts[4])
        );
    }

    @Override
    protected String mapToText(Invoice i) {
        return String.join(DELIMITER,
                i.getId().getValue(),
                i.getRepairJobId().getValue(),
                String.valueOf(i.getTotalAmount()),
                i.getIssueDate().format(formatter),
                String.valueOf(i.isPaid())
        );
    }

    @Override
    protected String getIdOf(Invoice i) {
        return i.getId().getValue();
    }
}