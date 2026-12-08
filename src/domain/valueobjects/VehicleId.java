package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Vehicle IDs.
 * Enforces the "veh_" prefix rule.
 */
public final class VehicleId {
    private final String value;

    public VehicleId() { this.value = "veh_" + UUID.randomUUID().toString().substring(0, 8); }
    public VehicleId(String value) {
        if (value == null || !value.startsWith("veh_")) throw new IllegalArgumentException("Invalid Vehicle ID format.");
        this.value = value;
    }
    public String getValue() { return value; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VehicleId that = (VehicleId) o;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}