package domain.entities;

import domain.valueobjects.ExpertiseReportId;

/**
 * Entity: Represents an expertise and damage report for crash scenarios.
 * It encapsulates tow truck fees and specific damage details.
 */
public class ExpertiseReport {

    // Core Identifier (Immutable)
    private final ExpertiseReportId id;

    // Financial & Report Details
    private final double towTruckFee;
    private final String damageDetails;

    // A fixed base fee for the expertise service itself (Business Rule)
    private static final double BASE_EXPERTISE_FEE = 1500.0;

    /**
     * Constructor for creating a BRAND NEW Expertise Report.
     * Automatically generates its own unique ID.
     */
    public ExpertiseReport(double towTruckFee, String damageDetails) {
        // Fail-Fast Validations
        if (towTruckFee < 0) {
            throw new IllegalArgumentException("Tow truck fee cannot be negative.");
        }
        if (damageDetails == null || damageDetails.trim().isEmpty()) {
            throw new IllegalArgumentException("Damage details cannot be empty for a crash report.");
        }

        this.id = new ExpertiseReportId(); // Auto-generation at birth
        this.towTruckFee = towTruckFee;
        this.damageDetails = damageDetails;
    }

    /**
     * Constructor for RECONSTRUCTING the report from the database/file.
     */
    public ExpertiseReport(ExpertiseReportId id, double towTruckFee, String damageDetails) {
        this.id = id;
        this.towTruckFee = towTruckFee;
        this.damageDetails = damageDetails;
    }

    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Calculates the total cost of the crash scenario.
     * Includes the tow truck fee and the fixed base expertise fee.
     * * @return Total expertise cost to be added to the RepairJob invoice.
     */
    public double calculateCrashCosts() {
        return this.towTruckFee + BASE_EXPERTISE_FEE;
    }

    // --- GETTERS (No setters, preserving immutability after creation) ---

    public ExpertiseReportId getId() { return id; }
    public double getTowTruckFee() { return towTruckFee; }
    public String getDamageDetails() { return damageDetails; }

    @Override
    public String toString() {
        return "ExpertiseReport{" +
                "id=" + id.getValue() +
                ", towTruckFee=" + towTruckFee +
                ", totalCrashCost=" + calculateCrashCosts() +
                '}';
    }
}