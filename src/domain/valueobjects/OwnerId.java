package domain.valueobjects;
import java.util.Objects;
import java.util.UUID;

public final class OwnerId {
    private final String value;

    public OwnerId(String value) {
        if (value == null || !value.startsWith("own_")) {
            throw new IllegalArgumentException("ShopOwner ID must start with 'own_'");
        }
        this.value = value;
    }

    public OwnerId() {
        value = "own_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OwnerId ownerId = (OwnerId) o;
        return Objects.equals(value, ownerId.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }
}