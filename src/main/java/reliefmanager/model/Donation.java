package reliefmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/** A delivery of items from a volunteer team to a project. Cannot be changed once created. */
public class Donation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final VolunteerTeam team;
    private final ItemCategory category;
    private final int quantity;
    private final LocalDate date;

    public Donation(VolunteerTeam team, ItemCategory category, int quantity, LocalDate date) {
        this.team = Objects.requireNonNull(team, "Team must not be null");
        this.category = Objects.requireNonNull(category, "Category must not be null");
        this.date = Objects.requireNonNull(date, "Date must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
    }

    public VolunteerTeam getTeam() {
        return team;
    }

    public ItemCategory getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getDate() {
        return date;
    }
}