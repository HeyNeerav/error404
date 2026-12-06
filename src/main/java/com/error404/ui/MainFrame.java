package com.error404.ui;

import com.error404.service.ErrorReportService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final DashboardPanel    dashboardPanel;
    private final ErrorReportsPanel reportsPanel;

    public MainFrame(ErrorReportService service) {
        super("Error 404: Reality Not Found  //  Bug Tracker v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 620));
        setPreferredSize(new Dimension(1150, 720));

        dashboardPanel = new DashboardPanel(service);
        reportsPanel   = new ErrorReportsPanel(service);
        reportsPanel.setOnDataChanged(dashboardPanel::refresh);

        setContentPane(buildContentPane());
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildContentPane() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CHROME);
        root.add(buildStatusBar(), BorderLayout.NORTH);
        root.add(buildTabs(),      BorderLayout.CENTER);
        return root;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.TITLE_BLUE);
        bar.setBorder(Theme.padding(6));

        JLabel left  = Theme.sansLabel(
                "  >> ERROR 404: REALITY NOT FOUND  //  Because reality has bugs too.",
                Theme.WHITE, 12);
        JLabel right = Theme.monoLabel(
                "VERSION 1.0.0 // SYSTEM ONLINE  ", Color.WHITE, 12);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(Theme.CHROME);
        tabs.setForeground(Theme.BLACK);
        tabs.setFont(Theme.sans(Font.BOLD, 12));
        tabs.addTab("  DASHBOARD  ",     dashboardPanel);
        tabs.addTab("  ERROR REPORTS  ", reportsPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) reportsPanel.refresh();
        });
        return tabs;
    }
}
