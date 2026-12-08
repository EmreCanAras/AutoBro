package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Repair Job IDs.
 * Enforces the "rep_" prefix rule.
 */
public final class RepairJobId {
    private final String value;

    public RepairJobId() { this.value = "rep_" + UUID.randomUUID().toString().substring(0, 8); }
    public RepairJobId(String value) {
        if (value == null || !value.startsWith("rep_")) throw new IllegalArgumentException("Invalid RepairJob ID format.");
        this.value = value;
    }
    public String getValue() { return value; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RepairJobId that = (RepairJobId) o;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}