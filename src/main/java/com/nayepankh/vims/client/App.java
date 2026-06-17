package com.nayepankh.vims.client;

import com.formdev.flatlaf.FlatLightLaf;
import com.nayepankh.vims.client.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. */
public class App {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            // Fall back to the platform default look and feel.
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
