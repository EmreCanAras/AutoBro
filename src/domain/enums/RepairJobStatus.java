package domain.enums;

/**
 * Enum: Represents the lifecycle states of a RepairJob.
 * Maps exactly to the Statechart Diagram (Figure 3.1) of the AUTOBRO system.
 */
public enum RepairJobStatus {
    PENDING,            // Initial state: Vehicle arrived, waiting for a technician assignment
    DIAGNOSING,         // Technician assigned, currently inspecting the vehicle
    WAITING_FOR_PARTS,  // Inspection done, but waiting for required parts to be restocked
    IN_PROGRESS,        // Parts available, physical repair is ongoing
    COMPLETED,          // Repair is done, ready for invoice generation
    CANCELLED           // Unrepairable or customer declined the cost
}