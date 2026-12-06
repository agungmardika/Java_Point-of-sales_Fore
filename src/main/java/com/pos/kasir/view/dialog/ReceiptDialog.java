package com.pos.kasir.view.dialog;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Order;
import com.pos.ui.output.ReceiptService;
import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Dialog pratinjau & cetak struk transaksi berbasis snapshot ORDER_ITEMS.
 * Menggunakan layanan terpusat `ReceiptService` (modul Output bersama — Jobdesk Agung).
 */
public class ReceiptDialog extends JDialog {

    public ReceiptDialog(Window owner, Order order) {
        super(owner, "Struk Pembayaran - " + order.getKodeOrder(), ModalityType.APPLICATION_MODAL);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JTextArea txtReceipt = new JTextArea(ReceiptService.buildReceiptText(order));
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtReceipt.setBackground(new Color(250, 250, 248));
        txtReceipt.setForeground(POSTheme.ESPRESSO_DARK);
        txtReceipt.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setPreferredSize(new Dimension(350, 420));
        scroll.setBorder(BorderFactory.createLineBorder(POSTheme.BORDER));
        root.add(scroll, BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setOpaque(false);

        JButton btnClose = new JButton("Tutup");
        btnClose.setFont(POSTheme.fontBold(13));
        btnClose.putClientProperty(FlatClientProperties.STYLE,
                "background:#F1F3EF; foreground:#24201F; borderWidth:0; arc:10; margin:8,16,8,16");
        btnClose.addActionListener(e -> dispose());

        JButton btnPrint = new JButton("Cetak Struk");
        btnPrint.setFont(POSTheme.fontBold(13));
        btnPrint.putClientProperty(FlatClientProperties.STYLE,
                "background:#135621; foreground:#FFFFFF; hoverBackground:#1B6B2C; pressedBackground:#0F451A; borderWidth:0; arc:10; margin:8,16,8,16");
        btnPrint.addActionListener(e -> ReceiptService.printTextArea(this, txtReceipt));

        pnlBtns.add(btnClose);
        pnlBtns.add(btnPrint);
        root.add(pnlBtns, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }
}
