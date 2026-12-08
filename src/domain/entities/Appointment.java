package domain.entities;

import domain.enums.AppointmentStatus;
import domain.valueobjects.AppointmentId;
import domain.valueobjects.CustomerId;
import domain.valueobjects.ShopId;
import domain.valueobjects.VehicleId;

import java.time.LocalDateTime;

/**
 * Entity: Represents a service appointment in the AUTOBRO system.
 * This is a Rich Domain Model that controls its own state transitions
 * based on the defined Statechart Diagram.
 */
public class Appointment {

    // Core Identifiers (Immutable)
    private final AppointmentId id;
    private final CustomerId customerId;
    private final ShopId shopId;
    private final VehicleId vehicleId;

    // Appointment Details
    private String customerComplaint;
    private LocalDateTime scheduledDate;
    private final boolean isCrashScenario;

    // State and Tracking
    private AppointmentStatus status;
    private String cancellationReason;

    /**
     * Constructor for creating a BRAND NEW appointment.
     * The AppointmentId is automatically generated internally.
     * The status is strictly initialized to SCHEDULED.
     */
    public Appointment(CustomerId customerId, ShopId shopId,
                       VehicleId vehicleId, String customerComplaint ,LocalDateTime scheduledDate, boolean isCrashScenario) {

        this.id = new AppointmentId();
        this.customerId = customerId;
        this.shopId = shopId;
        this.vehicleId = vehicleId;
        this.customerComplaint = customerComplaint;
        this.scheduledDate = scheduledDate;
        this.isCrashScenario = isCrashScenario;
        this.status = AppointmentStatus.SCHEDULED;
        this.cancellationReason = null;
    }

    /**
     * Constructor for RECONSTRUCTING an appointment from the database/file.
     */
    public Appointment(AppointmentId id, CustomerId customerId, ShopId shopId,
                       VehicleId vehicleId, String customerComplaint, LocalDateTime scheduledDate,
                       boolean isCrashScenario, AppointmentStatus status, String cancellationReason) {
        this.id = id;
        this.customerId = customerId;
        this.shopId = shopId;
        this.vehicleId = vehicleId;
        this.customerComplaint = customerComplaint;
        this.scheduledDate = scheduledDate;
        this.isCrashScenario = isCrashScenario;
        this.status = status;
        this.cancellationReason = cancellationReason;
    }

    // --- Domain Business Logic (State Transitions) ---

    /**
     * Confirms the appointment. Only SCHEDULED appointments can be confirmed.
     */
    public void confirm() {
        if (this.status != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException("Only SCHEDULED appointments can be confirmed. Current state: " + this.status);
        }
        this.status = AppointmentStatus.CONFIRMED;
    }

    /**
     * Marks the appointment as fulfilled (Vehicle has arrived at the shop).
     */
    public void fulfill() {
        if (this.status != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Appointment must be CONFIRMED before it can be FULFILLED.");
        }
        this.status = AppointmentStatus.FULFILLED;
    }

    /**
     * Cancels the appointment with a specific reason.
     * @param reason The reason provided by the customer or shop.
     */
    public void cancel(String reason) {
        if (this.status == AppointmentStatus.FULFILLED) {
            throw new IllegalStateException("Cannot cancel an appointment that has already been FULFILLED.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A cancellation reason must be provided.");
        }
        this.status = AppointmentStatus.CANCELLED;
        this.cancellationReason = reason;
    }

    /**
     * Marks the appointment as NO_SHOW if the customer fails to arrive.
     */
    public void markAsNoShow() {
        if (this.status != AppointmentStatus.CONFIRMED && this.status != AppointmentStatus.SCHEDULED) {
            throw new IllegalStateException("Only active appointments can be marked as NO_SHOW.");
        }
        this.status = AppointmentStatus.NO_SHOW;
    }

    // --- Getters (No Setters to preserve Encapsulation) ---

    public AppointmentId getId() { return id; }
    public CustomerId getCustomerId() { return customerId; }
    public ShopId getShopId() { return shopId; }
    public VehicleId getVehicleId() { return vehicleId; }
    public String getCustomerComplaint() { return customerComplaint; }
    public LocalDateTime getScheduledDate() { return scheduledDate; }
    public boolean isCrashScenario() { return isCrashScenario; }
    public AppointmentStatus getStatus() { return status; }
    public String getCancellationReason() { return cancellationReason; }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id.getValue() +
                ", date=" + scheduledDate +
                ", status=" + status +
                ", isCrash=" + isCrashScenario +
                '}';
    }

    public void setStatus(AppointmentStatus appointmentStatus) {
        this.status = appointmentStatus;
    }
}