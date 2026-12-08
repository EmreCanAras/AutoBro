package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Technician IDs.
 * Enforces the "tech_" prefix rule and guarantees immutability.
 */
public final class TechnicianId {
    private final String value;

    /**
     * Generates a completely new, unique Technician ID.
     */
    public TechnicianId() {
        this.value = "tech_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Reconstructs an existing Technician ID from the database/file.
     */
    public TechnicianId(String value) {
        if (value == null || !value.startsWith("tech_")) {
            throw new IllegalArgumentException("Invalid Technician ID format. Must start with 'tech_'");
        }
        this.value = value;
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TechnicianId that = (TechnicianId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value; }
}