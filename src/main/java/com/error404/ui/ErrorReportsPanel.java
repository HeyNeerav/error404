package com.error404.ui;

import com.error404.model.ErrorActivity;
import com.error404.model.ErrorReport;
import com.error404.service.ErrorReportService;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class ErrorReportsPanel extends JPanel {

    private static final String[] COLUMNS = { "#", "CODE", "TITLE", "CATEGORY", "SEVERITY", "STATUS", "FILED AT" };

    private final ErrorReportService service;
    private List<ErrorReport>        currentReports;
    private final DefaultTableModel  tableModel;
    private final JTable             table;
    private final JTextField         searchField;
    private final JComboBox<String>  severityFilter;
    private final JComboBox<String>  statusFilter;
    private Runnable                 onDataChanged;
    private int                      lastShownReportId = 0;

    public ErrorReportsPanel(ErrorReportService service) {
        this.service = service;

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        setupTable();

        searchField    = Theme.textField(18);
        severityFilter = new JComboBox<>(prependAll(ErrorReport.SEVERITIES));
        statusFilter   = new JComboBox<>(prependAll(ErrorReport.STATUSES));
        severityFilter.setFont(Theme.sans(Font.PLAIN, 12));
        statusFilter.setFont(Theme.sans(Font.PLAIN, 12));

        setLayout(new BorderLayout());
        setBackground(Theme.CHROME);
        add(buildToolbar(),   BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildButtonBar(), BorderLayout.SOUTH);

        wireEvents();
        refresh();
    }

    public void refresh() {
        applySearchAndFilter();
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChanged = callback;
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setBackground(Theme.CHROME);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.TITLE_BLUE));

        JButton searchBtn = Theme.button("[ GO ]", Theme.TITLE_BLUE);
        searchBtn.addActionListener(e -> applySearchAndFilter());

        JButton clearBtn = Theme.button("[ CLEAR ]", Theme.GREY);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            severityFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            refresh();
        });

        bar.add(Theme.sansLabel("SEARCH:", Theme.BLACK, 11));
        bar.add(searchField);
        bar.add(searchBtn);
        bar.add(Box.createHorizontalStrut(24));
        bar.add(Theme.sansLabel("SEVERITY:", Theme.BLACK, 11));
        bar.add(severityFilter);
        bar.add(Box.createHorizontalStrut(12));
        bar.add(Theme.sansLabel("STATUS:", Theme.BLACK, 11));
        bar.add(statusFilter);
        bar.add(Box.createHorizontalStrut(24));
        bar.add(clearBtn);
        return bar;
    }

    private JScrollPane buildTableArea() {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(Theme.CHROME);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(Theme.bevelLowered());
        return scroll;
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(Theme.CHROME);
        bar.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.TITLE_BLUE));

        JButton addBtn     = Theme.button("[ + ADD ]",        Theme.TITLE_BLUE);
        JButton editBtn    = Theme.button("[ EDIT ]",         Theme.BLUE);
        JButton deleteBtn  = Theme.button("[ DELETE ]",       Theme.RED);
        JButton randomBtn  = Theme.button("[ RANDOM BUG ]",   Theme.ORANGE);
        JButton historyBtn = Theme.button("[ VIEW HISTORY ]", Theme.GREY);

        addBtn.addActionListener(    e -> onAdd());
        editBtn.addActionListener(   e -> onEdit());
        deleteBtn.addActionListener( e -> onDelete());
        randomBtn.addActionListener( e -> onRandom());
        historyBtn.addActionListener(e -> onViewHistory());

        bar.add(addBtn);
        bar.add(editBtn);
        bar.add(deleteBtn);
        bar.add(Box.createHorizontalStrut(24));
        bar.add(randomBtn);
        bar.add(Box.createHorizontalStrut(24));
        bar.add(historyBtn);
        return bar;
    }

    private void setupTable() {
        table.setFont(Theme.mono(Font.PLAIN, 13));
        table.setForeground(Theme.BLACK);
        table.setBackground(Color.WHITE);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionBackground(Theme.SELECTION);
        table.setGridColor(new Color(0xE0, 0xE0, 0xE0));
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(Theme.sans(Font.BOLD, 12));
        table.getTableHeader().setBackground(Theme.TITLE_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        int[] widths = { 36, 90, 320, 150, 110, 110, 150 };
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        table.setDefaultRenderer(Object.class, new SeverityStatusRenderer());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) onEdit();
            }
        });
    }

    private void applySearchAndFilter() {
        String query    = searchField.getText().trim();
        String severity = selectedFilterValue(severityFilter);
        String status   = selectedFilterValue(statusFilter);
        try {
            List<ErrorReport> reports;
            if (!query.isEmpty()) {
                reports = service.searchReports(query);
                if (severity != null) {
                    final String sv = severity;
                    reports = reports.stream().filter(r -> sv.equals(r.getSeverity())).toList();
                }
                if (status != null) {
                    final String st = status;
                    reports = reports.stream().filter(r -> st.equals(r.getStatus())).toList();
                }
            } else {
                reports = service.filterReports(severity, status);
            }
            loadTable(reports);
        } catch (SQLException e) {
            showError("Failed to load reports", e);
        }
    }

    private void loadTable(List<ErrorReport> reports) {
        currentReports = reports;
        tableModel.setRowCount(0);
        for (ErrorReport r : reports) {
            tableModel.addRow(new Object[]{
                r.getId(),
                r.getErrorCode(),
                r.getTitle(),
                r.getCategoryName(),
                r.getSeverity(),
                r.getStatus(),
                Theme.formatTimestamp(r.getCreatedAt())
            });
        }
    }

    private void onAdd() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        try {
            ErrorReportForm form = new ErrorReportForm(parent, service.getAllCategories(), null, service);
            form.setVisible(true);
            ErrorReport result = form.getResult();
            if (result != null) {
                service.createReport(result);
                refresh();
                notifyDataChanged();
            }
        } catch (IllegalArgumentException ex) {
            RetroDialog.error(this, "Validation Error", ex.getMessage());
        } catch (SQLException ex) {
            showError("Could not create report", ex);
        }
    }

    private void onEdit() {
        ErrorReport selected = getSelectedReport();
        if (selected == null) { RetroDialog.warning(this, "Nothing Selected", "Select a report to edit."); return; }
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        try {
            ErrorReportForm form = new ErrorReportForm(parent, service.getAllCategories(), selected, service);
            form.setVisible(true);
            ErrorReport result = form.getResult();
            if (result != null) {
                service.updateReport(result);
                refresh();
                notifyDataChanged();
            }
        } catch (IllegalArgumentException ex) {
            RetroDialog.error(this, "Validation Error", ex.getMessage());
        } catch (SQLException ex) {
            showError("Could not update report", ex);
        }
    }

    private void onDelete() {
        ErrorReport selected = getSelectedReport();
        if (selected == null) { RetroDialog.warning(this, "Nothing Selected", "Select a report to delete."); return; }
        boolean confirmed = RetroDialog.confirm(this,
                "Confirm Deletion",
                "Delete " + selected.getErrorCode() + ": " + selected.getTitle() + "?\n"
                        + "This bug will go unfiled. Reality may suffer consequences.");
        if (confirmed) {
            try {
                service.deleteReport(selected.getId());
                refresh();
                notifyDataChanged();
            } catch (SQLException ex) {
                showError("Could not delete report", ex);
            }
        }
    }

    private void onRandom() {
        try {
            ErrorReport random = service.getRandomReport(lastShownReportId);
            if (random == null) { RetroDialog.info(this, "Empty Database", "No reports exist yet. File some bugs first."); return; }
            lastShownReportId = random.getId();
            String fix = service.getSuggestedFix(random);
            Runnable onNext = service.getDashboardStats()[0] > 1 ? this::onRandom : null;
            RetroDialog.glitch(this, random, fix, onNext);
        } catch (SQLException ex) {
            showError("Could not retrieve random report", ex);
        }
    }

    private void onViewHistory() {
        ErrorReport selected = getSelectedReport();
        if (selected == null) { RetroDialog.warning(this, "Nothing Selected", "Select a report to view its history."); return; }
        try {
            List<ErrorActivity> history = service.getActivityHistory(selected.getId());
            if (history.isEmpty()) { RetroDialog.info(this, "No History", "No activity recorded for " + selected.getErrorCode() + "."); return; }
            showHistoryDialog(selected, history);
        } catch (SQLException ex) {
            showError("Could not load activity history", ex);
        }
    }

    private void showHistoryDialog(ErrorReport report, List<ErrorActivity> history) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parent, null, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        String[] cols = { "EVENT", "NOTE", "TIMESTAMP" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (ErrorActivity e : history) {
            model.addRow(new Object[]{
                e.getEventType(),
                e.getNote() != null ? e.getNote() : "",
                Theme.formatTimestamp(e.getOccurredAt())
            });
        }

        JTable histTable = new JTable(model);
        histTable.setFont(Theme.mono(Font.PLAIN, 12));
        histTable.setForeground(Theme.BLACK);
        histTable.setBackground(Color.WHITE);
        histTable.setSelectionForeground(Color.WHITE);
        histTable.setSelectionBackground(Theme.SELECTION);
        histTable.setGridColor(new Color(0xE0, 0xE0, 0xE0));
        histTable.setRowHeight(28);
        histTable.setShowGrid(true);
        histTable.getTableHeader().setFont(Theme.sans(Font.BOLD, 12));
        histTable.getTableHeader().setBackground(Theme.TITLE_BLUE);
        histTable.getTableHeader().setForeground(Color.WHITE);
        histTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        histTable.getColumnModel().getColumn(1).setPreferredWidth(320);
        histTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        histTable.setDefaultRenderer(Object.class, new HistoryRenderer());

        JScrollPane scroll = new JScrollPane(histTable);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(Theme.bevelLowered());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.TITLE_BLUE);
        header.setBorder(new EmptyBorder(6, 14, 6, 14));
        header.add(Theme.sansLabel(
                report.getErrorCode() + " — " + report.getTitle(), Theme.WHITE, 12),
                BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(RetroDialog.SILVER);
        content.setBorder(new EmptyBorder(12, 14, 10, 14));
        content.add(header, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBackground(RetroDialog.SILVER);
        JButton close = RetroDialog.retroButton("Close");
        close.addActionListener(e -> dialog.dispose());
        footer.add(close);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(RetroDialog.SILVER);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED,
                        Color.WHITE, RetroDialog.SILVER.brighter(), Color.GRAY.darker(), Color.GRAY),
                BorderFactory.createBevelBorder(BevelBorder.RAISED,
                        Color.WHITE, RetroDialog.SILVER, Color.GRAY, Color.GRAY.darker())));
        root.add(new TitleBar("Activity History", dialog), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setSize(680, 340);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private ErrorReport getSelectedReport() {
        int row = table.getSelectedRow();
        if (row < 0 || currentReports == null || row >= currentReports.size()) return null;
        return currentReports.get(row);
    }

    private String selectedFilterValue(JComboBox<String> combo) {
        return combo.getSelectedIndex() == 0 ? null : (String) combo.getSelectedItem();
    }

    private String[] prependAll(String[] values) {
        String[] result = new String[values.length + 1];
        result[0] = "All";
        System.arraycopy(values, 0, result, 1, values.length);
        return result;
    }

    private void notifyDataChanged() {
        if (onDataChanged != null) onDataChanged.run();
    }

    private void wireEvents() {
        searchField.addActionListener(e -> applySearchAndFilter());
        severityFilter.addActionListener(e -> applySearchAndFilter());
        statusFilter.addActionListener(  e -> applySearchAndFilter());
    }

    private void showError(String title, Exception e) {
        RetroDialog.error(this, title, e.getMessage() != null ? e.getMessage() : "Unknown database error.");
    }

    private static class SeverityStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? Theme.SELECTION : Color.WHITE);
            if (!isSelected) {
                String text = value != null ? value.toString() : "";
                if (column == 4)                      setForeground(Theme.severityColor(text));
                else if (column == 5)                 setForeground(Theme.statusColor(text));
                else if (column == 0 || column == 6)  setForeground(Theme.GREY);
                else                                  setForeground(Theme.BLACK);
                setToolTipText(text.isEmpty() ? null : text);
            } else {
                setForeground(Color.WHITE);
                setToolTipText(null);
            }
            setFont(Theme.mono(Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            return this;
        }
    }

    private static class HistoryRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected ? Theme.SELECTION : Color.WHITE);
            if (!isSelected) {
                String text = value != null ? value.toString() : "";
                if (column == 0) {
                    Color c = switch (text) {
                        case "Created"        -> Theme.TITLE_BLUE;
                        case "Status Changed" -> Theme.ORANGE;
                        default               -> new Color(0x40, 0x40, 0x40);
                    };
                    setForeground(c);
                    setFont(Theme.sans(Font.BOLD, 12));
                } else {
                    setForeground(Theme.BLACK);
                    setFont(Theme.mono(Font.PLAIN, 12));
                }
                setToolTipText(text.isEmpty() ? null : text);
            } else {
                setForeground(Color.WHITE);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            return this;
        }
    }
}
