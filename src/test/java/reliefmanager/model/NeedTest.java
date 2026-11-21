package reliefmanager.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NeedTest {

    private Need need;

    @BeforeEach
    void setUp() {
        need = new Need(new ItemCategory("Drinking water", "bottles"), 500);
    }

    @Test
    void newNeedHasZeroPercent() {
        assertEquals(0.0, need.getFulfilmentPercent(), 0.001);
    }

    @Test
    void partialDonationGivesCorrectPercent() {
        need.addReceived(350);
        assertEquals(70.0, need.getFulfilmentPercent(), 0.001);
    }

    @Test
    void overDonationIsCappedAt100Percent() {
        need.addReceived(600);
        assertEquals(100.0, need.getFulfilmentPercent(), 0.001);
    }

    @Test
    void missingQuantityIsNeverNegative() {
        need.addReceived(600);
        assertEquals(0, need.getMissingQuantity());
    }

    @Test
    void missingQuantityAfterPartialDonation() {
        need.addReceived(120);
        assertEquals(380, need.getMissingQuantity());
    }

    @Test
    void zeroRequiredQuantityIsRejected() {
        ItemCategory blankets = new ItemCategory("Blankets", "pieces");
        assertThrows(IllegalArgumentException.class, () -> new Need(blankets, 0));
    }

    @Test
    void nonPositiveDonationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> need.addReceived(0));
        assertThrows(IllegalArgumentException.class, () -> need.addReceived(-5));
    }

    @Test
    void removingMoreThanReceivedStopsAtZero() {
        need.addReceived(100);
        need.removeReceived(150);
        assertEquals(0, need.getReceivedQuantity());
    }
}