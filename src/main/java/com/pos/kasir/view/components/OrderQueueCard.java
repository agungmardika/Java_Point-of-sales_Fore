package com.pos.kasir.view.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Order;
import com.pos.core.model.OrderItem;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Kartu order modern bergaya Fore Coffee untuk papan antrean Kasir (KIOSK & KASIR).
 */
public class OrderQueueCard extends JPanel {
    public OrderQueueCard(Order order,
                          Consumer<Order> onPay,
                          Consumer<Order> onAdvanceStatus,
                          Consumer<Order> onCancel,
                          Consumer<Order> onReceipt) {
        setLayout(new BorderLayout(0, 0));
        setBackground(POSTheme.CARD_BG);
        putClientProperty(FlatClientProperties.STYLE, "arc:16; border:1,1,1,1,#E0E4DD");

        Color accent = statusColor(order.getStatus());

        // Left vertical accent bar
        JPanel accentBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(4, 10, 4, Math.max(10, getHeight() - 20), 4, 4);
                g2.dispose();
            }
        };
        accentBar.setOpaque(false);
        accentBar.setPreferredSize(new Dimension(12, 0));
        add(accentBar, BorderLayout.WEST);

        // Main card body
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 6, 14, 14));

        // 1. Header: Customer + Kode Order + Source Pill & Time
        JPanel pnlHeader = new JPanel(new BorderLayout(8, 2));
        pnlHeader.setOpaque(false);

        JPanel pnlCustGroup = new JPanel();
        pnlCustGroup.setLayout(new BoxLayout(pnlCustGroup, BoxLayout.Y_AXIS));
        pnlCustGroup.setOpaque(false);

        JLabel lblCust = new JLabel(order.getNamaPelanggan());
        lblCust.setFont(POSTheme.fontTitle(15));
        lblCust.setForeground(POSTheme.ESPRESSO_DARK);

        JLabel lblCode = new JLabel(order.getKodeOrder() + " • " + AppConfig.formatTime(order.getCreatedAt()));
        lblCode.setFont(POSTheme.fontRegular(11));
        lblCode.setForeground(POSTheme.TEXT_MUTED);

        pnlCustGroup.add(lblCust);
        pnlCustGroup.add(lblCode);

        JPanel pnlRightBadges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        pnlRightBadges.setOpaque(false);

        boolean isKiosk = Order.SUMBER_KIOSK.equalsIgnoreCase(order.getSumberOrder());
        String sumberLabel = isKiosk ? "SELF-ORDER KIOSK" : "KASIR";
        JLabel lblSrc = new JLabel(sumberLabel);
        lblSrc.setFont(POSTheme.fontBold(10));
        lblSrc.setOpaque(true);
        lblSrc.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        if (isKiosk) {
            lblSrc.setBackground(POSTheme.TEAL_SOFT);
            lblSrc.setForeground(POSTheme.SLATE_TEAL);
        } else {
            lblSrc.setBackground(POSTheme.OLIVE_SOFT);
            lblSrc.setForeground(POSTheme.GREEN_OLIVE);
        }
        pnlRightBadges.add(lblSrc);

        pnlHeader.add(pnlCustGroup, BorderLayout.CENTER);
        pnlHeader.add(pnlRightBadges, BorderLayout.EAST);
        body.add(pnlHeader, BorderLayout.NORTH);

        // 2. Inset Item List Box
        JPanel pnlItemsBox = new JPanel();
        pnlItemsBox.setLayout(new BoxLayout(pnlItemsBox, BoxLayout.Y_AXIS));
        pnlItemsBox.setBackground(new Color(247, 248, 245));
        pnlItemsBox.putClientProperty(FlatClientProperties.STYLE, "arc:10");
        pnlItemsBox.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        int maxShown = Math.min(3, order.getItems().size());
        for (int i = 0; i < maxShown; i++) {
            OrderItem it = order.getItems().get(i);
            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblQty = new JLabel(it.getQty() + "x");
            lblQty.setFont(POSTheme.fontBold(12));
            lblQty.setForeground(POSTheme.GREEN_PRIMARY);

            JLabel lblItemName = new JLabel(it.getNamaProdukSnapshot() + " (" + it.getUkuranShortCode() + ")");
            lblItemName.setFont(POSTheme.fontRegular(12));
            lblItemName.setForeground(POSTheme.ESPRESSO_DARK);

            row.add(lblQty, BorderLayout.WEST);
            row.add(lblItemName, BorderLayout.CENTER);
            pnlItemsBox.add(row);

            if (it.getCatatanKustom() != null && !it.getCatatanKustom().isEmpty()) {
                JLabel lblNote = new JLabel("   • " + it.getCatatanKustom());
                lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                lblNote.setForeground(POSTheme.TEXT_MUTED);
                lblNote.setAlignmentX(Component.LEFT_ALIGNMENT);
                pnlItemsBox.add(lblNote);
            }
            if (i < maxShown - 1) {
                pnlItemsBox.add(Box.createRigidArea(new Dimension(0, 4)));
            }
        }
        if (order.getItems().size() > 3) {
            pnlItemsBox.add(Box.createRigidArea(new Dimension(0, 4)));
            JLabel lblMore = new JLabel("+" + (order.getItems().size() - 3) + " item lainnya");
            lblMore.setFont(POSTheme.fontBold(11));
            lblMore.setForeground(POSTheme.SLATE_TEAL);
            lblMore.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlItemsBox.add(lblMore);
        }
        body.add(pnlItemsBox, BorderLayout.CENTER);

        // 3. Footer: Status Pill + Total + Balanced Action Buttons
        JPanel pnlFooter = new JPanel(new BorderLayout(0, 10));
        pnlFooter.setOpaque(false);

        JPanel pnlTotalRow = new JPanel(new BorderLayout(8, 0));
        pnlTotalRow.setOpaque(false);

        JLabel lblStatus = new JLabel(order.getStatusDisplayLabel());
        lblStatus.setFont(POSTheme.fontBold(11));
        lblStatus.setOpaque(true);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        lblStatus.setBackground(statusBgSoft(order.getStatus()));
        lblStatus.setForeground(accent);

        JLabel lblTotal = new JLabel(AppConfig.formatRupiah(order.getTotalHarga()), SwingConstants.RIGHT);
        lblTotal.setFont(POSTheme.fontTitle(15));
        lblTotal.setForeground(POSTheme.GREEN_PRIMARY);

        pnlTotalRow.add(lblStatus, BorderLayout.WEST);
        pnlTotalRow.add(lblTotal, BorderLayout.EAST);
        pnlFooter.add(pnlTotalRow, BorderLayout.NORTH);

        // Action Buttons (balanced 2-column grid)
        JPanel pnlActions = new JPanel(new GridLayout(1, 0, 8, 0));
        pnlActions.setOpaque(false);

        String st = order.getStatus() == null ? "" : order.getStatus().toUpperCase();
        if (Order.STATUS_UNPAID.equals(st)) {
            JButton btnCancel = createActionBtn("Batal", "#FCEDEE", "#B92D37", "#F7D9DC");
            btnCancel.addActionListener(e -> onCancel.accept(order));
            JButton btnPay = createActionBtn("Proses Bayar", "#135428", "#FFFFFF", "#1D6A36");
            btnPay.addActionListener(e -> onPay.accept(order));
            pnlActions.add(btnCancel);
            pnlActions.add(btnPay);
        } else {
            JButton btnReceipt = createActionBtn("Struk", "#F1F3EF", "#2D2424", "#E2E6DF");
            btnReceipt.addActionListener(e -> onReceipt.accept(order));
            pnlActions.add(btnReceipt);

            String nextLabel = switch (st) {
                case Order.STATUS_PAID -> "Siapkan";
                case Order.STATUS_PREPARING -> "Siap Diambil";
                case Order.STATUS_READY -> "Selesaikan";
                default -> null;
            };
            if (nextLabel != null) {
                boolean isReady = Order.STATUS_READY.equals(st);
                String bgHex = isReady ? "#135428" : "#12486B";
                String hoverHex = isReady ? "#1D6A36" : "#195D89";
                JButton btnNext = createActionBtn(nextLabel, bgHex, "#FFFFFF", hoverHex);
                btnNext.addActionListener(e -> onAdvanceStatus.accept(order));
                pnlActions.add(btnNext);
            }
        }
        pnlFooter.add(pnlActions, BorderLayout.SOUTH);
        body.add(pnlFooter, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);

        Dimension pref = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
    }

    private JButton createActionBtn(String text, String bgHex, String fgHex, String hoverHex) {
        JButton btn = new JButton(text);
        btn.setFont(POSTheme.fontBold(12));
        btn.setPreferredSize(new Dimension(0, 34));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "background:" + bgHex + "; foreground:" + fgHex + "; hoverBackground:" + hoverHex
                        + "; borderWidth:0; arc:10; margin:4,10,4,10");
        return btn;
    }

    private Color statusColor(String status) {
        if (status == null) return POSTheme.TEXT_MUTED;
        return switch (status.toUpperCase()) {
            case Order.STATUS_UNPAID -> POSTheme.AMBER_WARM;
            case Order.STATUS_PAID, Order.STATUS_PREPARING -> POSTheme.SLATE_TEAL;
            case Order.STATUS_READY, Order.STATUS_COMPLETED -> POSTheme.GREEN_PRIMARY;
            case Order.STATUS_CANCELLED -> POSTheme.DANGER;
            default -> POSTheme.TEXT_MUTED;
        };
    }

    private Color statusBgSoft(String status) {
        if (status == null) return POSTheme.GREEN_SOFT;
        return switch (status.toUpperCase()) {
            case Order.STATUS_UNPAID -> POSTheme.AMBER_SOFT;
            case Order.STATUS_PAID, Order.STATUS_PREPARING -> POSTheme.TEAL_SOFT;
            case Order.STATUS_READY, Order.STATUS_COMPLETED -> POSTheme.GREEN_SOFT;
            case Order.STATUS_CANCELLED -> POSTheme.DANGER_SOFT;
            default -> POSTheme.GREEN_SOFT;
        };
    }
}
