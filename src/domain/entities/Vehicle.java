package domain.entities;

import domain.valueobjects.CustomerId;
import domain.valueobjects.VehicleId;

/**
 * Entity: Represents a customer's vehicle in the AUTOBRO system.
 * Encapsulates vehicle details and maintains a strict link to its owner.
 */
public class Vehicle {

    // Core Identifiers (Immutable)
    private final VehicleId id;
    private final CustomerId ownerId; // Strict link to the Customer

    // Vehicle Details
    private String plate;
    private String brand;

    /**
     * Constructor for creating a BRAND NEW Vehicle.
     * Automatically generates its own unique ID.
     */
    public Vehicle(CustomerId ownerId, String plate, String brand) {
        if (ownerId == null) {
            throw new IllegalArgumentException("A vehicle must be associated with a valid Customer ID.");
        }
        if (plate == null || plate.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle plate cannot be empty.");
        }

        this.id = new VehicleId(); // Auto-generation at birth
        this.ownerId = ownerId;
        this.plate = plate.toUpperCase().trim();
        this.brand = brand;
    }

    /**
     * Constructor for RECONSTRUCTING a Vehicle from the database/file.
     */
    public Vehicle(VehicleId id, CustomerId ownerId, String plate, String brand) {
        this.id = id;
        this.ownerId = ownerId;
        this.plate = plate;
        this.brand = brand;
    }

    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Updates the vehicle's license plate (e.g., if the owner changes registration).
     */
    public void updatePlate(String newPlate) {
        if (newPlate == null || newPlate.trim().isEmpty()) {
            throw new IllegalArgumentException("New plate cannot be empty.");
        }
        this.plate = newPlate.toUpperCase().trim();
    }

    // --- GETTERS ---

    public VehicleId getId() { return id; }
    public CustomerId getOwnerId() { return ownerId; }
    public String getPlate() { return plate; }
    public String getBrand() { return brand; }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id=" + id.getValue() +
                ", plate='" + plate + '\'' +
                ", brand='" + brand + '\'' +
                '}';
    }
}