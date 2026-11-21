package reliefmanager.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProjectTest {

    private Project project;
    private ItemCategory water;
    private ItemCategory blankets;
    private VolunteerTeam team;

    @BeforeEach
    void setUp() {
        project = new Project("Flood in Szentendre", "Houses near the river are flooded",
                new Location("Szentendre", 47.67, 19.07), DisasterType.FLOOD, Urgency.HIGH);
        water = new ItemCategory("Drinking water", "bottles");
        blankets = new ItemCategory("Blankets", "pieces");
        project.addCategory(water, 500);
        project.addCategory(blankets, 200);
        team = new VolunteerTeam("BME Volunteers", "Anna Kiss", "anna@example.com");
    }

    private Donation donation(ItemCategory category, int quantity) {
        return new Donation(team, category, quantity, LocalDate.of(2026, 11, 20));
    }

    @Test
    void projectWithoutNeedsHasZeroPercent() {
        Project empty = new Project("Empty", "", new Location("Budapest", 47.5, 19.04),
                DisasterType.OTHER, Urgency.LOW);
        assertEquals(0.0, empty.getFulfilmentPercent(), 0.001);
    }

    @Test
    void projectPercentIsAverageOfNeeds() {
        project.recordDonation(donation(water, 500));    // 100%
        project.recordDonation(donation(blankets, 100)); // 50%
        assertEquals(75.0, project.getFulfilmentPercent(), 0.001);
    }

    @Test
    void recordingDonationUpdatesNeed() {
        project.recordDonation(donation(water, 350));
        assertEquals(350, project.getNeed(water).getReceivedQuantity());
        assertEquals(1, project.getDonations().size());
    }

    @Test
    void donationForUnknownCategoryIsRejected() {
        ItemCategory tents = new ItemCategory("Tents", "pieces");
        assertThrows(IllegalArgumentException.class, () -> project.recordDonation(donation(tents, 5)));
        assertTrue(project.getDonations().isEmpty());
    }

    @Test
    void duplicateCategoryIgnoringCaseIsRejected() {
        ItemCategory sameName = new ItemCategory("drinking WATER", "litres");
        assertThrows(IllegalArgumentException.class, () -> project.addCategory(sameName, 100));
    }

    @Test
    void removingCategoryAlsoRemovesItsDonations() {
        project.recordDonation(donation(water, 100));
        project.recordDonation(donation(blankets, 50));
        project.removeCategory(water);
        assertEquals(1, project.getCategories().size());
        assertEquals(1, project.getDonations().size());
        assertEquals(blankets, project.getDonations().get(0).getCategory());
    }

    @Test
    void removingDonationDecreasesReceivedQuantity() {
        Donation d = donation(water, 200);
        project.recordDonation(d);
        project.removeDonation(d);
        assertEquals(0, project.getNeed(water).getReceivedQuantity());
        assertTrue(project.getDonations().isEmpty());
    }

    @Test
    void mostMissingNeedHasLowestPercent() {
        project.recordDonation(donation(water, 400));   // 80%
        project.recordDonation(donation(blankets, 20)); // 10%
        assertEquals(blankets, project.getMostMissingNeed().orElseThrow().getCategory());
    }

    @Test
    void hasDonationsFromDetectsTeam() {
        VolunteerTeam otherTeam = new VolunteerTeam("Red Cross", "", "");
        project.recordDonation(donation(water, 10));
        assertTrue(project.hasDonationsFrom(team));
        assertFalse(project.hasDonationsFrom(otherTeam));
    }

    @Test
    void emptyProjectNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> project.setName("  "));
    }
}