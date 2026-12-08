package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Expertise Report IDs.
 * Enforces the "exp_" prefix rule and guarantees immutability.
 */
public final class ExpertiseReportId {
    private final String value;

    /**
     * Generates a completely new, unique Expertise Report ID.
     */
    public ExpertiseReportId() {
        this.value = "exp_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Reconstructs an existing Expertise Report ID from the database/file.
     */
    public ExpertiseReportId(String value) {
        if (value == null || !value.startsWith("exp_")) {
            throw new IllegalArgumentException("Invalid ExpertiseReport ID format. Must start with 'exp_'");
        }
        this.value = value;
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExpertiseReportId that = (ExpertiseReportId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value; }
}