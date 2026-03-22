package com.resumeanalyzer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * SignupUI - User registration window with validation.
 */
public class SignupUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton createButton, backButton;
    private UserDatabase userDB;

    // Colors
    private static final Color DARK_BLUE = new Color(30, 60, 114);
    private static final Color ACCENT_GREEN = new Color(46, 204, 113);
    private static final Color PRIMARY_BLUE = new Color(41, 128, 185);
    private static final Color TEXT_DARK = new Color(44, 62, 80);
    private static final Color TEXT_LIGHT = new Color(255, 255, 255);
    private static final Color CARD_BG = new Color(255, 255, 255, 240);

    public SignupUI() {
        userDB = UserDatabase.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("Smart AI Resume Analyzer - Sign Up");
        setSize(520, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main gradient panel
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(44, 62, 80),
                        getWidth(), getHeight(), DARK_BLUE);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Decorative elements
                g2d.setColor(new Color(255, 255, 255, 12));
                g2d.fillOval(getWidth() - 200, -100, 400, 400);
                g2d.fillOval(-120, getHeight() - 200, 350, 350);
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);

        // Card panel
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fill(new RoundRectangle2D.Double(6, 6, getWidth() - 8, getHeight() - 8, 30, 30));
                g2d.setColor(CARD_BG);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 4, getHeight() - 4, 30, 30));
            }
        };
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setOpaque(false);
        cardPanel.setPreferredSize(new Dimension(400, 560));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(35, 45, 35, 45));

        // Icon
        JLabel iconLabel = new JLabel("👤", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(iconLabel);

        cardPanel.add(Box.createVerticalStrut(5));

        // Title
        JLabel titleLabel = new JLabel("CREATE ACCOUNT");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(DARK_BLUE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Register to get started");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(subtitleLabel);

        cardPanel.add(Box.createVerticalStrut(25));

        // Username
        addFieldLabel(cardPanel, "   👤  Create Username");
        usernameField = createStyledTextField();
        cardPanel.add(usernameField);
        cardPanel.add(Box.createVerticalStrut(15));

        // Password
        addFieldLabel(cardPanel, "   🔒  Create Password");
        passwordField = createStyledPasswordField();
        cardPanel.add(passwordField);
        cardPanel.add(Box.createVerticalStrut(15));

        // Confirm Password
        addFieldLabel(cardPanel, "   🔑  Confirm Password");
        confirmPasswordField = createStyledPasswordField();
        cardPanel.add(confirmPasswordField);
        cardPanel.add(Box.createVerticalStrut(28));

        // Create button
        createButton = LoginUI.createStyledButton("CREATE ACCOUNT", ACCENT_GREEN, TEXT_LIGHT);
        createButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        createButton.addActionListener(e -> handleSignup());
        cardPanel.add(createButton);

        cardPanel.add(Box.createVerticalStrut(12));

        // Back button
        backButton = LoginUI.createStyledButton("BACK TO LOGIN", PRIMARY_BLUE, TEXT_LIGHT);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> goBackToLogin());
        cardPanel.add(backButton);

        // Enter key support
        confirmPasswordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleSignup();
            }
        });

        mainPanel.add(cardPanel);
    }

    private void handleSignup() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Validation
        if (username.isEmpty()) {
            showError("Please enter a username.");
            return;
        }
        if (username.length() < 3) {
            showError("Username must be at least 3 characters.");
            return;
        }
        if (password.isEmpty()) {
            showError("Please create a password.");
            return;
        }
        if (password.length() < 4) {
            showError("Password must be at least 4 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match!");
            confirmPasswordField.setText("");
            return;
        }
        if (userDB.exists(username)) {
            showError("Username '" + username + "' already exists.\nPlease choose a different username.");
            return;
        }

        // Create account
        if (userDB.signup(username, password)) {
            JOptionPane.showMessageDialog(this,
                    "Account created successfully!\nYou can now login with your credentials.",
                    "Success ✓", JOptionPane.INFORMATION_MESSAGE);
            goBackToLogin();
        } else {
            showError("Failed to create account. Please try again.");
        }
    }

    private void goBackToLogin() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginUI login = new LoginUI();
            login.setVisible(true);
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Signup Error", JOptionPane.ERROR_MESSAGE);
    }

    private void addFieldLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(236, 240, 241));
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 15, 15));
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(300, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(236, 240, 241));
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 15, 15));
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(300, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }
}
