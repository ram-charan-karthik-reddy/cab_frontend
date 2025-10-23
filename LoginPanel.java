package frontend;

import backend.*;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPanel(CabBookingApp app, Backend backend) {
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Login");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        form.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Sign Up");
        form.add(loginBtn, gbc);
        gbc.gridx = 1;
        form.add(signupBtn, gbc);

        add(form, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> {
            String uname = usernameField.getText().trim();
            String pwd = new String(passwordField.getPassword());
            if (uname.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(app.frame, "Enter username and password!");
                return;
            }
            // Perform the login attempt
            User u = backend.login(uname, pwd);
            
            // CRITICAL FIX: Run post-login actions safely on the Event Dispatch Thread (EDT)
            SwingUtilities.invokeLater(() -> {
                if (u != null) {
                    // SUCCESSFUL LOGIN
                    app.currentUser = u; 
                    
                    // Initialization of map components happens here
                    app.initializeMapComponents(); 
                    
                    if (app.frame != null) {
                        JOptionPane.showMessageDialog(app.frame, "Login successful! Welcome, " + app.currentUser.getFullName());
                    }

                    // Resetting the map panel state before showing it
                    app.mapPanel.resetTripDetails(); 
                    
                    // Transition to the map screen
                    app.layout.show(app.mainPanel, app.MAP);
                } else {
                    // FAILED LOGIN
                    if (app.frame != null) {
                        JOptionPane.showMessageDialog(app.frame, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
        });

        signupBtn.addActionListener(e -> app.layout.show(app.mainPanel, app.REGISTER));
    }
}