package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Inventory Item IDs.
 * Enforces the "itm_" prefix rule and guarantees immutability.
 */
public final class InventoryItemId {
    private final String value;

    /**
     * Generates a completely new, unique Inventory Item ID.
     */
    public InventoryItemId() {
        this.value = "itm_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Reconstructs an existing Inventory Item ID from the database/file.
     */
    public InventoryItemId(String value) {
        if (value == null || !value.startsWith("itm_")) {
            throw new IllegalArgumentException("Invalid InventoryItem ID format. Must start with 'inv_'");
        }
        this.value = value;
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryItemId that = (InventoryItemId) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value; }
}