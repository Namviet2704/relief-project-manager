package reliefmanager.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Where a project is: a place name and geographic coordinates.
 *
 * @param placeName human-readable name
 * @param latitude  between -90 and 90
 * @param longitude between -180 and 180
 */
public record Location(String placeName, double latitude, double longitude) implements Serializable {

    public Location {
        Objects.requireNonNull(placeName, "Place name must not be null");
        if (placeName.isBlank()) {
            throw new IllegalArgumentException("Place name must not be empty");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        placeName = placeName.trim();
    }
}