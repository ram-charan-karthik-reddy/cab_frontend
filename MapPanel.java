package frontend;

import backend.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter; 
import java.awt.event.FocusEvent;   
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;

public class MapPanel extends JPanel {
    
    private JComboBox<String> srcComboBox; 
    private JComboBox<String> dstComboBox; 
    
    private JList<Cab> cabList;
    private DefaultListModel<Cab> model = new DefaultListModel<>();
    private MapCanvas canvas;
    private Backend backend; 
    
    private final String DEFAULT_SOURCE = "Your Location";
    private final String DEFAULT_DESTINATION = "Destination";

    // Hardcoded list of destinations for auto-complete logic
    private final String[] ALL_DESTINATIONS = {
        "SRM University", DEFAULT_SOURCE, DEFAULT_DESTINATION, "Gudvancheri", "Vandalur", "Tambram", 
        "Tambram Sanatorium", "Chromepet", "Saidapet", "Pallavaram", "Tirusulam", 
        "Meenambakkam", "St. Thomas Mount", "Guindy", "Mambalam", "Kodambakkam", 
        "Velachery", "Chennai Egmore", "Chennai Park", "Chennai Central", "Perambur", 
        "Thiruvallur", "Arakkonam", "Gummidipundi", "Chennai Beach", "Besant Nagar", 
        "Kovalam", "Pondicherry"
    };

    // Helper method for the auto-complete logic
    private void setupAutoComplete(JComboBox<String> comboBox) {
        comboBox.setEditable(true);
        comboBox.setPrototypeDisplayValue("Thirumayilai - This is a long city name"); 
        JTextField editor = (JTextField) comboBox.getEditor().getEditorComponent();

        final DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateList(comboBox); }
            public void removeUpdate(DocumentEvent e) { updateList(comboBox); }
            public void changedUpdate(DocumentEvent e) { updateList(comboBox); }

            private void updateList(JComboBox<String> targetComboBox) {
                
                SwingUtilities.invokeLater(() -> {
                    JTextField currentEditor = (JTextField) targetComboBox.getEditor().getEditorComponent();
                    
                    // Temporarily remove listener to prevent infinite recursion
                    DocumentListener selfRef = this;
                    currentEditor.getDocument().removeDocumentListener(selfRef);
                    
                    String typedText = currentEditor.getText().trim();
                    List<String> filteredItems = new ArrayList<>();
                    
                    if (typedText.isEmpty()) {
                        Collections.addAll(filteredItems, ALL_DESTINATIONS);
                    } else {
                        for (String item : ALL_DESTINATIONS) {
                            if (item.toLowerCase().startsWith(typedText.toLowerCase())) {
                                filteredItems.add(item);
                            }
                        }
                    }

                    int position = currentEditor.getCaretPosition();
                    DefaultComboBoxModel<String> comboModel = new DefaultComboBoxModel<>(filteredItems.toArray(new String[0]));
                    targetComboBox.setModel(comboModel);
                    
                    // Restore only the cursor position
                    if (position > typedText.length()) position = typedText.length();
                    currentEditor.setCaretPosition(position);
                    
                    if (!typedText.isEmpty() && filteredItems.size() > 0) {
                        if (targetComboBox.isShowing()) {
                            targetComboBox.setPopupVisible(true);
                        }
                    } else if (typedText.isEmpty()) {
                        targetComboBox.setPopupVisible(false);
                        targetComboBox.setModel(new DefaultComboBoxModel<>(ALL_DESTINATIONS)); 
                    }
                    
                    // Re-add listener
                    currentEditor.getDocument().addDocumentListener(selfRef);
                });
            }
        };
        
        // Add the listener reference
        editor.getDocument().addDocumentListener(listener);
        
        // Key Listener (Ensures popup is visible when typing)
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_ENTER) {
                    comboBox.setPopupVisible(true);
                }
            }
        });
        
        // FINAL FIX: Add a Focus Listener to ensure the list displays when the user clicks the field.
        editor.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                // Ensure the current text is used for filtering when gaining focus
                String currentText = editor.getText().trim();
                if (currentText.isEmpty() || currentText.equals(DEFAULT_SOURCE) || currentText.equals(DEFAULT_DESTINATION)) {
                    // If empty, force the full list to be set and show the popup
                    comboBox.setModel(new DefaultComboBoxModel<>(ALL_DESTINATIONS));
                    comboBox.setPopupVisible(true);
                } else {
                    // If text exists, let the DocumentListener handle the filtering
                    // But explicitly ensure the popup is visible
                    comboBox.setPopupVisible(true);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                // Close the popup when focus is lost
                comboBox.setPopupVisible(false);
            }
        });
        
        comboBox.setModel(new DefaultComboBoxModel<>(ALL_DESTINATIONS));
    }
    
    // Map data for dynamic calculations and drawing
    private static final Map<String, Double> LOCATION_DISTANCES = new HashMap<>();
    private static final Map<String, Point> LOCATION_COORDINATES = new HashMap<>();
    
    static {
        // [Distances Setup]
        LOCATION_DISTANCES.put("SRM University", 0.0);
        LOCATION_DISTANCES.put("Your Location", 0.0);
        LOCATION_DISTANCES.put("Gudvancheri", 5.0);
        LOCATION_DISTANCES.put("Vandalur", 15.0);
        LOCATION_DISTANCES.put("Tambram", 25.0);
        LOCATION_DISTANCES.put("Chennai Central", 60.0);
        LOCATION_DISTANCES.put("Pondicherry", 150.0);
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
        
        // [Coordinates Setup]
        LOCATION_COORDINATES.put("SRM University", new Point(50, 350)); 
        LOCATION_COORDINATES.put("Your Location", new Point(50, 350)); 
        LOCATION_COORDINATES.put("Gudvancheri", new Point(70, 320));
        LOCATION_COORDINATES.put("Vandalur", new Point(90, 280));
        LOCATION_COORDINATES.put("Tambram", new Point(120, 250));
        LOCATION_COORDINATES.put("Chennai Central", new Point(350, 50)); 
        LOCATION_COORDINATES.put("Pondicherry", new Point(380, 380)); 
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
        LOCATION_COORDINATES.put("Perambur", new Point(360, 40)); // Corrected case sensitivity here
        LOCATION_COORDINATES.put("Thiruvallur", new Point(20, 100));
        LOCATION_COORDINATES.put("Arakkonam", new Point(10, 50));
        LOCATION_COORDINATES.put("Gummidipundi", new Point(30, 20));
        LOCATION_COORDINATES.put("Chennai Beach", new Point(370, 70));
        LOCATION_COORDINATES.put("Besant Nagar", new Point(300, 180));
        LOCATION_COORDINATES.put("Kovalam", new Point(100, 380));
    }

    public MapPanel(CabBookingApp app, Backend backend) {
        this.backend = backend;
        setLayout(new BorderLayout());
        
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT)); 
        
        JButton logout = new JButton("Logout");
        top.add(logout);
        add(top, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Enter Trip Details"));
        
        // --- Setup Auto-Complete ComboBoxes ---
        srcComboBox = new JComboBox<>(); 
        setupAutoComplete(srcComboBox);
        dstComboBox = new JComboBox<>(); 
        setupAutoComplete(dstComboBox);
        
        JButton show = new JButton("Show Path");
        form.add(new JLabel("Source:"));
        form.add(srcComboBox); 
        form.add(new JLabel("Destination:"));
        form.add(dstComboBox); 
        form.add(show);
        left.add(form, BorderLayout.NORTH);

        cabList = new JList<>(model);
        left.add(new JScrollPane(cabList), BorderLayout.CENTER);
        JButton book = new JButton("Book Selected Cab");
        left.add(book, BorderLayout.SOUTH);
        add(left, BorderLayout.WEST);

        canvas = new MapCanvas();
        add(canvas, BorderLayout.CENTER);

        backend.getCabs().forEach(model::addElement);
        
        // Initialize text fields AFTER all components are built
        resetTripDetails(); 

        // --- Action Listeners (Same logic) ---
        show.addActionListener(e -> {
            String selectedSrc = (String) srcComboBox.getEditor().getItem(); 
            String selectedDst = (String) dstComboBox.getEditor().getItem(); 
            if (selectedSrc.isEmpty() || selectedDst.isEmpty() || selectedSrc.equals(DEFAULT_SOURCE) || selectedDst.equals(DEFAULT_DESTINATION)) {
                JOptionPane.showMessageDialog(app.frame, "Please enter valid source and destination!");
                return;
            }
            canvas.showPath(selectedSrc, selectedDst); 
        });

        book.addActionListener(e -> {
            Cab c = cabList.getSelectedValue();
            String selectedSrc = (String) srcComboBox.getEditor().getItem();
            String selectedDst = (String) dstComboBox.getEditor().getItem();
            
            if (c == null) {
                JOptionPane.showMessageDialog(app.frame, "Select a cab first!");
                return;
            }
            if (selectedSrc.isEmpty() || selectedDst.isEmpty() || selectedSrc.equals(DEFAULT_SOURCE) || selectedDst.equals(DEFAULT_DESTINATION)) {
                JOptionPane.showMessageDialog(app.frame, "Please enter valid source and destination!");
                return;
            }

            double fare = estimateFare(c, selectedSrc, selectedDst); 
            int eta = estimateETA(selectedSrc, selectedDst); 
            
            Booking b = new Booking(app.currentUser.getUsername(), c.getId(),
                    selectedSrc, selectedDst, new Date(), fare, eta, c);
            
            backend.addBooking(b);
            app.journeyPanel.setBooking(b);
            app.show(app.JOURNEY);
        });

        logout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(app.frame, "Are you sure you want to exit the application?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0); 
            }
        });
    }
    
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
        int eta = baseTime + new Random().nextInt(5);
        
        if (eta < 5) return 5; 
        return eta;
    }
    
    public void refreshCabs() {
        if (model.isEmpty()) {
            backend.getCabs().forEach(model::addElement);
        }
    }
    
    // Final, robust reset method
    public void resetTripDetails() {
        // Use invokeLater to ensure the reset happens after all drawing is complete
        SwingUtilities.invokeLater(() -> {
            
            // 1. Set the selected item first. This loads the full list into the model.
            srcComboBox.setSelectedItem(DEFAULT_SOURCE);
            dstComboBox.setSelectedItem(DEFAULT_DESTINATION);
            
            // 2. Clear the text fields and restore the full model list
            JTextField srcEditor = (JTextField) srcComboBox.getEditor().getEditorComponent();
            JTextField dstEditor = (JTextField) dstComboBox.getEditor().getEditorComponent();

            // Ensure the text field physically shows the default text (no auto-complete confusion)
            srcEditor.setText(DEFAULT_SOURCE);
            dstEditor.setText(DEFAULT_DESTINATION);

            // 3. Clear the canvas and selection
            canvas.showPath("", ""); 
            cabList.clearSelection();
            
            // Final sanity check: Force the cursor back to the start
            srcEditor.setCaretPosition(0);
            dstEditor.setCaretPosition(0);
        });
    }
}