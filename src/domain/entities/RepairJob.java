package domain.entities;

import domain.enums.RepairJobStatus;
import domain.valueobjects.RepairJobId;
import domain.valueobjects.ShopId;
import domain.valueobjects.VehicleId;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity: Represents the core repair operations in the AUTOBRO system.
 * Acts as a Rich Domain Model orchestrating state transitions, cost calculations,
 * and maintaining logical boundaries for a repair process.
 */
public class RepairJob {

    // Core Identifiers (Immutable)
    private final RepairJobId id;
    private final VehicleId vehicleId;
    private final ShopId shopId;

    // Technician can be null initially until assigned by the Shop Owner
    private String technicianId;

    // State Tracking
    private RepairJobStatus status;

    // Financial & Inventory Details
    private final List<InventoryItem> usedParts;
    private ExpertiseReport expertiseReport; // 0..1 Relationship (Only for crashes)
    private String customerComplaint;
    private double laborFee;

    /**
     * Constructor for creating a BRAND NEW Repair Job.
     * Automatically generates ID and initializes the state strictly to PENDING.
     */
    public RepairJob(VehicleId vehicleId, ShopId shopId, String customerComplaint) {
        this.id = new RepairJobId();
        this.vehicleId = vehicleId;
        this.shopId = shopId;
        this.technicianId = null;

        this.status = RepairJobStatus.PENDING; // Initial State

        this.usedParts = new ArrayList<>();
        this.expertiseReport = null;
        this.laborFee = 0.0;
        this.customerComplaint = customerComplaint;
    }

    /**
     * Constructor for RECONSTRUCTING a Repair Job from the Database/File.
     */
    public RepairJob(RepairJobId id, VehicleId vehicleId, ShopId shopId, String technicianId,
                     RepairJobStatus status, List<InventoryItem> usedParts,
                     ExpertiseReport expertiseReport, double laborFee, String customerComplaint) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.shopId = shopId;
        this.technicianId = technicianId;
        this.status = status;
        this.usedParts = usedParts != null ? usedParts : new ArrayList<>();
        this.expertiseReport = expertiseReport;
        this.laborFee = laborFee;
        this.customerComplaint = customerComplaint;
    }

    // --- DOMAIN BUSINESS LOGIC (State Transitions & Rules) ---

    /**
     * Assigns a technician to the job. Transitions state from PENDING to DIAGNOSING.
     */
    public void assignTechnician(String technicianId) {
        if (this.status != RepairJobStatus.PENDING) {
            throw new IllegalStateException("Technician can only be assigned when the job is PENDING.");
        }
        if (technicianId == null || technicianId.trim().isEmpty()) {
            throw new IllegalArgumentException("A valid technician ID must be provided.");
        }
        this.technicianId = technicianId;
        this.status = RepairJobStatus.DIAGNOSING;
    }

    /**
     * Pauses the repair process if parts are out of stock.
     */
    public void markWaitingForParts() {
        if (this.status != RepairJobStatus.DIAGNOSING && this.status != RepairJobStatus.IN_PROGRESS) {
            throw new IllegalStateException("Can only wait for parts during DIAGNOSING or IN_PROGRESS states.");
        }
        this.status = RepairJobStatus.WAITING_FOR_PARTS;
    }

    /**
     * Starts or resumes the physical repair process.
     */
    public void startRepair() {
        if (this.status != RepairJobStatus.DIAGNOSING && this.status != RepairJobStatus.WAITING_FOR_PARTS) {
            throw new IllegalStateException("Repair can only start from DIAGNOSING or WAITING_FOR_PARTS states.");
        }
        this.status = RepairJobStatus.IN_PROGRESS;
    }

    /**
     * Marks the job as successfully finished, locking it from further changes.
     */
    public void completeJob() {
        if (this.status != RepairJobStatus.IN_PROGRESS && this.status != RepairJobStatus.DIAGNOSING) {
            throw new IllegalStateException("Job must be active (IN_PROGRESS or DIAGNOSING) to be completed.");
        }
        this.status = RepairJobStatus.COMPLETED;
    }

    /**
     * Cancels the job (e.g., customer declines the cost or vehicle is unrepairable).
     */
    public void cancelJob() {
        if (this.status == RepairJobStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel an already completed repair job.");
        }
        this.status = RepairJobStatus.CANCELLED;
    }

    // --- FINANCIAL & INVENTORY OPERATIONS ---

    public void setLaborFee(double fee) {
        if (this.status == RepairJobStatus.COMPLETED || this.status == RepairJobStatus.CANCELLED) {
            throw new IllegalStateException("Cannot change labor fee after the job is closed.");
        }
        if (fee < 0) {
            throw new IllegalArgumentException("Labor fee cannot be negative.");
        }
        this.laborFee = fee;
    }

    public void addPart(InventoryItem part) {

        this.usedParts.add(part);
    }


    public void addExpertiseReport(ExpertiseReport report) {
        if (this.expertiseReport != null) {
            throw new IllegalStateException("This repair job already has an attached expertise report.");
        }
        this.expertiseReport = report;
    }

    /**
     * Encapsulated business logic to calculate the total invoice amount internally.
     */
    public double calculateTotalCost() {
        double partsTotal = usedParts.stream()
                .mapToDouble(InventoryItem::getUnitPrice)
                .sum();

        double crashTotal = (expertiseReport != null) ? expertiseReport.calculateCrashCosts() : 0.0;

        return partsTotal + laborFee + crashTotal;
    }

    // --- GETTERS (No Setters to preserve Encapsulation) ---

    public RepairJobId getId() { return id; }
    public VehicleId getVehicleId() { return vehicleId; }
    public ShopId getShopId() { return shopId; }
    public String getTechnicianId() { return technicianId; }
    public RepairJobStatus getStatus() { return status; }
    public List<InventoryItem> getUsedParts() { return new ArrayList<>(usedParts); } // Defensive copy
    public ExpertiseReport getExpertiseReport() { return expertiseReport; }
    public double getLaborFee() { return laborFee; }
    public String getCustomerComplaint() { return customerComplaint; }

    @Override
    public String toString() {
        return "RepairJob{" +
                "id=" + id.getValue() +
                ", status=" + status +
                ", totalCost=" + calculateTotalCost() +
                '}';
    }
}