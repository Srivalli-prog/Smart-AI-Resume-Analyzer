package com.resumeanalyzer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * LoginUI - Professional login window with gradient background and rounded card.
 */
public class LoginUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, signupButton, exitButton;
    private UserDatabase userDB;

    // Color scheme
    private static final Color PRIMARY_BLUE = new Color(41, 128, 185);
    private static final Color DARK_BLUE = new Color(30, 60, 114);
    private static final Color ACCENT_GREEN = new Color(46, 204, 113);
    private static final Color TEXT_DARK = new Color(44, 62, 80);
    private static final Color TEXT_LIGHT = new Color(255, 255, 255);
    private static final Color CARD_BG = new Color(255, 255, 255, 240);

    public LoginUI() {
        userDB = UserDatabase.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("Smart AI Resume Analyzer - Login");
        setSize(520, 680);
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

                // Gradient background
                GradientPaint gradient = new GradientPaint(
                        0, 0, DARK_BLUE,
                        getWidth(), getHeight(), new Color(44, 62, 80));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2d.setColor(new Color(255, 255, 255, 15));
                g2d.fillOval(-80, -80, 300, 300);
                g2d.fillOval(getWidth() - 150, getHeight() - 200, 350, 350);
                g2d.setColor(new Color(255, 255, 255, 8));
                g2d.fillOval(getWidth() / 2 - 100, -50, 250, 250);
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

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fill(new RoundRectangle2D.Double(6, 6, getWidth() - 8, getHeight() - 8, 30, 30));

                // Card background
                g2d.setColor(CARD_BG);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 4, getHeight() - 4, 30, 30));
            }
        };
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setOpaque(false);
        cardPanel.setPreferredSize(new Dimension(400, 520));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(40, 45, 40, 45));

        // Logo / Icon area
        JLabel iconLabel = new JLabel("🤖", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(iconLabel);

        cardPanel.add(Box.createVerticalStrut(5));

        // Title
        JLabel titleLabel = new JLabel("SMART AI RESUME ANALYZER");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BLUE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Sign in to continue");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(127, 140, 141));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(subtitleLabel);

        cardPanel.add(Box.createVerticalStrut(30));

        // Username field
        JLabel userLabel = new JLabel("   👤  Username");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(TEXT_DARK);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(userLabel);
        cardPanel.add(Box.createVerticalStrut(5));

        usernameField = createStyledTextField();
        cardPanel.add(usernameField);
        cardPanel.add(Box.createVerticalStrut(18));

        // Password field
        JLabel passLabel = new JLabel("   🔒  Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passLabel.setForeground(TEXT_DARK);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(passLabel);
        cardPanel.add(Box.createVerticalStrut(5));

        passwordField = createStyledPasswordField();
        cardPanel.add(passwordField);
        cardPanel.add(Box.createVerticalStrut(28));

        // Login button
        loginButton = createStyledButton("LOGIN", PRIMARY_BLUE, TEXT_LIGHT);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());
        cardPanel.add(loginButton);

        cardPanel.add(Box.createVerticalStrut(12));

        // Sign Up button
        signupButton = createStyledButton("CREATE ACCOUNT", ACCENT_GREEN, TEXT_LIGHT);
        signupButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signupButton.addActionListener(e -> openSignup());
        cardPanel.add(signupButton);

        cardPanel.add(Box.createVerticalStrut(12));

        // Exit button
        exitButton = createStyledButton("EXIT", new Color(149, 165, 166), TEXT_LIGHT);
        exitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitButton.setMaximumSize(new Dimension(200, 38));
        exitButton.setPreferredSize(new Dimension(200, 38));
        exitButton.addActionListener(e -> System.exit(0));
        cardPanel.add(exitButton);

        // Enter key support
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        });
        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) passwordField.requestFocus();
            }
        });

        mainPanel.add(cardPanel);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        if (userDB.login(username, password)) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                DashboardUI dashboard = new DashboardUI(username);
                dashboard.setVisible(true);
            });
        } else {
            showError("Invalid username or password.\nPlease sign up if you don't have an account.");
            passwordField.setText("");
        }
    }

    private void openSignup() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            SignupUI signup = new SignupUI();
            signup.setVisible(true);
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Login Failed", JOptionPane.ERROR_MESSAGE);
    }

    // ============== Styled Component Factories ==============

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

    static JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text) {
            private boolean isHover = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color bg = isHover ? bgColor.brighter() : bgColor;

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 25));
                g2d.fill(new RoundRectangle2D.Double(2, 3, getWidth() - 4, getHeight() - 4, 12, 12));

                // Button background
                g2d.setColor(bg);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 3, 12, 12));

                // Text
                FontMetrics fm = g2d.getFontMetrics();
                g2d.setColor(fgColor);
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { isHover = true; repaint(); setCursor(new Cursor(Cursor.HAND_CURSOR)); }
                    @Override
                    public void mouseExited(MouseEvent e) { isHover = false; repaint(); setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
                });
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(fgColor);
        button.setMaximumSize(new Dimension(310, 44));
        button.setPreferredSize(new Dimension(310, 44));
        return button;
    }
}
