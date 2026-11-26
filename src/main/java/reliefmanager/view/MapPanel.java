package reliefmanager.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import javax.swing.JPanel;

import reliefmanager.model.Location;
import reliefmanager.model.Project;
import reliefmanager.service.FulfilmentLevel;
import reliefmanager.service.MapProjection;
import reliefmanager.service.ProjectService;

/** Draws the map image and one coloured marker per project, using Graphics2D. */
public class MapPanel extends JPanel {

    // Geographic area shown by the map image. Must match the exported image!
    public static final double NORTH = 47.6487;
    public static final double SOUTH = 47.3581;
    public static final double WEST = 18.8326;
    public static final double EAST = 19.3288;
    private static final String IMAGE_RESOURCE = "/budapest.png";

    private static final Color RED = new Color(220, 53, 69);
    private static final Color YELLOW = new Color(240, 173, 0);
    private static final Color GREEN = new Color(40, 167, 69);

    private final ProjectService service;
    private final BufferedImage mapImage;
    private final MapProjection projection;
    private Project selectedProject;

    private Consumer<Project> onProjectClicked = p -> { };
    private BiConsumer<Double, Double> onEmptySpotClicked = (lat, lon) -> { };

    // How the image is currently drawn: image pixel * scale + offset = panel pixel
    private double scale = 1;
    private int offsetX;
    private int offsetY;

    public MapPanel(ProjectService service) {
        this.service = service;
        this.mapImage = loadImage();
        this.projection = mapImage == null ? null
                : new MapProjection(NORTH, SOUTH, WEST, EAST, mapImage.getWidth(), mapImage.getHeight());

        setBackground(new Color(235, 238, 242));
        setToolTipText("");   // turns tooltips on; the text comes from getToolTipText(MouseEvent)

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void setOnProjectClicked(Consumer<Project> listener) {
        this.onProjectClicked = listener;
    }

    public void setOnEmptySpotClicked(BiConsumer<Double, Double> listener) {
        this.onEmptySpotClicked = listener;
    }

    public void setSelectedProject(Project project) {
        this.selectedProject = project;
        repaint();
    }

    /** True if the coordinates are inside the area shown by the map image. */
    public boolean isOnMap(double latitude, double longitude) {
        return projection != null && projection.contains(latitude, longitude);
    }

    private static BufferedImage loadImage() {
        URL url = MapPanel.class.getResource(IMAGE_RESOURCE);
        if (url == null) {
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            return null;
        }
    }

    // ---------- Drawing ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (mapImage == null) {
            drawCentredText(g2, "Map image not found: put budapest.png into src/main/resources");
        } else {
            updateTransform();
            g2.drawImage(mapImage, offsetX, offsetY,
                    (int) Math.round(mapImage.getWidth() * scale),
                    (int) Math.round(mapImage.getHeight() * scale), null);
            for (Project p : service.getProjects()) {
                drawMarker(g2, p);
            }
            drawLegend(g2);
            drawAttribution(g2);
        }
        g2.dispose();
    }

    /** Fits the image into the panel, keeping its proportions, and centres it. */
    private void updateTransform() {
        scale = Math.min((double) getWidth() / mapImage.getWidth(),
                         (double) getHeight() / mapImage.getHeight());
        offsetX = (int) ((getWidth() - mapImage.getWidth() * scale) / 2);
        offsetY = (int) ((getHeight() - mapImage.getHeight() * scale) / 2);
    }

    /** Position of a project's marker on the panel, or null if it is outside the map area. */
    private Point markerPosition(Project p) {
        Location loc = p.getLocation();
        if (!projection.contains(loc.latitude(), loc.longitude())) {
            return null;
        }
        Point img = projection.toPixel(loc.latitude(), loc.longitude());
        return new Point(offsetX + (int) Math.round(img.x * scale),
                         offsetY + (int) Math.round(img.y * scale));
    }

    /** More urgent projects get bigger markers: 6, 8, 10 or 12 pixels. */
    private static int radiusFor(Project p) {
        return 6 + 2 * p.getUrgency().ordinal();
    }

    private static Color colorFor(double percent) {
        return switch (FulfilmentLevel.of(percent)) {
            case LOW -> RED;
            case MEDIUM -> YELLOW;
            case HIGH -> GREEN;
        };
    }

    private void drawMarker(Graphics2D g2, Project p) {
        Point pos = markerPosition(p);
        if (pos == null) {
            return;
        }
        int r = radiusFor(p);

        g2.setColor(new Color(0, 0, 0, 60));                        // shadow
        g2.fillOval(pos.x - r + 2, pos.y - r + 2, 2 * r, 2 * r);

        g2.setColor(colorFor(p.getFulfilmentPercent()));            // marker
        g2.fillOval(pos.x - r, pos.y - r, 2 * r, 2 * r);

        g2.setStroke(new BasicStroke(2f));                          // white border
        g2.setColor(Color.WHITE);
        g2.drawOval(pos.x - r, pos.y - r, 2 * r, 2 * r);

        if (p == selectedProject) {                                 // ring around the selected project
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(new Color(30, 30, 30));
            g2.drawOval(pos.x - r - 5, pos.y - r - 5, 2 * r + 10, 2 * r + 10);
        }
    }

    private void drawLegend(Graphics2D g2) {
        String[] labels = {"Below 40 %", "40 – 79 %", "80 % or more"};
        Color[] colors = {RED, YELLOW, GREEN};
        int x = 12;
        int y = getHeight() - 100;

        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRoundRect(x, y, 140, 88, 10, 10);

        g2.setColor(Color.DARK_GRAY);
        g2.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Fulfilment", x + 10, y + 20);

        g2.setFont(getFont().deriveFont(12f));
        for (int i = 0; i < labels.length; i++) {
            int rowY = y + 32 + i * 18;
            g2.setColor(colors[i]);
            g2.fillOval(x + 10, rowY, 12, 12);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(labels[i], x + 30, rowY + 11);
        }
    }

    private void drawAttribution(Graphics2D g2) {
        String text = "© OpenStreetMap contributors";
        g2.setFont(getFont().deriveFont(11f));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 10;
        int h = fm.getHeight() + 2;
        int x = getWidth() - w - 6;
        int y = getHeight() - h - 6;
        g2.setColor(new Color(255, 255, 255, 200));
        g2.fillRect(x, y, w, h);
        g2.setColor(Color.DARK_GRAY);
        g2.drawString(text, x + 5, y + fm.getAscent() + 1);
    }

    private void drawCentredText(Graphics2D g2, String text) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.DARK_GRAY);
        g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, getHeight() / 2);
    }

    // ---------- Mouse ----------

    /** The project whose marker is at the given panel position, or null. */
    private Project projectAt(int x, int y) {
        if (projection == null) {
            return null;
        }
        Project found = null;
        for (Project p : service.getProjects()) {
            Point pos = markerPosition(p);
            if (pos != null && pos.distance(x, y) <= radiusFor(p) + 3) {
                found = p;   // the last one is drawn on top, so it wins
            }
        }
        return found;
    }

    private void handleClick(int x, int y) {
        if (projection == null) {
            return;
        }
        Project clicked = projectAt(x, y);
        if (clicked != null) {
            onProjectClicked.accept(clicked);
            return;
        }
        int imgX = (int) Math.round((x - offsetX) / scale);
        int imgY = (int) Math.round((y - offsetY) / scale);
        if (imgX < 0 || imgY < 0 || imgX > mapImage.getWidth() || imgY > mapImage.getHeight()) {
            return;   // clicked outside the image
        }
        MapProjection.LatLon latLon = projection.toLatLon(imgX, imgY);
        onEmptySpotClicked.accept(latLon.latitude(), latLon.longitude());
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Project p = projectAt(e.getX(), e.getY());
        if (p == null) {
            return null;
        }
        return String.format("<html><b>%s</b><br>%s<br>%.0f %% fulfilled</html>",
                escape(p.getName()), escape(p.getLocation().placeName()), p.getFulfilmentPercent());
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}