package reliefmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A relief project for a case of need or a disaster-affected area. */
public class Project implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private Location location;
    private DisasterType disasterType;
    private Urgency urgency;
    private final LocalDate createdDate;

    /** Needs of this project, one per item category, in the order they were added. */
    private final Map<ItemCategory, Need> needs = new LinkedHashMap<>();
    private final List<Donation> donations = new ArrayList<>();

    public Project(String name, String description, Location location,
                   DisasterType disasterType, Urgency urgency) {
        setName(name);
        setDescription(description);
        setLocation(location);
        setDisasterType(disasterType);
        setUrgency(urgency);
        this.createdDate = LocalDate.now();
    }

    // ---------- Basic data ----------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Project name must not be empty");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = Objects.requireNonNull(location, "Location must not be null");
    }

    public DisasterType getDisasterType() {
        return disasterType;
    }

    public void setDisasterType(DisasterType disasterType) {
        this.disasterType = Objects.requireNonNull(disasterType, "Disaster type must not be null");
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = Objects.requireNonNull(urgency, "Urgency must not be null");
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    // ---------- Item categories and needs ----------

    /** Adds a new item category with its required quantity. Names must be unique (ignoring case). */
    public void addCategory(ItemCategory category, int requiredQuantity) {
        Objects.requireNonNull(category, "Category must not be null");
        if (needs.containsKey(category)) {
            throw new IllegalArgumentException("Category already exists: " + category.getName());
        }
        needs.put(category, new Need(category, requiredQuantity));
    }

    /** Removes a category, its need and all donations made to it. */
    public void removeCategory(ItemCategory category) {
        if (needs.remove(category) == null) {
            throw new IllegalArgumentException("Unknown category: " + category);
        }
        donations.removeIf(d -> d.getCategory().equals(category));
    }

    public void setRequiredQuantity(ItemCategory category, int requiredQuantity) {
        getNeed(category).setRequiredQuantity(requiredQuantity);
    }

    public Need getNeed(ItemCategory category) {
        Need need = needs.get(category);
        if (need == null) {
            throw new IllegalArgumentException("Unknown category: " + category);
        }
        return need;
    }

    public Collection<Need> getNeeds() {
        return Collections.unmodifiableCollection(needs.values());
    }

    public List<ItemCategory> getCategories() {
        return List.copyOf(needs.keySet());
    }

    // ---------- Donations ----------

    /** Records a donation and increases the received quantity of its category. */
    public void recordDonation(Donation donation) {
        Objects.requireNonNull(donation, "Donation must not be null");
        getNeed(donation.getCategory()).addReceived(donation.getQuantity());
        donations.add(donation);
    }

    /** Deletes a donation and decreases the received quantity of its category. */
    public void removeDonation(Donation donation) {
        if (!donations.remove(donation)) {
            throw new IllegalArgumentException("Donation does not belong to this project");
        }
        getNeed(donation.getCategory()).removeReceived(donation.getQuantity());
    }

    public List<Donation> getDonations() {
        return Collections.unmodifiableList(donations);
    }

    public boolean hasDonationsFrom(VolunteerTeam team) {
        return donations.stream().anyMatch(d -> d.getTeam() == team);
    }

    // ---------- Progress ----------

    /** Average fulfilment percentage of all needs; 0 if the project has no needs yet. */
    public double getFulfilmentPercent() {
        return needs.values().stream()
                .mapToDouble(Need::getFulfilmentPercent)
                .average()
                .orElse(0.0);
    }

    /** The need with the lowest fulfilment percentage, if the project has any needs. */
    public Optional<Need> getMostMissingNeed() {
        return needs.values().stream()
                .min(Comparator.comparingDouble(Need::getFulfilmentPercent));
    }

    @Override
    public String toString() {
        return name;
    }
}