package domain.actors;

import domain.valueobjects.CustomerId;

/**
 * Entity: Represents a customer in the AUTOBRO system.
 * Encapsulates personal information and ensures data validity.
 */
public class Customer {

    // Core Identifier (Immutable)
    private final CustomerId id;

    // Customer Details
    private String name;
    private String phoneNumber;
    private String email;

    /**
     * Constructor for creating a BRAND NEW Customer.
     * Automatically generates its own unique ID.
     */
    public Customer(String name, String phoneNumber, String email) {
        validateInputs(name, phoneNumber, email);

        this.id = new CustomerId(); // Auto-generation at birth
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    /**
     * Constructor for RECONSTRUCTING a Customer from the database/file.
     */
    public Customer(CustomerId id, String name, String phoneNumber, String email) {
        validateInputs(name, phoneNumber, email);

        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Updates the customer's contact information safely.
     */
    public void updateContactInfo(String newPhoneNumber, String newEmail) {
        if (newPhoneNumber == null || newPhoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        if (newEmail == null || !newEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        this.phoneNumber = newPhoneNumber;
        this.email = newEmail;
    }

    /**
     * Internal validation helper to enforce data integrity during instantiation.
     */
    private void validateInputs(String name, String phone, String email) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer phone number cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
    }

    // --- GETTERS ---

    public CustomerId getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id.getValue() +
                ", name='" + name + '\'' +
                '}';
    }
}