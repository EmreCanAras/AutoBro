package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Invoice IDs.
 * Enforces the "invc_" prefix rule and guarantees immutability.
 */
public final class InvoiceId {
    private final String value;

    public InvoiceId() {
        this.value = "invc_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public InvoiceId(String value) {
        if (value == null || !value.startsWith("invc_")) {
            throw new IllegalArgumentException("Invalid Invoice ID format. Must start with 'invc_'");
        }
        this.value = value;
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InvoiceId invoiceId = (InvoiceId) o;
        return Objects.equals(value, invoiceId.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value; }
}