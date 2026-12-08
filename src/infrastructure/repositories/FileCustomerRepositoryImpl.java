package infrastructure.repositories;

import application.ports.ICustomerRepository;
import domain.actors.Customer;
import domain.valueobjects.CustomerId;

/**
 * Specific implementation for Customers.
 * Inheritance handles the logic; this class handles the MAPPING.
 */
public class FileCustomerRepositoryImpl extends AbstractFileRepository<Customer, String> implements ICustomerRepository {

    public FileCustomerRepositoryImpl() {
        super("database/customers.txt");
    }

    @Override
    protected Customer mapToEntity(String line) {
        String[] parts = line.split(DELIMITER);
        return new Customer(new CustomerId(parts[0]), parts[1], parts[2], parts[3]);
    }

    @Override
    protected String mapToText(Customer c) {
        return String.join(DELIMITER, c.getId().getValue(), c.getName(), c.getPhoneNumber(), c.getEmail());
    }

    @Override
    protected String getIdOf(Customer c) {
        return c.getId().getValue();
    }
}