package domain.entities;

import domain.actors.Technician;
import domain.valueobjects.ShopId;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Entity: Represents an auto repair shop in the network.
 * Acts as an aggregate root, managing its own technicians and business rules (pricing).
 */
public class Shop {

    // Core Identifier
    private final ShopId id;

    // Shop Details
    private String name;
    private String address;

    // Financial & Metric Details
    private double basePriceMultiplier;
    private double shopRating;

    // Aggregation: The shop contains its technicians
    private final List<Technician> technicians;

    /**
     * Constructor for creating a BRAND NEW Shop.
     * Automatically generates its own unique ID.
     */
    public Shop(String name, String address, double basePriceMultiplier) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Shop name cannot be empty.");
        }
        if (basePriceMultiplier < 1.0) {
            throw new IllegalArgumentException("Base price multiplier cannot be less than 1.0.");
        }

        this.id = new ShopId();
        this.name = name;
        this.address = address;
        this.basePriceMultiplier = basePriceMultiplier;
        this.shopRating = 0.0; // Starts with no rating
        this.technicians = new ArrayList<>();
    }

    /**
     * Constructor for RECONSTRUCTING a Shop from the database/file.
     */
    public Shop(ShopId id, String name, String address, double basePriceMultiplier, double shopRating, List<Technician> technicians) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.basePriceMultiplier = basePriceMultiplier;
        this.shopRating = shopRating;
        this.technicians = technicians != null ? technicians : new ArrayList<>();
    }

    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Hires/Adds a new technician to the shop.
     */
    public void addTechnician(Technician technician) {
        if (technician == null) {
            throw new IllegalArgumentException("Cannot add a null technician.");
        }
        this.technicians.add(technician);
    }

    /**
     * Critical Business Rule: Filters technicians who are both AVAILABLE and have the required EXPERTISE.
     * * @param faultGroup The required expertise (e.g., "Engine")
     * @return List of available technicians matching the fault group
     */
    public List<Technician> getAvailableTechnicians(String faultGroup) {
        return this.technicians.stream()
                .filter(tech -> tech.canHandle(faultGroup))
                .collect(Collectors.toList());
    }

    /**
     * Simulates the Tow Truck Fee and ETA calculation based on the given location.
     * As referenced in Sequence Diagram 2.4.
     * * @param location Distance or area code
     * @return Simulated fee
     */
    public double calculateTowFee(String location) {
        // Mock business logic: Base fee + location specific markup
        double baseTowFee = 500.0;
        return baseTowFee * this.basePriceMultiplier;
    }

    // --- GETTERS ---

    public ShopId getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getBasePriceMultiplier() { return basePriceMultiplier; }
    public double getShopRating() { return shopRating; }
    public List<Technician> getTechnicians() { return new ArrayList<>(technicians); } // Defensive copy

    @Override
    public String toString() {
        return "Shop{" +
                "id=" + id.getValue() +
                ", name='" + name + '\'' +
                ", rating=" + shopRating +
                '}';
    }
}