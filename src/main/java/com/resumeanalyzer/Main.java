package com.resumeanalyzer;

import javax.swing.*;
import java.awt.*;

/**
 * Main - Application entry point.
 * Sets Look & Feel and launches the Login window.
 */
public class Main {

    public static void main(String[] args) {
        // Set system look and feel for native Windows appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Customize UI defaults for a modern look
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("TextField.caretForeground", new Color(41, 128, 185));
            UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 13));

        } catch (Exception e) {
            // Fallback to default look and feel
        }

        // Launch application on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginUI loginUI = new LoginUI();
            loginUI.setVisible(true);
        });
    }
}
