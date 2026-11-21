package reliefmanager.model;

public enum DisasterType {
    FLOOD("Flood"),
    FIRE("Fire"),
    STORM("Storm"),
    EARTHQUAKE("Earthquake"),
    POVERTY("Poverty"),
    OTHER("Other");

    private final String displayName;

    DisasterType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}