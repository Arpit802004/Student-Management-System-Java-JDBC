
package com.studentmanagement;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginGUI extends JFrame {

    private final AdminDAO adminDAO = new AdminDAO();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    private final Color NAVY = new Color(22, 34, 57);
    private final Color BLUE = new Color(55, 105, 225);

    public LoginGUI() {

        setTitle("Student Hub | Admin Login");
        setSize(850, 530);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createInterface();
    }

    private void createInterface() {

        JPanel root = new JPanel(new GridLayout(1, 2));

        // LEFT BRANDING PANEL
        JPanel left = new JPanel();
        left.setBackground(NAVY);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(75, 40, 50, 35));

        JLabel logo = new JLabel("S");
        logo.setForeground(Color.WHITE);
        logo.setBackground(BLUE);
        logo.setOpaque(true);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 40));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(65, 65));
        logo.setMaximumSize(new Dimension(65, 65));

        JLabel brand = new JLabel("STUDENT HUB");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 27));

        JLabel tagline = new JLabel(
            "<html>SMART STUDENT<br>MANAGEMENT SYSTEM</html>"
        );
        tagline.setForeground(new Color(190, 205, 230));
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JLabel technology = new JLabel("JAVA 21  |  JDBC  |  MYSQL");
        technology.setForeground(new Color(145, 165, 200));
        technology.setFont(new Font("Segoe UI", Font.BOLD, 11));

        left.add(logo);
        left.add(Box.createVerticalStrut(35));
        left.add(brand);
        left.add(Box.createVerticalStrut(15));
        left.add(tagline);
        left.add(Box.createVerticalGlue());
        left.add(technology);

        // RIGHT LOGIN PANEL
        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(BorderFactory.createEmptyBorder(75, 40, 50, 40));

        JLabel heading = new JLabel("Welcome Back!");
        heading.setForeground(NAVY);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 29));

        JLabel description = new JLabel("Sign in to your administrator account");
        description.setForeground(Color.GRAY);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        styleField(usernameField);
        styleField(passwordField);

        JLabel userLabel = createLabel("USERNAME");
        JLabel passLabel = createLabel("PASSWORD");

        loginButton = new JButton("SIGN IN");

        loginButton.setBackground(BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setMaximumSize(new Dimension(400, 45));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginButton.addActionListener(e -> login());

        statusLabel = new JLabel("Administrator access only");
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        right.add(heading);
        right.add(Box.createVerticalStrut(8));
        right.add(description);
        right.add(Box.createVerticalStrut(35));

        right.add(userLabel);
        right.add(Box.createVerticalStrut(8));
        right.add(usernameField);
        right.add(Box.createVerticalStrut(22));

        right.add(passLabel);
        right.add(Box.createVerticalStrut(8));
        right.add(passwordField);
        right.add(Box.createVerticalStrut(28));

        right.add(loginButton);
        right.add(Box.createVerticalStrut(18));
        right.add(statusLabel);

        root.add(left);
        root.add(right);

        add(root);
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(NAVY);

        return label;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(400, 43));
        field.setPreferredSize(new Dimension(300, 43));

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(215, 222, 235)
            ),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    // FIRST-TIME ADMIN SETUP
    public void ensureAdminAccount() {

        try {

            if (adminDAO.adminExists()) {
                loginButton.setEnabled(true);
                statusLabel.setText("Administrator access only");
                return;
            }

            JTextField newUsername = new JTextField("admin");
            JPasswordField newPassword = new JPasswordField();
            JPasswordField confirmPassword = new JPasswordField();

            JPanel panel = new JPanel(new GridLayout(3, 2, 10, 12));

            panel.add(new JLabel("Admin Username:"));
            panel.add(newUsername);

            panel.add(new JLabel("Create Password:"));
            panel.add(newPassword);

            panel.add(new JLabel("Confirm Password:"));
            panel.add(confirmPassword);

            int choice = JOptionPane.showConfirmDialog(
                this,
                panel,
                "First-Time Admin Setup",
                JOptionPane.OK_CANCEL_OPTION
            );

            if (choice != JOptionPane.OK_OPTION) {
                statusLabel.setText("Initial setup required");
                return;
            }

            String username = newUsername.getText().trim();
            char[] pass = newPassword.getPassword();
            char[] confirm = confirmPassword.getPassword();

            try {

                if (username.isEmpty() || pass.length < 8) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Username is required and password must be at least 8 characters."
                    );

                    return;
                }

                if (!java.util.Arrays.equals(pass, confirm)) {

                    JOptionPane.showMessageDialog(
                        this, "Passwords do not match!"
                    );

                    return;
                }

                adminDAO.createAdmin(username, pass);

                JOptionPane.showMessageDialog(
                    this, "Admin Account Created Successfully!"
                );

                loginButton.setEnabled(true);
                statusLabel.setText("Admin account ready");

            } finally {
                Arrays.fill(pass, '\0');
                Arrays.fill(confirm, '\0');
            }

        } catch (SQLException | GeneralSecurityException e) {

            JOptionPane.showMessageDialog(
                this,
                "Admin setup failed: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // LOGIN
    private void login() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        try {

            if (username.isEmpty() || password.length == 0) {
                JOptionPane.showMessageDialog(
                    this, "Enter username and password!"
                );
                return;
            }

            boolean valid = adminDAO.authenticate(username, password);

            if (valid) {

                JOptionPane.showMessageDialog(
                    this, "Login Successful!"
                );

                dispose();

                new StudentManagementGUI().setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Invalid Username or Password!",
                    "Login Failed",
                    JOptionPane.WARNING_MESSAGE
                );

                passwordField.setText("");
            }

        } catch (SQLException | GeneralSecurityException e) {

            JOptionPane.showMessageDialog(
                this,
                "Login Error: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
