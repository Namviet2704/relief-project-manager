package reliefmanager.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LocationTest {

    @Test
    void validLocationIsCreated() {
        Location loc = new Location("District VIII, Budapest", 47.49, 19.08);
        assertEquals("District VIII, Budapest", loc.placeName());
        assertEquals(47.49, loc.latitude(), 0.0001);
    }

    @Test
    void invalidLatitudeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Location("Nowhere", 91, 19));
    }

    @Test
    void invalidLongitudeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Location("Nowhere", 47, 181));
    }

    @Test
    void emptyPlaceNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Location("", 47, 19));
    }
}