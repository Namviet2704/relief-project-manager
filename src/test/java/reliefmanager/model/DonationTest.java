package reliefmanager.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DonationTest {

    private final VolunteerTeam team = new VolunteerTeam("BME Volunteers", "", "");
    private final ItemCategory water = new ItemCategory("Water", "bottles");

    @Test
    void validDonationIsCreated() {
        Donation d = new Donation(team, water, 50, LocalDate.of(2026, 11, 20));
        assertEquals(50, d.getQuantity());
        assertEquals(team, d.getTeam());
    }

    @Test
    void nonPositiveQuantityIsRejected() {
        LocalDate today = LocalDate.now();
        assertThrows(IllegalArgumentException.class, () -> new Donation(team, water, 0, today));
        assertThrows(IllegalArgumentException.class, () -> new Donation(team, water, -10, today));
    }

    @Test
    void emptyTeamNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new VolunteerTeam("", "", ""));
    }
}