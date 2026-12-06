package com.pos.kasir.view.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.OrderItem;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Baris item di keranjang POS Kasir dengan layout yang tidak tumpang tindih pada lebar sempit.
 */
public class CartItemPanel extends JPanel {
    private final OrderItem item;
    private final JLabel lblQty;
    private final JLabel lblSubtotal;

    public CartItemPanel(OrderItem item, Runnable onUpdate, Consumer<CartItemPanel> onRemove) {
        this.item = item;
        setLayout(new BorderLayout(10, 4));
        setBackground(POSTheme.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, POSTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 2, 10, 2)
        ));
        setAlignmentX(Component.LEFT_ALIGNMENT);

        // Left: Size pill
        JLabel lblSize = new JLabel(item.getUkuranShortCode(), SwingConstants.CENTER);
        lblSize.setFont(POSTheme.fontBold(12));
        lblSize.setForeground(POSTheme.GREEN_PRIMARY);
        lblSize.setOpaque(true);
        lblSize.setBackground(POSTheme.GREEN_SOFT);
        lblSize.setPreferredSize(new Dimension(30, 30));
        lblSize.putClientProperty(FlatClientProperties.STYLE, "arc:8");

        JPanel pnlBadgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        pnlBadgeWrap.setOpaque(false);
        pnlBadgeWrap.add(lblSize);
        add(pnlBadgeWrap, BorderLayout.WEST);

        // Center: Name & Note (tidak pakai fixed height yang memotong)
        JPanel pnlInfo = new JPanel();
        pnlInfo.setLayout(new BoxLayout(pnlInfo, BoxLayout.Y_AXIS));
        pnlInfo.setOpaque(false);

        JLabel lblName = new JLabel(item.getNamaProdukSnapshot());
        lblName.setFont(POSTheme.fontBold(13));
        lblName.setForeground(POSTheme.TEXT_TITLE);
        pnlInfo.add(lblName);

        if (item.getCatatanKustom() != null && !item.getCatatanKustom().isEmpty()) {
            JLabel lblNote = new JLabel(item.getCatatanKustom());
            lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            lblNote.setForeground(POSTheme.TEXT_MUTED);
            pnlInfo.add(lblNote);
        }

        lblSubtotal = new JLabel(AppConfig.formatRupiah(item.getSubtotal()));
        lblSubtotal.setFont(POSTheme.fontBold(13));
        lblSubtotal.setForeground(POSTheme.GREEN_PRIMARY);
        pnlInfo.add(Box.createRigidArea(new Dimension(0, 2)));
        pnlInfo.add(lblSubtotal);
        add(pnlInfo, BorderLayout.CENTER);

        // Right: Stepper
        JPanel pnlQty = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
        pnlQty.setOpaque(false);

        JButton btnMin = createQtyBtn("-");
        lblQty = new JLabel(String.valueOf(item.getQty()), SwingConstants.CENTER);
        lblQty.setFont(POSTheme.fontBold(13));
        lblQty.setPreferredSize(new Dimension(20, 26));
        JButton btnPlus = createQtyBtn("+");

        btnMin.addActionListener(e -> {
            if (item.getQty() > 1) {
                item.setQty(item.getQty() - 1);
                refresh();
                onUpdate.run();
            } else {
                onRemove.accept(this);
            }
        });
        btnPlus.addActionListener(e -> {
            item.setQty(item.getQty() + 1);
            refresh();
            onUpdate.run();
        });

        pnlQty.add(btnMin);
        pnlQty.add(lblQty);
        pnlQty.add(btnPlus);
        add(pnlQty, BorderLayout.EAST);

        Dimension pref = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(70, pref.height + 6)));
    }

    private JButton createQtyBtn(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(26, 26));
        b.setFont(POSTheme.fontBold(13));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "background:#F1F3EF; foreground:#24201F; hoverBackground:#E2E6DF; pressedBackground:#D5DBD1; borderWidth:0; arc:8; margin:0,0,0,0");
        return b;
    }

    public void refresh() {
        lblQty.setText(String.valueOf(item.getQty()));
        lblSubtotal.setText(AppConfig.formatRupiah(item.getSubtotal()));
    }

    public OrderItem getOrderItem() {
        return item;
    }
}
