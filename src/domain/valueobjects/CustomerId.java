package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Customer IDs.
 * Enforces the "cmr_" prefix rule.
 */
public final class CustomerId {
    private final String value;

    public CustomerId() { this.value = "cmr_" + UUID.randomUUID().toString().substring(0, 8); }
    public CustomerId(String value) {
        if (value == null || !value.startsWith("cmr_")) throw new IllegalArgumentException("Invalid Customer ID format.");
        this.value = value;
    }
    public String getValue() { return value; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerId that = (CustomerId) o;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}