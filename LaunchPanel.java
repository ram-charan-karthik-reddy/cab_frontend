package frontend;

import javax.swing.*;
import java.awt.*;

public class LaunchPanel extends JPanel {
    public LaunchPanel(CabBookingApp app) {
        setLayout(new GridBagLayout());
        setBackground(new Color(30, 100, 180));

        JLabel label = new JLabel("<html><center><span style='font-size:32px;color:white'>Cool Cab Services</span><br>"
                + "<span style='color:#e0f0ff'>Online Cab Booking System</span></center></html>");

    }
}
