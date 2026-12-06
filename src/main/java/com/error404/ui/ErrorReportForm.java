package com.error404.ui;

import com.error404.model.Category;
import com.error404.model.ErrorReport;
import com.error404.service.ErrorReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.List;

public class ErrorReportForm extends JDialog {

    private final JTextField          errorCodeField;
    private final JTextField          titleField;
    private final JTextArea           descriptionArea;
    private final JComboBox<Category> categoryBox;
    private final JComboBox<String>   severityBox;
    private final JComboBox<String>   statusBox;

    private final ErrorReportService service;

    private ErrorReport result = null;
    private final boolean     editMode;
    private final ErrorReport existing;

    public ErrorReportForm(JFrame parent, List<Category> categories,
                           ErrorReport existing, ErrorReportService service) {
        super(parent, Dialog.ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.existing = existing;
        this.editMode = (existing != null);

        setTitle(editMode ? "Edit Report" : "File New Bug Report");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        errorCodeField  = Theme.textField(12);
        titleField      = Theme.textField(30);
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setFont(Theme.mono(Font.PLAIN, 12));
        descriptionArea.setForeground(Theme.BLACK);
        descriptionArea.setBackground(Color.WHITE);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        if (editMode) {
            errorCodeField.setEditable(false);
            errorCodeField.setBackground(Theme.CHROME);
            errorCodeField.setToolTipText("Error code is fixed once the report is filed.");
        }

        categoryBox = new JComboBox<>();
        categoryBox.setFont(Theme.sans(Font.PLAIN, 12));
        for (Category c : categories) categoryBox.addItem(c);

        severityBox = new JComboBox<>(ErrorReport.SEVERITIES);
        severityBox.setFont(Theme.sans(Font.PLAIN, 12));

        statusBox = new JComboBox<>(ErrorReport.STATUSES);
        statusBox.setFont(Theme.sans(Font.PLAIN, 12));

        if (editMode) {
            errorCodeField.setText(existing.getErrorCode());
            titleField.setText(existing.getTitle());
            descriptionArea.setText(existing.getDescription());
            severityBox.setSelectedItem(existing.getSeverity());
            statusBox.setSelectedItem(existing.getStatus());
            for (int i = 0; i < categoryBox.getItemCount(); i++) {
                if (categoryBox.getItemAt(i).getId() == existing.getCategoryId()) {
                    categoryBox.setSelectedIndex(i);
                    break;
                }
            }
        }

        setContentPane(buildContentPane());
        pack();
        setLocationRelativeTo(parent);

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JPanel buildContentPane() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CHROME);
        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildForm(),    BorderLayout.CENTER);
        root.add(buildButtons(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        header.setBackground(Theme.TITLE_BLUE);
        header.setBorder(Theme.padding(6));
        String title = editMode
                ? "Amending Report: " + existing.getErrorCode()
                : "Filing New Bug Report";
        header.add(Theme.sansLabel(">> " + title, Theme.WHITE, 12));
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.CHROME);
        form.setBorder(new EmptyBorder(18, 22, 10, 22));

        GridBagConstraints lc = labelConstraints();
        GridBagConstraints fc = fieldConstraints();

        lc.gridy = 0; fc.gridy = 0;
        form.add(Theme.formLabel("ERROR CODE", true), lc);
        form.add(errorCodeField, fc);

        lc.gridy = 1; fc.gridy = 1;
        form.add(Theme.formLabel("TITLE", true), lc);
        form.add(titleField, fc);

        lc.gridy = 2; fc.gridy = 2;
        lc.anchor = GridBagConstraints.NORTHEAST;
        form.add(Theme.formLabel("DESCRIPTION", false), lc);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(340, 100));
        descScroll.setBorder(Theme.bevelLowered());
        descScroll.getViewport().setBackground(Color.WHITE);
        form.add(descScroll, fc);
        lc.anchor = GridBagConstraints.EAST;

        lc.gridy = 3; fc.gridy = 3;
        form.add(Theme.formLabel("CATEGORY", true), lc);
        form.add(categoryBox, fc);

        lc.gridy = 4; fc.gridy = 4;
        form.add(Theme.formLabel("SEVERITY", false), lc);
        form.add(severityBox, fc);

        lc.gridy = 5; fc.gridy = 5;
        form.add(Theme.formLabel("STATUS", false), lc);
        form.add(statusBox, fc);

        if (editMode && existing.getCreatedAt() != null) {
            lc.gridy = 6; fc.gridy = 6;
            form.add(Theme.formLabel("FILED AT", false), lc);
            form.add(Theme.monoLabel(Theme.formatTimestamp(existing.getCreatedAt()), Theme.GREY, 12), fc);
        }

        return form;
    }

    private JPanel buildButtons() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bar.setBackground(Theme.CHROME);
        bar.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, Theme.TITLE_BLUE));

        JButton cancel = Theme.button("[ CANCEL ]", Theme.GREY);
        cancel.addActionListener(e -> dispose());

        String submitLabel = editMode ? "[ UPDATE REPORT ]" : "[ SUBMIT REPORT ]";
        JButton submit = Theme.button(submitLabel, Theme.TITLE_BLUE);
        submit.addActionListener(e -> onSubmit());
        getRootPane().setDefaultButton(submit);

        bar.add(cancel);
        bar.add(submit);
        return bar;
    }

    private void onSubmit() {
        Category selected = (Category) categoryBox.getSelectedItem();
        int categoryId = (selected != null) ? selected.getId() : 0;

        ErrorReport candidate = new ErrorReport(
                errorCodeField.getText().trim(),
                titleField.getText().trim(),
                descriptionArea.getText().trim(),
                categoryId,
                (String) severityBox.getSelectedItem(),
                (String) statusBox.getSelectedItem());

        if (editMode) {
            candidate.setId(existing.getId());
            candidate.setCreatedAt(existing.getCreatedAt());
        }

        try {
            service.validateReport(candidate);
            service.checkErrorCodeAvailable(candidate);
        } catch (IllegalArgumentException ex) {
            RetroDialog.error(this, "Invalid Report", ex.getMessage());
            return;
        } catch (SQLException ex) {
            RetroDialog.error(this, "Database Error",
                    ex.getMessage() != null ? ex.getMessage() : "Could not verify error code.");
            return;
        }

        result = candidate;
        dispose();
    }

    public ErrorReport getResult() {
        return result;
    }

    private GridBagConstraints labelConstraints() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx  = 0;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(8, 0, 8, 12);
        return c;
    }

    private GridBagConstraints fieldConstraints() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx   = 1;
        c.fill    = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets  = new Insets(8, 0, 8, 0);
        return c;
    }
}
