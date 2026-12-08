package application.ports;

import domain.entities.Invoice;

public interface IInvoiceRepository {
    boolean save(Invoice invoice);
}
