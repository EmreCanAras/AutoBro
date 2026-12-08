package domain.entities;

import domain.valueobjects.InventoryItemId;

/**
 * Entity: Represents a spare part or consumable item in the shop's inventory.
 * Encapsulates stock deduction logic and critical level monitoring.
 */
public class InventoryItem {

    // Core Identifier
    private final InventoryItemId id;

    // Item Details
    private String name;
    private int stockQuantity;
    private int criticalLevel;
    private double unitPrice;

    /**
     * Constructor for creating a BRAND NEW Inventory Item (e.g., adding a new product to the catalog).
     * Automatically generates its own unique ID.
     */
    public InventoryItem(String name, int initialStock, int criticalLevel, double unitPrice) {
        if (initialStock < 0 || criticalLevel < 0 || unitPrice < 0) {
            throw new IllegalArgumentException("Stock, critical level, and price cannot be negative.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }

        this.id = new InventoryItemId();
        this.name = name;
        this.stockQuantity = initialStock;
        this.criticalLevel = criticalLevel;
        this.unitPrice = unitPrice;
    }

    /**
     * Constructor for RECONSTRUCTING the item from the database/file.
     */
    public InventoryItem(InventoryItemId id, String name, int stockQuantity, int criticalLevel, double unitPrice) {
        this.id = id;
        this.name = name;
        this.stockQuantity = stockQuantity;
        this.criticalLevel = criticalLevel;
        this.unitPrice = unitPrice;
    }


    // --- DOMAIN BUSINESS LOGIC ---

    /**
     * Deducts a specific amount from the stock.
     * Prevents the stock from dropping below zero.
     * * @param amount The quantity to be deducted
     */
    public void deductStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deduction amount must be greater than zero.");
        }
        if (this.stockQuantity < amount) {
            // This maps directly to the [Insufficient Stock (Error)] flow in our Sequence Diagram (Figure 2.1)
            throw new IllegalStateException("Insufficient stock for item: " + this.name + ". Current stock: " + this.stockQuantity);
        }
        this.stockQuantity -= amount;
    }

    /**
     * Adds new stock to the inventory (e.g., when a supplier delivery arrives).
     */
    public void addStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Restock amount must be greater than zero.");
        }
        this.stockQuantity += amount;
    }

    /**
     * Checks if the stock has reached or fallen below the critical threshold.
     * Used to trigger automated supplier reorders.
     * * @return true if stock is at or below critical level, false otherwise.
     */
    public boolean isCritical() {
        return this.stockQuantity <= this.criticalLevel;
    }

    // --- GETTERS (Setters omitted to preserve state integrity) ---

    public InventoryItemId getId() { return id; }
    public String getName() { return name; }
    public int getStockQuantity() { return stockQuantity; }
    public int getCriticalLevel() { return criticalLevel; }
    public double getUnitPrice() { return unitPrice; }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "id=" + id.getValue() +
                ", name='" + name + '\'' +
                ", stock=" + stockQuantity +
                ", isCritical=" + isCritical() +
                '}';
    }
}