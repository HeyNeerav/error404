package com.error404.ui;

import com.error404.model.ErrorReport;
import com.error404.service.ErrorReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final ErrorReportService service;
    private final JLabel totalValue;
    private final JLabel unresolvedValue;
    private final JLabel criticalValue;
    private final JLabel statusLine;
    private final JPanel recentList;
    private int lastShownReportId = 0;

    public DashboardPanel(ErrorReportService service) {
        this.service = service;

        totalValue      = bigNumberLabel("--");
        unresolvedValue = bigNumberLabel("--");
        criticalValue   = bigNumberLabel("--");
        statusLine      = Theme.sansLabel("Initialising...", Theme.GREY, 12);
        recentList      = new JPanel();
        recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));

        setLayout(new BorderLayout());
        setBackground(Theme.CHROME);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        try {
            int[] stats = service.getDashboardStats();
            totalValue.setText(String.valueOf(stats[0]));
            unresolvedValue.setText(String.valueOf(stats[1]));
            criticalValue.setText(String.valueOf(stats[2]));
            updateStatusLine(stats[0], stats[1], stats[2]);
            refreshRecentReports();
        } catch (SQLException e) {
            totalValue.setText("ERR");
            unresolvedValue.setText("ERR");
            criticalValue.setText("ERR");
            statusLine.setText("DB error: " + e.getMessage());
        }
    }

    private void refreshRecentReports() throws SQLException {
        recentList.removeAll();
        List<ErrorReport> reports = service.getAllReports();
        int shown = 0;
        for (ErrorReport r : reports) {
            if (shown >= 3) break;
            recentList.add(buildRecentRow(r));
            shown++;
        }
        if (shown == 0) {
            JLabel empty = Theme.sansLabel("  No bugs filed yet.", Theme.GREY, 12);
            recentList.add(empty);
        }
        recentList.revalidate();
        recentList.repaint();
    }

    private JPanel buildRecentRow(ErrorReport r) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.CHROME_LIGHT),
                new EmptyBorder(6, 10, 6, 10)));

        JLabel code = Theme.monoLabel(r.getErrorCode(), Theme.TITLE_BLUE, 12);
        code.setPreferredSize(new Dimension(72, 16));

        JLabel title = new JLabel(Theme.truncate(r.getTitle(), 55));
        title.setFont(Theme.sans(Font.PLAIN, 12));
        title.setForeground(Theme.BLACK);

        JLabel sev = new JLabel(r.getSeverity());
        sev.setFont(Theme.sans(Font.BOLD, 11));
        sev.setForeground(Theme.severityColor(r.getSeverity()));

        row.add(code,  BorderLayout.WEST);
        row.add(title, BorderLayout.CENTER);
        row.add(sev,   BorderLayout.EAST);
        return row;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(Theme.TITLE_BLUE);
        header.add(Theme.sansLabel("Error 404: Reality Not Found  —  Dashboard", Theme.WHITE, 13));
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Theme.CHROME);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));

        GridBagConstraints c = new GridBagConstraints();
        c.fill    = GridBagConstraints.BOTH;
        c.weightx = 1.0;
        c.gridx   = 0;

        c.gridy   = 0;
        c.weighty = 0.0;
        c.insets  = new Insets(0, 0, 14, 0);
        center.add(buildCardRow(), c);

        c.gridy   = 1;
        c.weighty = 0.0;
        c.insets  = new Insets(0, 0, 14, 0);
        center.add(buildStatusBlock(), c);

        c.gridy   = 2;
        c.weighty = 0.0;
        c.insets  = new Insets(0, 0, 14, 0);
        center.add(buildRandomButton(), c);

        c.gridy   = 3;
        c.weighty = 1.0;
        c.insets  = new Insets(0, 0, 0, 0);
        center.add(buildRecentBlock(), c);

        return center;
    }

    private JPanel buildCardRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setBackground(Theme.CHROME);
        row.add(buildCard("BUGS FILED",      totalValue,      Theme.TITLE_BLUE));
        row.add(buildCard("UNRESOLVED",      unresolvedValue, Theme.ORANGE));
        row.add(buildCard("CRITICAL / R.C.", criticalValue,   Theme.RED));
        return row;
    }

    private JPanel buildCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.CHROME);
        card.setBorder(BorderFactory.createCompoundBorder(
                Theme.bevelRaised(),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel titleLbl = Theme.sansLabel(title, accent, 12);
        titleLbl.setHorizontalAlignment(SwingConstants.CENTER);

        valueLabel.setForeground(accent);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLbl,   BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusBlock() {
        JPanel block = new JPanel(new BorderLayout(0, 4));
        block.setBackground(Theme.CHROME);
        block.setBorder(BorderFactory.createCompoundBorder(
                Theme.bevelRaised(),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel header = Theme.sansLabel(">> Reality Diagnostic Output", Theme.TITLE_BLUE, 12);
        block.add(header,     BorderLayout.NORTH);
        block.add(statusLine, BorderLayout.CENTER);
        return block;
    }

    /**
     * The main event on the dashboard — a large Random Bug button.
     * Clicking it fires the same glitch popup as the Error Reports screen.
     */
    private JPanel buildRandomButton() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setBackground(Theme.CHROME);

        JButton btn = new JButton("?? RANDOM BUG  —  PRESS YOUR LUCK");
        btn.setFont(Theme.sans(Font.BOLD, 14));
        btn.setForeground(Theme.BLACK);
        btn.setBackground(Theme.CHROME);
        btn.setFocusPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                Theme.bevelRaised(),
                new EmptyBorder(12, 32, 12, 32)));
        btn.addActionListener(e -> onRandomBug());
        wrapper.add(btn);
        return wrapper;
    }

    private void onRandomBug() {
        try {
            ErrorReport random = service.getRandomReport(lastShownReportId);
            if (random == null) {
                RetroDialog.info(this, "Empty Database",
                        "No reports exist yet. File some bugs first.");
                return;
            }
            lastShownReportId = random.getId();
            Runnable onNext = service.getDashboardStats()[0] > 1 ? this::onRandomBug : null;
            RetroDialog.glitch(this, random, service.getSuggestedFix(random), onNext);
        } catch (SQLException e) {
            RetroDialog.error(this, "Database Error",
                    e.getMessage() != null ? e.getMessage() : "Could not retrieve report.");
        }
    }

    private JPanel buildRecentBlock() {
        JPanel block = new JPanel(new BorderLayout(0, 6));
        block.setBackground(Theme.CHROME);

        JLabel header = Theme.sansLabel("RECENTLY FILED", Theme.TITLE_BLUE, 12);
        header.setBorder(new EmptyBorder(0, 2, 6, 0));

        recentList.setBackground(Color.WHITE);
        recentList.setBorder(Theme.bevelLowered());

        block.add(header,     BorderLayout.NORTH);
        block.add(recentList, BorderLayout.CENTER);
        return block;
    }

    private JLabel bigNumberLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.mono(Font.BOLD, 48));
        lbl.setForeground(Theme.TITLE_BLUE);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        return lbl;
    }

    private void updateStatusLine(int total, int unresolved, int critical) {
        String msg;
        if (total == 0) {
            msg = "No bugs filed. Either reality is functioning, or nobody noticed.";
        } else if (critical > 0) {
            msg = "ALERT: " + critical + " critical defect(s) detected. Reality stability: COMPROMISED.";
        } else if (unresolved > total / 2) {
            msg = unresolved + " of " + total + " bugs unresolved. Reality is holding together. Barely.";
        } else {
            msg = (total - unresolved) + " of " + total + " bugs resolved. Progress detected. Anomalous.";
        }
        statusLine.setText(msg);
    }
}
