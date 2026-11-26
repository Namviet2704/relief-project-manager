package reliefmanager.service;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import org.junit.jupiter.api.Test;

class MapProjectionTest {

    // A map image of 800 x 400 pixels showing latitude 47.4–47.6 and longitude 18.9–19.3
    private final MapProjection projection = new MapProjection(47.6, 47.4, 18.9, 19.3, 800, 400);

    @Test
    void cornersMapToImageCorners() {
        assertEquals(new Point(0, 0), projection.toPixel(47.6, 18.9));
        assertEquals(new Point(800, 400), projection.toPixel(47.4, 19.3));
    }

    @Test
    void centreMapsToImageCentre() {
        assertEquals(new Point(400, 200), projection.toPixel(47.5, 19.1));
    }

    @Test
    void convertingToPixelAndBackGivesOriginalCoordinates() {
        Point p = projection.toPixel(47.4973, 19.0402);
        MapProjection.LatLon back = projection.toLatLon(p.x, p.y);
        assertEquals(47.4973, back.latitude(), 0.001);
        assertEquals(19.0402, back.longitude(), 0.001);
    }

    @Test
    void containsChecksMapArea() {
        assertTrue(projection.contains(47.5, 19.0));
        assertFalse(projection.contains(48.0, 19.0));
    }

    @Test
    void invalidBoundsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new MapProjection(47.4, 47.6, 18.9, 19.3, 800, 400));
    }
}