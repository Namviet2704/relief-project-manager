package reliefmanager.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ItemCategoryTest {

    @Test
    void namesAreComparedIgnoringCase() {
        ItemCategory a = new ItemCategory("Water", "bottles");
        ItemCategory b = new ItemCategory("water", "litres");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentNamesAreNotEqual() {
        assertNotEquals(new ItemCategory("Water", "bottles"), new ItemCategory("Food", "packages"));
    }

    @Test
    void nameIsTrimmed() {
        assertEquals("Blankets", new ItemCategory("  Blankets  ", "pieces").getName());
    }

    @Test
    void emptyNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ItemCategory("   ", "pieces"));
    }
}