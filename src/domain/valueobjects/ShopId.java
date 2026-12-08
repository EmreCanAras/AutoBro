package domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: Ensures type safety for Shop IDs.
 * Enforces the "shp_" prefix rule.
 */
public final class ShopId {
    private final String value;

    public ShopId() { this.value = "shp_" + UUID.randomUUID().toString().substring(0, 8); }
    public ShopId(String value) {
        if (value == null || !value.startsWith("shp_")) throw new IllegalArgumentException("Invalid Shop ID format.");
        this.value = value;
    }
    public String getValue() { return value; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShopId that = (ShopId) o;
        return Objects.equals(value, that.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }
    @Override public String toString() { return value; }
}