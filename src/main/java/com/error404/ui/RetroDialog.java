package com.error404.ui;

import com.error404.model.ErrorReport;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RetroDialog extends JDialog {

    public static final Color SILVER = new Color(0xC0, 0xC0, 0xC0);
    public static final Color NAVY   = new Color(0x00, 0x00, 0x80);
    public static final Color NAVY2  = new Color(0x10, 0x84, 0xD0);

    private boolean confirmed = false;
    private final JPanel root;
    private final Window owner;

    private RetroDialog(Window parent, String title) {
        super(parent, Dialog.ModalityType.APPLICATION_MODAL);
        this.owner = parent;
        setUndecorated(true);
        setResizable(false);

        root = new JPanel(new BorderLayout());
        root.setBackground(SILVER);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED,
                        Color.WHITE, new Color(0xDF, 0xDF, 0xDF),
                        new Color(0x40, 0x40, 0x40), new Color(0x80, 0x80, 0x80)),
                BorderFactory.createBevelBorder(BevelBorder.RAISED,
                        Color.WHITE, new Color(0xDF, 0xDF, 0xDF),
                        new Color(0x40, 0x40, 0x40), new Color(0x80, 0x80, 0x80))));

        root.add(new TitleBar(title, this), BorderLayout.NORTH);
        setContentPane(root);
    }

    private void setBody(JComponent body) {
        root.add(body, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(owner);
    }

    private void showIt() {
        setVisible(true);
    }

    private static JPanel buildMessageBody(RetroDialog dlg, String message,
                                           IconType icon, boolean showConfirmButtons) {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(SILVER);
        body.setBorder(new EmptyBorder(18, 18, 10, 18));

        IconPanel iconPanel = new IconPanel(icon);
        iconPanel.setPreferredSize(new Dimension(48, 48));
        body.add(iconPanel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(SILVER);

        String[] parts = message.split("\n", 2);
        JLabel headline = new JLabel(parts[0]);
        headline.setFont(new Font("Dialog", Font.BOLD, 13));
        headline.setForeground(Color.BLACK);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(headline);

        if (parts.length > 1 && !parts[1].isBlank()) {
            JLabel detail = new JLabel(
                    "<html><div style='width:320px'>" + parts[1].replace("\n", "<br>") + "</div></html>");
            detail.setFont(new Font("Dialog", Font.PLAIN, 12));
            detail.setForeground(Color.BLACK);
            detail.setAlignmentX(Component.LEFT_ALIGNMENT);
            textPanel.add(Box.createVerticalStrut(6));
            textPanel.add(detail);
        }

        body.add(textPanel, BorderLayout.CENTER);
        body.add(buildButtonBar(dlg, showConfirmButtons), BorderLayout.SOUTH);
        return body;
    }

    private static JPanel buildButtonBar(RetroDialog dlg, boolean showConfirmButtons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        bar.setBackground(SILVER);
        bar.setBorder(new EmptyBorder(10, 0, 4, 0));

        if (showConfirmButtons) {
            JButton yes = retroButton("Yes");
            JButton no  = retroButton("No");
            yes.addActionListener(e -> { dlg.confirmed = true;  dlg.dispose(); });
            no.addActionListener( e -> { dlg.confirmed = false; dlg.dispose(); });
            dlg.getRootPane().setDefaultButton(no);
            bar.add(yes);
            bar.add(no);
        } else {
            JButton ok = retroButton("OK");
            ok.addActionListener(e -> dlg.dispose());
            dlg.getRootPane().setDefaultButton(ok);
            bar.add(ok);
        }
        return bar;
    }

    static JButton retroButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Dialog", Font.BOLD, 12));
        btn.setForeground(Color.BLACK);
        btn.setBackground(SILVER);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED,
                        Color.WHITE, new Color(0xDF, 0xDF, 0xDF),
                        new Color(0x40, 0x40, 0x40), new Color(0x80, 0x80, 0x80)),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void error(Component parent, String title, String message) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        RetroDialog d = new RetroDialog(w, title);
        d.setBody(buildMessageBody(d, message, IconType.ERROR, false));
        d.showIt();
    }

    public static void warning(Component parent, String title, String message) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        RetroDialog d = new RetroDialog(w, title);
        d.setBody(buildMessageBody(d, message, IconType.WARNING, false));
        d.showIt();
    }

    public static void info(Component parent, String title, String message) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        RetroDialog d = new RetroDialog(w, title);
        d.setBody(buildMessageBody(d, message, IconType.INFO, false));
        d.showIt();
    }

    public static boolean confirm(Component parent, String title, String message) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        RetroDialog d = new RetroDialog(w, title);
        d.setBody(buildMessageBody(d, message, IconType.WARNING, true));
        d.showIt();
        return d.confirmed;
    }

    public static void glitch(Component parent, ErrorReport report,
                               String suggestedFix, Runnable onNext) {
        Window w = SwingUtilities.getWindowAncestor(parent);
        RetroDialog d = new RetroDialog(w, "REALITY.EXE — Unexpected Bug Detected");
        d.setBody(buildGlitchBody(d, report, suggestedFix, onNext));
        d.showIt();
    }

    private static JPanel buildGlitchBody(RetroDialog dlg, ErrorReport report,
                                           String suggestedFix, Runnable onNext) {
        // ── Skill palette: #000080 navy bar, #C0C0C0 silver body, #FFFFFF content ──

        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setBackground(SILVER);

        // Title bar strip — same navy as the window chrome, with the error code
        JPanel banner = new JPanel(new BorderLayout(0, 0));
        banner.setBackground(NAVY);
        banner.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel codeLabel = new JLabel(report.getErrorCode());
        codeLabel.setFont(new Font("Dialog", Font.BOLD, 20));
        codeLabel.setForeground(Color.WHITE);

        // Severity indicator — right-aligned, same navy bar, white text
        JLabel sevLabel = new JLabel("[ " + report.getSeverity().toUpperCase() + " ]");
        sevLabel.setFont(new Font("Monospaced", Font.BOLD, 11));
        sevLabel.setForeground(Color.WHITE);
        sevLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        banner.add(codeLabel, BorderLayout.WEST);
        banner.add(sevLabel,  BorderLayout.EAST);

        // White content area — sunken bevel per skill spec
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createBevelBorder(BevelBorder.LOWERED,
                        new Color(0x80, 0x80, 0x80), Color.BLACK,
                        new Color(0xDF, 0xDF, 0xDF), Color.WHITE),
                new EmptyBorder(10, 12, 10, 12)));

        // Bug title — bold, black on white
        JLabel titleLabel = new JLabel(
                "<html><b>" + Theme.truncate(report.getTitle(), 56) + "</b></html>");
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 13));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // First sentence of description — plain, slightly grey
        String raw     = report.getDescription() != null ? report.getDescription() : "";
        String oneLine = raw.split("\\.")[0].trim();
        JLabel descLabel = new JLabel(
                "<html><div style='width:370px'>" + Theme.truncate(oneLine, 90) + ".</div></html>");
        descLabel.setFont(new Font("Dialog", Font.PLAIN, 12));
        descLabel.setForeground(new Color(0x44, 0x44, 0x44));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Suggested fix — etched group box, text wraps freely
        JPanel fixBox = new JPanel();
        fixBox.setLayout(new BoxLayout(fixBox, BoxLayout.Y_AXIS));
        fixBox.setBackground(SILVER);
        fixBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(
                        new Color(0xDF, 0xDF, 0xDF), new Color(0x80, 0x80, 0x80)),
                new EmptyBorder(6, 8, 6, 8)));
        fixBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel fixHead = new JLabel("SUGGESTED FIX:");
        fixHead.setFont(new Font("Dialog", Font.BOLD, 11));
        fixHead.setForeground(NAVY);
        fixHead.setAlignmentX(Component.LEFT_ALIGNMENT);

        // No max height — the HTML label sizes itself to fit the wrapped text
        JLabel fixText = new JLabel(
                "<html><div style='width:360px'>" + suggestedFix + "</div></html>");
        fixText.setFont(new Font("Dialog", Font.PLAIN, 12));
        fixText.setForeground(Color.BLACK);
        fixText.setAlignmentX(Component.LEFT_ALIGNMENT);

        fixBox.add(fixHead);
        fixBox.add(Box.createVerticalStrut(3));
        fixBox.add(fixText);

        content.add(titleLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(descLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(fixBox);

        // Footer — flavour text left, buttons right
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(SILVER);
        footer.setBorder(new EmptyBorder(8, 14, 10, 14));

        JLabel flavourLabel = new JLabel(flavourForSeverity(report.getSeverity()));
        flavourLabel.setFont(new Font("Dialog", Font.ITALIC, 11));
        flavourLabel.setForeground(new Color(0x60, 0x60, 0x60));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setBackground(SILVER);

        if (onNext != null) {
            JButton next = retroButton("Next  →");
            next.addActionListener(e -> { dlg.dispose(); onNext.run(); });
            buttons.add(next);
        }

        JButton ok = retroButton("OK");
        ok.addActionListener(e -> dlg.dispose());
        dlg.getRootPane().setDefaultButton(ok);
        buttons.add(ok);

        footer.add(flavourLabel, BorderLayout.WEST);
        footer.add(buttons,      BorderLayout.EAST);

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(SILVER);
        contentWrapper.setBorder(new EmptyBorder(10, 10, 4, 10));
        contentWrapper.add(content, BorderLayout.CENTER);

        body.add(banner,         BorderLayout.NORTH);
        body.add(contentWrapper, BorderLayout.CENTER);
        body.add(footer,         BorderLayout.SOUTH);
        return body;
    }

    private static String flavourForSeverity(String severity) {
        return switch (severity) {
            case "Minor"            -> "Reality is slightly inconvenienced.";
            case "Major"            -> "Reality is having a bad day.";
            case "Critical"         -> "Reality requires immediate intervention.";
            case "Reality Collapse" -> "We recommend evacuating the universe.";
            default                 -> "Status of reality: unknown.";
        };
    }

    enum IconType { ERROR, WARNING, INFO }
}
