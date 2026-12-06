package com.error404;

import com.error404.database.Database;
import com.error404.service.ErrorReportService;
import com.error404.ui.MainFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("[Main] Using default look and feel: " + e.getMessage());
        }

        if (!Database.initialize()) {
            System.err.println("[Main] Cannot start: the database could not be initialized.");
            System.err.println("[Main] Check that reality.db is readable and not locked by another process.");
            return;
        }

        ErrorReportService service = new ErrorReportService();
        try {
            service.seedSampleReports();
        } catch (Exception e) {
            System.err.println("[Main] Sample seed failed: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
    }
}
