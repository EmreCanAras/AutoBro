package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Appointment IDs.
 * Enforces the "apt_" prefix rule and guarantees immutability.
 */
public final class AppointmentId {
    private final String value;

    /**
     * Generates a completely new, unique Appointment ID.
     * Used when creating an appointment for the very first time.
     */
    public AppointmentId() {
        this.value = "apt_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Reconstructs an existing Appointment ID.
     * Used when reading data from the file/database.
     * * @param value The existing ID string from the database
     */
    public AppointmentId(String value) {
        if (value == null || !value.startsWith("apt_")) {
            throw new IllegalArgumentException("Invalid Appointment ID format. Must start with 'apt_'");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AppointmentId that = (AppointmentId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}