package domain.actors;

import domain.valueobjects.ShopId;
import domain.valueobjects.TechnicianId;

/**
 * Entity: Represents a mechanic/technician working in a Shop.
 * Encapsulates their expertise area and current availability state.
 */
public class Technician {

    // Core Identifier (Immutable)
    private final TechnicianId id;

    // Technician Details
    private final String name;
    private final String expertise; // e.g., "Engine", "Brakes", "Transmission"
    private final ShopId shopId;

    // State Tracking
    private boolean isAvailable;

    /**
     * Constructor for creating a BRAND NEW Technician.
     * Automatically generates its own unique ID and sets them as available by default.
     */
    public Technician(String name, String expertise, ShopId shopId) {
        this.shopId = shopId;
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Technician name cannot be empty.");
        }
        if (expertise == null || expertise.trim().isEmpty()) {
            throw new IllegalArgumentException("Technician must have a defined expertise (Fault Group).");
        }

        this.id = new TechnicianId(); // Auto-generation at birth
        this.name = name;
        this.expertise = expertise;
        this.isAvailable = true; // New technicians are available by default
    }

    /**
     * Constructor for RECONSTRUCTING a Technician from the database/file.
     */
    public Technician(TechnicianId id, String name, String expertise, ShopId shopId, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.expertise = expertise;
        this.shopId = shopId;
        this.isAvailable = isAvailable;
    }

    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Checks if the technician is available and has the required expertise for a specific fault.
     * * @param requiredFaultGroup The fault group needed for the repair job
     * @return true if they are a match and available, false otherwise
     */
    public boolean canHandle(String requiredFaultGroup) {
        return this.isAvailable && this.expertise.equalsIgnoreCase(requiredFaultGroup);
    }

    /**
     * Marks the technician as busy (assigned to a repair job).
     */
    public void markAsBusy() {
        if (!this.isAvailable) {
            throw new IllegalStateException("Technician is already busy with another job.");
        }
        this.isAvailable = false;
    }

    /**
     * Marks the technician as available (finished a repair job).
     */
    public void markAsAvailable() {
        if (this.isAvailable) {
            throw new IllegalStateException("Technician is already marked as available.");
        }
        this.isAvailable = true;
    }

    // --- GETTERS ---

    public TechnicianId getId() { return id; }
    public String getName() { return name; }
    public String getExpertise() { return expertise; }
    public boolean isAvailable() { return isAvailable; }
    public ShopId getShopId() { return shopId; }

    @Override
    public String toString() {
        return "Technician{" +
                "id=" + id.getValue() +
                ", name='" + name + '\'' +
                ", expertise='" + expertise + '\'' +
                ", isAvailable=" + isAvailable +
                '}';
    }
}