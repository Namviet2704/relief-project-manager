package reliefmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Need implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final ItemCategory category;
    private int requiredQuantity;
    private int receivedQuantity;

    public Need(ItemCategory category, int requiredQuantity) {
        this.category = Objects.requireNonNull(category, "Category must not be null");
        setRequiredQuantity(requiredQuantity);
    }

    public ItemCategory getCategory() {
        return category;
    }

    public int getRequiredQuantity() {
        return requiredQuantity;
    }

    public void setRequiredQuantity(int requiredQuantity) {
        if (requiredQuantity <= 0) {
            throw new IllegalArgumentException("Required quantity must be positive");
        }
        this.requiredQuantity = requiredQuantity;
    }

    public int getReceivedQuantity() {
        return receivedQuantity;
    }

    void addReceived(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        receivedQuantity = Math.addExact(receivedQuantity, amount);
    }

    void removeReceived(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        receivedQuantity = Math.max(0, receivedQuantity - amount);
    }

    public int getMissingQuantity() {
        return Math.max(0, requiredQuantity - receivedQuantity);
    }

    public double getFulfilmentPercent() {
        double percent = receivedQuantity * 100.0 / requiredQuantity;
        return Math.min(100.0, percent);
    }
}