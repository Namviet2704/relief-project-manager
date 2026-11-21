package reliefmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;

/** A type of item that one project needs, e.g. "Drinking water" measured in "bottles". */
public class ItemCategory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String unit;

    public ItemCategory(String name, String unit) {
        this.name = requireText(name, "Name");
        this.unit = requireText(unit, "Unit");
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        return value.trim();
    }

    /** Categories are equal when their names match, ignoring upper and lower case. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemCategory other)) return false;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + unit + ")";
    }
}