package com.pos.ui.components;

import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel kartu datar minimalis bersudut membulat (FlatLaf-aligned) & KPI Stat Card.
 */
public class RoundedCardPanel extends JPanel {

    private final int arc;
    private Color accentTopColor;

    public RoundedCardPanel() {
        this(new BorderLayout(), 12, null);
    }

    public RoundedCardPanel(LayoutManager layout) {
        this(layout, 12, null);
    }

    public RoundedCardPanel(LayoutManager layout, int arc, Color accentTopColor) {
        super(layout);
        this.arc = arc;
        this.accentTopColor = accentTopColor;
        setOpaque(false);
        setBackground(POSTheme.BG_CARD);
    }

    public void setAccentTopColor(Color accentTopColor) {
        this.accentTopColor = accentTopColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D.Double shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc);

        g2.setColor(getBackground());
        g2.fill(shape);

        if (accentTopColor != null) {
            Shape oldClip = g2.getClip();
            g2.setClip(shape);
            g2.setColor(accentTopColor);
            g2.fillRect(0, 0, w, 4);
            g2.setClip(oldClip);
        }

        g2.setColor(POSTheme.BORDER_COLOR);
        g2.draw(shape);

        g2.dispose();
        super.paintComponent(g);
    }

    /**
     * Komponen kartu ringkasan KPI minimalis untuk Dashboard Admin.
     */
    public static class KpiStatCard extends RoundedCardPanel {
        private final JLabel lblTitle;
        private final JLabel lblValue;
        private final JLabel lblSub;

        public KpiStatCard(String title, String initialValue, String subtitle, Color accentColor) {
            super(new BorderLayout(), 12, accentColor);
            setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

            lblTitle = new JLabel(title);
            lblTitle.setFont(POSTheme.fontBold(11));
            lblTitle.setForeground(POSTheme.TEXT_SECONDARY);

            lblValue = new JLabel(initialValue);
            lblValue.setFont(POSTheme.fontTitle(22));
            lblValue.setForeground(POSTheme.TEXT_PRIMARY);

            lblSub = new JLabel(subtitle);
            lblSub.setFont(POSTheme.fontRegular(11));
            lblSub.setForeground(accentColor);

            content.add(lblTitle);
            content.add(Box.createVerticalStrut(6));
            content.add(lblValue);
            content.add(Box.createVerticalStrut(4));
            content.add(lblSub);

            add(content, BorderLayout.CENTER);
        }

        public void updateStat(String value, String subtitle) {
            lblValue.setText(value);
            lblSub.setText(subtitle);
        }
    }
}
