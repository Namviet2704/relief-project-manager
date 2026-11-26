package reliefmanager.service;

import java.awt.Point;

/**
 * Converts geographic coordinates to pixel positions on a map image and back.
 * Uses a simple linear mapping, which is accurate enough for a small area such as a city.
 */
public class MapProjection {

    /** A latitude/longitude pair. */
    public record LatLon(double latitude, double longitude) {}

    private final double north;
    private final double south;
    private final double west;
    private final double east;
    private final int width;
    private final int height;

    /**
     * @param north  latitude of the top edge of the image
     * @param south  latitude of the bottom edge
     * @param west   longitude of the left edge
     * @param east   longitude of the right edge
     * @param width  image width in pixels
     * @param height image height in pixels
     */
    public MapProjection(double north, double south, double west, double east, int width, int height) {
        if (north <= south || east <= west) {
            throw new IllegalArgumentException("North must be greater than south and east greater than west");
        }
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Image size must be positive");
        }
        this.north = north;
        this.south = south;
        this.west = west;
        this.east = east;
        this.width = width;
        this.height = height;
    }

    public Point toPixel(double latitude, double longitude) {
        int x = (int) Math.round((longitude - west) / (east - west) * width);
        int y = (int) Math.round((north - latitude) / (north - south) * height);
        return new Point(x, y);
    }

    public LatLon toLatLon(int x, int y) {
        double longitude = west + (double) x / width * (east - west);
        double latitude = north - (double) y / height * (north - south);
        return new LatLon(latitude, longitude);
    }

    /** True if the coordinates are inside the area shown by the map image. */
    public boolean contains(double latitude, double longitude) {
        return latitude >= south && latitude <= north && longitude >= west && longitude <= east;
    }
}