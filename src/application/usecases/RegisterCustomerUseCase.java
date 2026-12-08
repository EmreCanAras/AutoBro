package application.usecases;

import application.ports.ICustomerRepository;
import domain.actors.Customer;

public class RegisterCustomerUseCase {
    private final ICustomerRepository customerRepo;

    public RegisterCustomerUseCase(ICustomerRepository customerRepo) {
        this.customerRepo = customerRepo;
    }

    public Customer execute(String name, String phone, String email) {
        // ID generation is handled in customer construction
        Customer newCustomer = new Customer(name, phone, email);

        boolean isSaved = customerRepo.save(newCustomer);
        if (!isSaved) {
            throw new RuntimeException("Error while saving customer");
        }

        return newCustomer;
    }
}