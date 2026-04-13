package fr.belair.buvette.domain.model;

/**
 * An item line within an order.
 * Each item belongs to a category, has a type identifier (e.g. "coca-cola", "kronenbourg"),
 * a quantity, and tracks whether it has been prepared by the barman.
 */
public class OrderItem {

    private final ItemCategory category;
    private final String type;
    private final int quantity;
    private boolean prepared;

    public OrderItem(ItemCategory category, String type, int quantity) {
        if (category == null) throw new IllegalArgumentException("category must not be null");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("type must not be blank");
        if (quantity < 1) throw new IllegalArgumentException("quantity must be at least 1");
        this.category = category;
        this.type = type;
        this.quantity = quantity;
        this.prepared = false;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isPrepared() {
        return prepared;
    }

    /** Marks this item as prepared by the barman. */
    public void markAsPrepared() {
        this.prepared = true;
    }
}
