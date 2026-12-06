package com.pos.kasir.view.dialog;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Order;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog pembayaran kasir mendukung metode TUNAI (numpad + kembalian), QRIS, dan DEBIT.
 */
public class PaymentDialog extends JDialog {
    private boolean success = false;
    private final int totalTagihan;
    private String selectedMethod = Order.METODE_TUNAI;
    private String inputStr = "";
    private int uangBayar = 0;

    private JToggleButton btnTunai, btnQris, btnDebit;
    private JPanel pnlCashSection;
    private JPanel pnlNonCashSection;
    private CardLayout methodCardLayout;
    private JPanel pnlMethodCards;
    private JLabel lblDisplay, lblKembali, lblNonCashInfo;
    private JButton btnConfirm;

    public PaymentDialog(Window owner, String titleSubtitle, int totalTagihan) {
        super(owner, "Proses Pembayaran", ModalityType.APPLICATION_MODAL);
        this.totalTagihan = totalTagihan;
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));

        // Top summary
        JPanel pnlTop = new JPanel(new BorderLayout(0, 10));
        pnlTop.setOpaque(false);

        JLabel lblTitle = new JLabel(titleSubtitle != null ? titleSubtitle : "Pembayaran Transaksi");
        lblTitle.setFont(POSTheme.fontBold(15));
        lblTitle.setForeground(POSTheme.TEXT_TITLE);

        JPanel pnlTagihan = new JPanel(new BorderLayout());
        pnlTagihan.setBackground(POSTheme.GREEN_SOFT);
        pnlTagihan.putClientProperty(FlatClientProperties.STYLE, "arc:14");
        pnlTagihan.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel lblTagihanCaption = new JLabel("Total Tagihan");
        lblTagihanCaption.setFont(POSTheme.fontRegular(13));
        lblTagihanCaption.setForeground(POSTheme.TEXT_MUTED);
        JLabel lblTagihanValue = new JLabel(AppConfig.formatRupiah(totalTagihan));
        lblTagihanValue.setFont(POSTheme.fontTitle(24));
        lblTagihanValue.setForeground(POSTheme.GREEN_PRIMARY);
        pnlTagihan.add(lblTagihanCaption, BorderLayout.WEST);
        pnlTagihan.add(lblTagihanValue, BorderLayout.EAST);

        // Method selector (TUNAI | QRIS | DEBIT)
        JPanel pnlMethods = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlMethods.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        btnTunai = createMethodBtn("TUNAI", true);
        btnQris = createMethodBtn("QRIS", false);
        btnDebit = createMethodBtn("DEBIT", false);
        bg.add(btnTunai);
        bg.add(btnQris);
        bg.add(btnDebit);
        pnlMethods.add(btnTunai);
        pnlMethods.add(btnQris);
        pnlMethods.add(btnDebit);

        btnTunai.addActionListener(e -> switchMethod(Order.METODE_TUNAI));
        btnQris.addActionListener(e -> switchMethod(Order.METODE_QRIS));
        btnDebit.addActionListener(e -> switchMethod(Order.METODE_DEBIT));

        pnlTop.add(lblTitle, BorderLayout.NORTH);
        pnlTop.add(pnlTagihan, BorderLayout.CENTER);
        pnlTop.add(pnlMethods, BorderLayout.SOUTH);
        root.add(pnlTop, BorderLayout.NORTH);

        // Center: Switchable cash numpad vs non-cash confirmation
        methodCardLayout = new CardLayout();
        pnlMethodCards = new JPanel(methodCardLayout);
        pnlMethodCards.setOpaque(false);

        pnlCashSection = buildCashPanel();
        pnlNonCashSection = buildNonCashPanel();

        pnlMethodCards.add(pnlCashSection, "CASH");
        pnlMethodCards.add(pnlNonCashSection, "NON_CASH");
        root.add(pnlMethodCards, BorderLayout.CENTER);

        // Bottom: Action buttons
        JPanel pnlFooter = new JPanel(new BorderLayout(10, 0));
        pnlFooter.setOpaque(false);

        JButton btnCancel = new JButton("Batal");
        btnCancel.setPreferredSize(new Dimension(100, 48));
        btnCancel.setFont(POSTheme.fontBold(13));
        btnCancel.putClientProperty(FlatClientProperties.STYLE, "background:#F1F3EF; foreground:#2D2424; borderWidth:0; arc:12");
        btnCancel.addActionListener(e -> dispose());

        btnConfirm = new JButton("Selesaikan Pembayaran");
        btnConfirm.setPreferredSize(new Dimension(260, 48));
        btnConfirm.setFont(POSTheme.fontBold(15));
        btnConfirm.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConfirm.addActionListener(e -> {
            success = true;
            dispose();
        });

        pnlFooter.add(btnCancel, BorderLayout.WEST);
        pnlFooter.add(btnConfirm, BorderLayout.CENTER);
        root.add(pnlFooter, BorderLayout.SOUTH);

        setContentPane(root);
        switchMethod(Order.METODE_TUNAI);
        pack();
        setLocationRelativeTo(owner);
    }

    private JToggleButton createMethodBtn(String label, boolean selected) {
        JToggleButton btn = new JToggleButton(label, selected);
        btn.setFont(POSTheme.fontBold(13));
        btn.setPreferredSize(new Dimension(110, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel buildCashPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        // Display uang diterima & kembalian
        JPanel pnlScreen = new JPanel(new BorderLayout());
        pnlScreen.setBackground(new Color(248, 249, 247));
        pnlScreen.putClientProperty(FlatClientProperties.STYLE, "arc:14; border:1,1,1,1,#E0E4DD");

        JPanel pnlScreenInner = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlScreenInner.setOpaque(false);
        pnlScreenInner.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        lblDisplay = new JLabel("Rp 0", SwingConstants.RIGHT);
        lblDisplay.setFont(POSTheme.fontTitle(26));
        lblDisplay.setForeground(POSTheme.ESPRESSO_DARK);

        lblKembali = new JLabel("Masukkan nominal uang tunai", SwingConstants.RIGHT);
        lblKembali.setFont(POSTheme.fontBold(13));
        lblKembali.setForeground(POSTheme.TEXT_MUTED);

        pnlScreenInner.add(lblDisplay);
        pnlScreenInner.add(lblKembali);
        pnlScreen.add(pnlScreenInner, BorderLayout.CENTER);
        panel.add(pnlScreen, BorderLayout.NORTH);

        // Quick cash row
        JPanel pnlQuick = new JPanel(new GridLayout(1, 3, 8, 0));
        pnlQuick.setOpaque(false);
        JButton btnExact = createQuickCashBtn("Uang Pas", totalTagihan);
        JButton btn50k = createQuickCashBtn("Rp 50.000", 50000);
        JButton btn100k = createQuickCashBtn("Rp 100.000", 100000);
        pnlQuick.add(btnExact);
        pnlQuick.add(btn50k);
        pnlQuick.add(btn100k);

        // Numpad grid
        JPanel pnlNumpad = new JPanel(new GridLayout(4, 3, 8, 8));
        pnlNumpad.setOpaque(false);
        String[] keys = {"7", "8", "9", "4", "5", "6", "1", "2", "3", "C", "0", "000"};
        for (String k : keys) {
            JButton btn = new JButton(k);
            btn.setPreferredSize(new Dimension(90, 48));
            btn.setFont(POSTheme.fontBold(18));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            if ("C".equals(k)) {
                btn.putClientProperty(FlatClientProperties.STYLE, "background:#FCEDEE; foreground:#B92D37; borderWidth:0; arc:12");
            } else {
                btn.putClientProperty(FlatClientProperties.STYLE, "background:#F4F5F2; foreground:#2D2424; borderWidth:0; arc:12");
            }
            btn.addActionListener(e -> handleNumpad(k));
            pnlNumpad.add(btn);
        }

        JPanel pnlMid = new JPanel(new BorderLayout(0, 10));
        pnlMid.setOpaque(false);
        pnlMid.add(pnlQuick, BorderLayout.NORTH);
        pnlMid.add(pnlNumpad, BorderLayout.CENTER);
        panel.add(pnlMid, BorderLayout.CENTER);

        return panel;
    }

    private JButton createQuickCashBtn(String label, int amount) {
        JButton btn = new JButton(label);
        btn.setFont(POSTheme.fontBold(12));
        btn.setPreferredSize(new Dimension(0, 34));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "background:#EBF3ED; foreground:#135428; borderWidth:0; arc:10");
        btn.addActionListener(e -> {
            inputStr = String.valueOf(amount);
            updateCashDisplay();
        });
        return btn;
    }

    private JPanel buildNonCashPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(POSTheme.TEAL_SOFT);
        panel.putClientProperty(FlatClientProperties.STYLE, "arc:16");
        panel.setBorder(BorderFactory.createEmptyBorder(28, 20, 28, 20));

        lblNonCashInfo = new JLabel("", SwingConstants.CENTER);
        lblNonCashInfo.setFont(POSTheme.fontRegular(14));
        lblNonCashInfo.setForeground(POSTheme.SLATE_TEAL);
        panel.add(lblNonCashInfo);
        return panel;
    }

    private void switchMethod(String method) {
        this.selectedMethod = method;
        updateMethodButtonStyles();

        if (Order.METODE_TUNAI.equals(method)) {
            methodCardLayout.show(pnlMethodCards, "CASH");
            updateCashDisplay();
        } else {
            methodCardLayout.show(pnlMethodCards, "NON_CASH");
            uangBayar = totalTagihan;
            String title = Order.METODE_QRIS.equals(method) ? "Pembayaran QRIS" : "Kartu Debit / EDC";
            lblNonCashInfo.setText("<html><center><b style='font-size:15px'>" + title + "</b><br><br>"
                    + "Pastikan pelanggan telah menyelesaikan pembayaran sebesar<br><b>"
                    + AppConfig.formatRupiah(totalTagihan) + "</b> pada mesin EDC / QRIS.<br>"
                    + "(Uang kembalian otomatis Rp 0)</center></html>");
            setConfirmEnabled(true);
        }
    }

    private void updateMethodButtonStyles() {
        JToggleButton[] btns = {btnTunai, btnQris, btnDebit};
        for (JToggleButton b : btns) {
            if (b.isSelected()) {
                b.putClientProperty(FlatClientProperties.STYLE,
                        "background:#135428; foreground:#FFFFFF; hoverBackground:#1D6A36; pressedBackground:#0E401E; borderWidth:0; arc:10");
            } else {
                b.putClientProperty(FlatClientProperties.STYLE,
                        "background:#F4F5F2; foreground:#2D2424; hoverBackground:#EBF3ED; hoverForeground:#135428; borderWidth:0; arc:10");
            }
        }
    }

    private void handleNumpad(String key) {
        if ("C".equals(key)) {
            inputStr = "";
        } else if (inputStr.length() < 9) {
            if (inputStr.isEmpty() && ("0".equals(key) || "000".equals(key))) return;
            inputStr += key;
        }
        updateCashDisplay();
    }

    private void updateCashDisplay() {
        if (inputStr.isEmpty()) {
            uangBayar = 0;
            lblDisplay.setText("Rp 0");
            lblKembali.setText("Masukkan nominal uang tunai");
            lblKembali.setForeground(POSTheme.TEXT_MUTED);
            setConfirmEnabled(false);
            return;
        }

        uangBayar = Integer.parseInt(inputStr);
        lblDisplay.setText(AppConfig.formatRupiah(uangBayar));
        int diff = uangBayar - totalTagihan;
        if (diff >= 0) {
            lblKembali.setText("Kembalian: " + AppConfig.formatRupiah(diff));
            lblKembali.setForeground(POSTheme.GREEN_PRIMARY);
            setConfirmEnabled(true);
        } else {
            lblKembali.setText("Kurang: " + AppConfig.formatRupiah(Math.abs(diff)));
            lblKembali.setForeground(POSTheme.DANGER);
            setConfirmEnabled(false);
        }
    }

    private void setConfirmEnabled(boolean enabled) {
        btnConfirm.setEnabled(enabled);
        if (enabled) {
            btnConfirm.putClientProperty(FlatClientProperties.STYLE, "background:#135428; foreground:#FFFFFF; hoverBackground:#1D6A36; pressedBackground:#0E401E; borderWidth:0; arc:12");
        } else {
            btnConfirm.putClientProperty(FlatClientProperties.STYLE, "background:#E2E5E0; foreground:#8C918C; borderWidth:0; arc:12");
        }
    }

    public boolean isSuccess() { return success; }
    public String getSelectedMethod() { return selectedMethod; }
    public int getUangBayar() { return uangBayar; }
}
