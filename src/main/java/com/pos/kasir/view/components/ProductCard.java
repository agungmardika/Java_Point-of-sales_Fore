package com.pos.kasir.view.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Product;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Kartu menu Fore Coffee yang responsif tanpa tumpang tindih teks.
 */
public class ProductCard extends JPanel {
    public ProductCard(Product product, Consumer<Product> onClick) {
        boolean available = product.isBisaDipesan();

        setPreferredSize(new Dimension(186, 238));
        setMinimumSize(new Dimension(186, 238));
        setBackground(POSTheme.CARD_BG);
        setLayout(new BorderLayout());
        putClientProperty(FlatClientProperties.STYLE, "arc:16; border:1,1,1,1,#E0E4DD");

        // Visual Cup / Pastry Header
        JPanel pnlVisual = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                Color bgTint = available ? pickCategoryTint(product.getNamaKategori()) : new Color(238, 239, 236);
                g2.setColor(bgTint);
                g2.fill(new RoundRectangle2D.Double(10, 10, w - 20, h - 14, 14, 14));

                drawMinimalEmblem(g2, w / 2, (h / 2) + 8, product.getNamaKategori(), available);
                g2.dispose();
            }
        };
        pnlVisual.setOpaque(false);
        pnlVisual.setPreferredSize(new Dimension(0, 118));
        pnlVisual.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 14));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeRow.setOpaque(false);
        JLabel lblStock = new JLabel(buildStockText(product));
        lblStock.setFont(POSTheme.fontBold(10));
        lblStock.setOpaque(true);
        lblStock.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
        if (!available) {
            lblStock.setBackground(POSTheme.DANGER_SOFT);
            lblStock.setForeground(POSTheme.DANGER);
        } else if (product.getStok() <= 8) {
            lblStock.setBackground(POSTheme.AMBER_SOFT);
            lblStock.setForeground(POSTheme.AMBER_WARM);
        } else {
            lblStock.setBackground(Color.WHITE);
            lblStock.setForeground(POSTheme.GREEN_OLIVE);
        }
        badgeRow.add(lblStock);
        pnlVisual.add(badgeRow, BorderLayout.NORTH);
        add(pnlVisual, BorderLayout.NORTH);

        // Info section menggunakan BorderLayout agar judul & harga tidak pernah bertumpuk
        JPanel pnlInfo = new JPanel(new BorderLayout(0, 6));
        pnlInfo.setOpaque(false);
        pnlInfo.setBorder(BorderFactory.createEmptyBorder(4, 14, 12, 14));

        JPanel pnlTextTop = new JPanel();
        pnlTextTop.setLayout(new BoxLayout(pnlTextTop, BoxLayout.Y_AXIS));
        pnlTextTop.setOpaque(false);

        JLabel lblCat = new JLabel(product.getNamaKategori().toUpperCase());
        lblCat.setFont(POSTheme.fontBold(10));
        lblCat.setForeground(POSTheme.TEXT_MUTED);
        lblCat.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblName = new JLabel("<html><body style='width:148px'>" + product.getNamaProduk() + "</body></html>");
        lblName.setFont(POSTheme.fontBold(13));
        lblName.setForeground(available ? POSTheme.TEXT_TITLE : POSTheme.TEXT_MUTED);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlTextTop.add(lblCat);
        pnlTextTop.add(Box.createRigidArea(new Dimension(0, 3)));
        pnlTextTop.add(lblName);

        String priceText = available
                ? (product.getVariants().size() > 1 ? "Mulai " : "") + AppConfig.formatRupiah(product.getHargaMulai())
                : "Stok Habis";
        JLabel lblPrice = new JLabel(priceText);
        lblPrice.setFont(POSTheme.fontBold(14));
        lblPrice.setForeground(available ? POSTheme.GREEN_PRIMARY : POSTheme.DANGER);

        pnlInfo.add(pnlTextTop, BorderLayout.NORTH);
        pnlInfo.add(lblPrice, BorderLayout.SOUTH);
        add(pnlInfo, BorderLayout.CENTER);

        if (available) {
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.accept(product);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    putClientProperty(FlatClientProperties.STYLE, "arc:16; border:2,2,2,2,#135428");
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    putClientProperty(FlatClientProperties.STYLE, "arc:16; border:1,1,1,1,#E0E4DD");
                }
            });
        }
    }

    private String buildStockText(Product p) {
        if (!p.isAvailable() || p.getStok() <= 0) return "Habis";
        return "Stok " + p.getStok();
    }

    private Color pickCategoryTint(String category) {
        if (category == null) return POSTheme.GREEN_SOFT;
        if (category.contains("Non-Coffee")) return POSTheme.TEAL_SOFT;
        if (category.contains("Deli")) return POSTheme.AMBER_SOFT;
        if (category.contains("Classic")) return POSTheme.OLIVE_SOFT;
        return POSTheme.GREEN_SOFT;
    }

    private void drawMinimalEmblem(Graphics2D g2, int cx, int cy, String category, boolean available) {
        Color main = !available ? new Color(165, 168, 165)
                : (category != null && category.contains("Non-Coffee") ? POSTheme.SLATE_TEAL
                : (category != null && category.contains("Deli") ? POSTheme.ESPRESSO_DARK
                : POSTheme.GREEN_PRIMARY));

        g2.setColor(main);
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (category != null && category.contains("Deli")) {
            g2.drawArc(cx - 20, cy - 10, 40, 22, 0, 180);
            g2.drawLine(cx - 20, cy + 1, cx + 20, cy + 1);
            g2.drawLine(cx - 9, cy - 8, cx - 5, cy + 1);
            g2.drawLine(cx + 9, cy - 8, cx + 5, cy + 1);
        } else {
            int[] xPts = {cx - 13, cx + 13, cx + 9, cx - 9};
            int[] yPts = {cy - 11, cy - 11, cy + 16, cy + 16};
            g2.drawPolygon(xPts, yPts, 4);
            g2.drawRoundRect(cx - 16, cy - 17, 32, 6, 4, 4);
            g2.fillOval(cx - 4, cy - 2, 8, 8);
        }
    }
}
