package com.railwayreservation;

import com.railwayreservation.ui.LoginFrame;

import javax.swing.*;

/**
 * Application entry point.
 *
 * Railway Reservation System — SCD Phase 2 Project
 * Theme: Blue & White
 * Storage: local file-based persistence (java.io.Serializable), no external database.
 */
public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Falls back to default cross-platform Look & Feel, which is also safe.
        }
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}