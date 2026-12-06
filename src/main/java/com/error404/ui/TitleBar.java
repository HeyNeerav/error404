package com.error404.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

class TitleBar extends JComponent {

    private static final int BAR_HEIGHT = 30;
    private static final int BTN_SIZE  = 22;
    private static final int BTN_MARGIN = 4;

    private final String title;
    private final JDialog owner;
    private boolean closePressed = false;

    TitleBar(String title, JDialog owner) {
        this.title = title;
        this.owner = owner;
        setPreferredSize(new Dimension(0, BAR_HEIGHT));

        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                closePressed = isOverCloseButton(e.getX());
                repaint();
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (closePressed && isOverCloseButton(e.getX())) {
                    owner.dispose();
                }
                closePressed = false;
                repaint();
            }
        });
    }

    private boolean isOverCloseButton(int x) {
        return x >= getWidth() - BTN_SIZE - BTN_MARGIN - 4;
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        GradientPaint gradient = new GradientPaint(
                0, 0, RetroDialog.NAVY,
                getWidth(), 0, RetroDialog.NAVY2);
        g2.setPaint(gradient);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Dialog", Font.BOLD, 13));
        g2.drawString(title, 10, 20);

        int bx = getWidth() - BTN_SIZE - BTN_MARGIN;
        int by = (BAR_HEIGHT - BTN_SIZE) / 2;

        g2.setColor(closePressed ? Color.GRAY : new Color(0xC0, 0xC0, 0xC0));
        g2.fillRect(bx, by, BTN_SIZE, BTN_SIZE);
        g2.setColor(Color.WHITE);
        g2.drawLine(bx, by, bx + BTN_SIZE - 2, by);
        g2.drawLine(bx, by, bx, by + BTN_SIZE - 2);
        g2.setColor(Color.GRAY);
        g2.drawLine(bx + BTN_SIZE - 1, by, bx + BTN_SIZE - 1, by + BTN_SIZE - 1);
        g2.drawLine(bx, by + BTN_SIZE - 1, bx + BTN_SIZE - 1, by + BTN_SIZE - 1);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Dialog", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int tx = bx + (BTN_SIZE - fm.stringWidth("×")) / 2;
        int ty = by + (BTN_SIZE + fm.getAscent()) / 2 - 2;
        g2.drawString("×", tx, ty);

        g2.dispose();
    }
}

class IconPanel extends JComponent {

    private final RetroDialog.IconType type;

    IconPanel(RetroDialog.IconType type) {
        this.type = type;
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = getWidth()  / 2;
        int cy = getHeight() / 2;
        int r  = 22;

        switch (type) {
            case ERROR -> {
                g2.setColor(new Color(0xCC, 0x00, 0x00));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 9, cy - 9, cx + 9, cy + 9);
                g2.drawLine(cx + 9, cy - 9, cx - 9, cy + 9);
            }
            case WARNING -> {
                g2.setColor(new Color(0xFF, 0xE1, 0x00));
                int[] xs = { cx, cx - 24, cx + 24 };
                int[] ys = { cy - 24, cy + 22, cy + 22 };
                g2.fillPolygon(xs, ys, 3);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx, cy - 10, cx, cy + 4);
                g2.fillOval(cx - 2, cy + 9, 5, 5);
            }
            case INFO -> {
                g2.setColor(new Color(0x00, 0x00, 0xB8));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Dialog", Font.BOLD, 28));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("i", cx - fm.stringWidth("i") / 2 + 1, cy + 10);
            }
        }

        g2.dispose();
    }
}
