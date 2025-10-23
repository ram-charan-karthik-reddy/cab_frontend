package frontend;

import backend.*;
import javax.swing.*;
import java.awt.*;
import java.util.Date;

public class RegisterPanel extends JPanel {
    public RegisterPanel(CabBookingApp app, Backend backend) {
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fullName = new JTextField(20);
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JTextField email = new JTextField(20);
        JTextField phone = new JTextField(20);
        JTextField location = new JTextField(20);
        JSpinner dob = new JSpinner(new SpinnerDateModel());
        dob.setEditor(new JSpinner.DateEditor(dob, "dd-MM-yyyy"));

        String[] labels = {"Full Name:", "Username:", "Password:", "Email:", "Phone:", "Location:", "DOB:"};
        Component[] fields = {fullName, username, password, email, phone, location, dob};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            p.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            p.add(fields[i], gbc);
        }

        gbc.gridy++;
        JButton registerBtn = new JButton("Register");
        JButton backBtn = new JButton("Back");
        gbc.gridx = 0; p.add(backBtn, gbc);
        gbc.gridx = 1; p.add(registerBtn, gbc);

        add(p, BorderLayout.CENTER);

        backBtn.addActionListener(e -> app.show("login"));

        registerBtn.addActionListener(e -> {
            if (username.getText().trim().isEmpty() || new String(password.getPassword()).isEmpty()) {
                JOptionPane.showMessageDialog(app.getFrame(), "Username & Password required!");
                return;
            }
            if (backend.userExists(username.getText())) {
                JOptionPane.showMessageDialog(app.getFrame(), "Username already taken!");
                return;
            }
            backend.registerUser(new User(fullName.getText(), username.getText(),
                    email.getText(), location.getText(),
                    new String(password.getPassword()), phone.getText(),
                    (Date) dob.getValue()));
            JOptionPane.showMessageDialog(app.getFrame(), "Registration successful!");
            app.show("login");
        });
    }
}
