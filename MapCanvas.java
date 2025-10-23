package frontend;

import backend.Cab;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MapCanvas extends JPanel {
    private String src, dst;
    private boolean path;
    private Random rnd = new Random();

    // Map to store simulated distance (in km) from a fixed starting point (e.g., SRM)
    private static final Map<String, Double> LOCATION_DISTANCES = new HashMap<>();
    
    // NEW: Map to store simulated screen coordinates for drawing (X, Y)
    private static final Map<String, Point> LOCATION_COORDINATES = new HashMap<>();
    
    static {
        // --- Simulated Distances (Used for ETA/Fare calculation) ---
        LOCATION_DISTANCES.put("SRM University", 0.0);
        LOCATION_DISTANCES.put("Your Location", 0.0);
        LOCATION_DISTANCES.put("Gudvancheri", 5.0);
        LOCATION_DISTANCES.put("Vandalur", 15.0);
        LOCATION_DISTANCES.put("Tambram", 25.0);
        LOCATION_DISTANCES.put("Chennai Central", 60.0);
        LOCATION_DISTANCES.put("Pondicherry", 150.0);
        // ... (other distances remain the same) ...
        LOCATION_DISTANCES.put("Tambram Sanatorium", 28.0);
        LOCATION_DISTANCES.put("Chromepet", 35.0);
        LOCATION_DISTANCES.put("Saidapet", 45.0);
        LOCATION_DISTANCES.put("Pallavaram", 48.0);
        LOCATION_DISTANCES.put("Tirusulam", 50.0);
        LOCATION_DISTANCES.put("Meenambakkam", 52.0);
        LOCATION_DISTANCES.put("St. Thomas Mount", 55.0);
        LOCATION_DISTANCES.put("Guindy", 58.0);
        LOCATION_DISTANCES.put("Mambalam", 62.0);
        LOCATION_DISTANCES.put("Kodambakkam", 65.0);
        LOCATION_DISTANCES.put("Velachery", 55.0);
        LOCATION_DISTANCES.put("Chennai Egmore", 65.0);
        LOCATION_DISTANCES.put("Chennai Park", 68.0);
        LOCATION_DISTANCES.put("Perambur", 70.0);
        LOCATION_DISTANCES.put("Thiruvallur", 90.0);
        LOCATION_DISTANCES.put("Arakkonam", 110.0);
        LOCATION_DISTANCES.put("Gummidipundi", 120.0);
        LOCATION_DISTANCES.put("Chennai Beach", 65.0);
        LOCATION_DISTANCES.put("Besant Nagar", 75.0);
        LOCATION_DISTANCES.put("Kovalam", 80.0);
        
        // --- Simulated Coordinates (Used for drawing) ---
        // Coordinates (X, Y) are chosen based on a 400x400 map size.
        LOCATION_COORDINATES.put("SRM University", new Point(50, 350)); // Bottom-Left (Start)
        LOCATION_COORDINATES.put("Your Location", new Point(50, 350)); 
        LOCATION_COORDINATES.put("Gudvancheri", new Point(70, 320));
        LOCATION_COORDINATES.put("Vandalur", new Point(90, 280));
        LOCATION_COORDINATES.put("Tambram", new Point(120, 250));
        LOCATION_COORDINATES.put("Chennai Central", new Point(350, 50)); // Top-Right (End of Chennai)
        LOCATION_COORDINATES.put("Pondicherry", new Point(380, 380)); // Far away
        // Other Coordinates (simulated spread across the map)
        LOCATION_COORDINATES.put("Tambram Sanatorium", new Point(130, 240));
        LOCATION_COORDINATES.put("Chromepet", new Point(150, 220));
        LOCATION_COORDINATES.put("Saidapet", new Point(180, 180));
        LOCATION_COORDINATES.put("Pallavaram", new Point(200, 160));
        LOCATION_COORDINATES.put("Tirusulam", new Point(220, 140));
        LOCATION_COORDINATES.put("Meenambakkam", new Point(240, 120));
        LOCATION_COORDINATES.put("St. Thomas Mount", new Point(260, 100));
        LOCATION_COORDINATES.put("Guindy", new Point(280, 80));
        LOCATION_COORDINATES.put("Mambalam", new Point(300, 60));
        LOCATION_COORDINATES.put("Kodambakkam", new Point(320, 40));
        LOCATION_COORDINATES.put("Velachery", new Point(250, 200));
        LOCATION_COORDINATES.put("Chennai Egmore", new Point(340, 70));
        LOCATION_COORDINATES.put("Chennai Park", new Point(350, 60));
        LOCATION_COORDINATES.put("Perambur", new Point(360, 40));
        LOCATION_COORDINATES.put("Thiruvallur", new Point(20, 100));
        LOCATION_COORDINATES.put("Arakkonam", new Point(10, 50));
        LOCATION_COORDINATES.put("Gummidipundi", new Point(30, 20));
        LOCATION_COORDINATES.put("Chennai Beach", new Point(370, 70));
        LOCATION_COORDINATES.put("Besant Nagar", new Point(300, 180));
        LOCATION_COORDINATES.put("Kovalam", new Point(100, 380));
    }

    public MapCanvas() {
        setPreferredSize(new Dimension(400, 400));
        setBackground(new Color(245, 245, 245));
    }

    public void showPath(String s, String d) {
        src = s; dst = d; path = true;
        repaint();
    }

    // --- ETA/FARE LOGIC (UNCHANGED FROM LAST STEP) ---
    public double estimateFare(Cab c, String source, String destination) {
        double srcDist = LOCATION_DISTANCES.getOrDefault(source, 50.0);
        double dstDist = LOCATION_DISTANCES.getOrDefault(destination, 50.0);
        double travelDistance = Math.abs(dstDist - srcDist);
        if (travelDistance < 1.0) travelDistance = 1.0; 
        double basePrice = (travelDistance * 15.0) + 50.0;
        
        double multiplier = switch (c.getCategory()) {
            case "Luxury" -> 2.0;
            case "Premium" -> 1.5;
            default -> 1.0;
        };
        return basePrice * multiplier;
    }

    public int estimateETA(String source, String destination) {
        double srcDist = LOCATION_DISTANCES.getOrDefault(source, 50.0);
        double dstDist = LOCATION_DISTANCES.getOrDefault(destination, 50.0);
        double travelDistance = Math.abs(dstDist - srcDist);
        if (travelDistance < 1.0) travelDistance = 1.0;

        int baseTime = (int) (travelDistance * 1.5);
        int eta = baseTime + rnd.nextInt(5);
        
        if (eta < 5) return 5; 
        return eta;
    }
    // ---------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (path && !src.isEmpty() && !dst.isEmpty()) {
            // Get coordinates for Source and Destination
            Point srcPoint = LOCATION_COORDINATES.getOrDefault(src, new Point(50, 350)); // Default to SRM/Start
            Point dstPoint = LOCATION_COORDINATES.getOrDefault(dst, new Point(350, 50)); // Default to Chennai Central/End

            // 1. Draw Destination Marker
            g2.setColor(Color.RED.darker());
            g2.fillOval(dstPoint.x - 5, dstPoint.y - 5, 10, 10);
            g2.drawString(dst, dstPoint.x + 8, dstPoint.y + 5);
            
            // 2. Draw Source Marker
            g2.setColor(Color.BLUE.darker());
            g2.fillOval(srcPoint.x - 5, srcPoint.y - 5, 10, 10);
            g2.drawString(src, srcPoint.x + 8, srcPoint.y - 5);
            
            // 3. Draw Route Line
            g2.setColor(Color.GRAY);
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(srcPoint.x, srcPoint.y, dstPoint.x, dstPoint.y);
            
            // 4. Draw Simulated Cab (Midpoint of the journey)
            int midX = (srcPoint.x + dstPoint.x) / 2;
            int midY = (srcPoint.y + dstPoint.y) / 2;
            
            g2.setColor(Color.YELLOW.darker());
            g2.fillRect(midX - 10, midY - 6, 25, 12);
            g2.setColor(Color.BLACK);
            g2.drawString("Cab enroute...", midX - 35, midY - 10);
            
        } else {
            // Draw default message if no path is set (e.g., after reset)
            g2.drawString("Enter source & destination, then click Show Path.", 50, 200);
        }
    }
}