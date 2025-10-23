package frontend;

import backend.Booking;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class JourneyPanel extends JPanel {
    private JTextArea area;

    public JourneyPanel(CabBookingApp app) {
        setLayout(new BorderLayout());
        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel btns = new JPanel();
        JButton back = new JButton("Back to Map");
        JButton done = new JButton("Finish");
        btns.add(back);
        btns.add(done);
        add(btns, BorderLayout.SOUTH);

        back.addActionListener(e -> app.show(app.MAP));
        
        // FIX: When finished, reset the MapPanel state before showing the map
        done.addActionListener(e -> {
            JOptionPane.showMessageDialog(app.frame, "Booking Completed!");
            app.mapPanel.resetTripDetails(); // Call the new reset method
            app.show(app.MAP);
        });
    }

    public void setBooking(Booking b) {
        // ... (this method remains the same) ...
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        area.setText("=== Journey Details ===\n\n"
                + "Booking ID: " + b.getBookingId() + "\n"
                + "Cab: " + b.getCab().getDisplayName() + "\n"
                + "From: " + b.getSource() + "\n"
                + "To: " + b.getDestination() + "\n"
                + "Time: " + sdf.format(b.getBookingTime()) + "\n"
                + "Estimated Fare: ₹" + String.format("%.2f", b.getFare()) + "\n"
                + "ETA: " + b.getEtaMinutes() + " mins\n\n"
                + "Status: Confirmed ✅");
    }
}