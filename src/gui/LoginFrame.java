package gui;

import gui.Theme.AvatarBadge;
import gui.Theme.GlassCardPanel;
import gui.Theme.GlassPasswordField;
import gui.Theme.GlassTextField;
import gui.Theme.GradientPillButton;
import gui.Theme.MeshBackgroundPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import manager.DepartmentManager;
import manager.EmployeeManager;

public class LoginFrame extends JFrame {

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "123";

    private GlassTextField usernameField;
    private GlassPasswordField passwordField;
    private JCheckBox showPasswordCheckBox;
    private GradientPillButton loginButton;
    private GradientPillButton exitButton;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Employee Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(620, 560));
        setSize(720, 620);
        setLocationRelativeTo(null);

        MeshBackgroundPanel backgroundPanel = new MeshBackgroundPanel();
        backgroundPanel.setLayout(new GridBagLayout());
        setContentPane(backgroundPanel);

        // Centered Frosted Glass Card matching reference shape
        GlassCardPanel cardPanel = new GlassCardPanel(46);
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(new EmptyBorder(34, 46, 34, 46));
        cardPanel.setPreferredSize(new Dimension(380, 470));

        // Top Circular User Silhouette Avatar
        AvatarBadge avatarBadge = new AvatarBadge();
        avatarBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Welcome Message
        JLabel welcomeLabel = new JLabel("Welcome to EMS", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(Theme.TEXT_PRIMARY);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Sign in to manage employees & departments", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(Theme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(avatarBadge);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        cardPanel.add(welcomeLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        cardPanel.add(subLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 24)));

        // Username Underline Field
        usernameField = new GlassTextField("Username", GlassTextField.IconType.USER);
        usernameField.setMaximumSize(new Dimension(288, 38));
        usernameField.setPreferredSize(new Dimension(288, 38));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Password Underline Field
        passwordField = new GlassPasswordField("Password");
        passwordField.setMaximumSize(new Dimension(288, 38));
        passwordField.setPreferredSize(new Dimension(288, 38));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(usernameField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        cardPanel.add(passwordField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // Show Password Checkbox row
        char defaultEchoChar = passwordField.getEchoChar();
        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheckBox.setForeground(Theme.TEXT_MUTED);
        showPasswordCheckBox.setOpaque(false);
        showPasswordCheckBox.setFocusPainted(false);
        showPasswordCheckBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        showPasswordCheckBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        showPasswordCheckBox.setMaximumSize(new Dimension(288, 24));
        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEchoChar);
            }
        });

        cardPanel.add(showPasswordCheckBox);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 24)));

        // Primary Gradient LOGIN Pill Button
        loginButton = new GradientPillButton("L O G I N", true);
        loginButton.setMaximumSize(new Dimension(288, 42));
        loginButton.setPreferredSize(new Dimension(288, 42));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        // Secondary Glass EXIT Pill Button
        exitButton = new GradientPillButton("E X I T", false);
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exitButton.setForeground(new Color(235, 240, 255, 215));
        exitButton.setMaximumSize(new Dimension(288, 36));
        exitButton.setPreferredSize(new Dimension(288, 36));
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.addActionListener(e -> handleExit());

        cardPanel.add(loginButton);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        cardPanel.add(exitButton);

        backgroundPanel.add(cardPanel);

        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both username and password.",
                    "Missing Credentials",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!username.equals(VALID_USERNAME) || !password.equals(VALID_PASSWORD)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password!",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            return;
        }

        try {
            DepartmentManager departmentManager = new DepartmentManager();
            EmployeeManager employeeManager = new EmployeeManager();

            MainFrame mainFrame = new MainFrame(employeeManager, departmentManager);
            mainFrame.setVisible(true);
            dispose();
        } catch (IllegalStateException ex) {
            String details = (ex.getCause() != null && ex.getCause().getMessage() != null)
                    ? "\nReason: " + ex.getCause().getMessage()
                    : "";
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage() + details,
                    "CSV File Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unexpected error while loading application data:\n" + ex.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleExit() {
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}