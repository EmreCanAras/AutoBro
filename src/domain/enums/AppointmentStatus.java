package domain.enums;

/**
 * Enum: Represents the complete lifecycle states of an Appointment.
 * Maps exactly to the Statechart Diagram designed for the AUTOBRO system.
 */
public enum AppointmentStatus {
    SCHEDULED,    // Initial state upon booking
    CONFIRMED,    // Approved by shop/customer
    FULFILLED,    // Vehicle arrived, transitioned to RepairJob
    NO_SHOW,      // Customer did not arrive by the scheduled time
    CANCELLED     // Cancelled by either party before the date
}