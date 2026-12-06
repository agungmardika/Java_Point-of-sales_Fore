package com.pos.kasir.view.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.User;
import com.pos.kasir.service.KasirService;
import com.pos.ui.theme.POSTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Layar Login Kasir (Role KASIR pada tabel USERS) dengan kartu modern & padding rapi.
 */
public class LoginPanel extends JPanel {
    private final JPanel pnlBrand;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JLabel lblError;

    public LoginPanel(Consumer<User> onLoginSuccess) {
        setLayout(new GridBagLayout());
        setBackground(POSTheme.BG_MAIN);

        // === KIRI: BRAND SHOWCASE FORE COFFEE (Minimalis seragam dengan AdminLoginFrame) ===
        pnlBrand = new JPanel(new BorderLayout());
        pnlBrand.setBackground(POSTheme.PRIMARY);
        pnlBrand.setBorder(BorderFactory.createEmptyBorder(44, 48, 44, 48));

        JPanel pnlBrandTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlBrandTop.setOpaque(false);
        JLabel lblModuleBadge = new JLabel("KASIR POS");
        lblModuleBadge.setFont(POSTheme.fontBold(11));
        lblModuleBadge.setForeground(new Color(230, 245, 234));
        lblModuleBadge.setOpaque(true);
        lblModuleBadge.setBackground(new Color(255, 255, 255, 28));
        lblModuleBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblModuleBadge.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        pnlBrandTop.add(lblModuleBadge);
        pnlBrand.add(pnlBrandTop, BorderLayout.NORTH);

        JPanel pnlBrandCenter = new JPanel();
        pnlBrandCenter.setOpaque(false);
        pnlBrandCenter.setLayout(new BoxLayout(pnlBrandCenter, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("FORE COFFEE");
        lblBrand.setFont(POSTheme.fontTitle(38));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubBrand = new JLabel("Grind The Essentials.");
        lblSubBrand.setFont(POSTheme.fontBold(17));
        lblSubBrand.setForeground(new Color(186, 224, 196));
        lblSubBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTagline = new JLabel("<html><body style='width:310px; line-height:1.45;'>Kelola transaksi kasir, pantau antrean pesanan via app secara real-time, dan proses pembayaran dengan cepat.</body></html>");
        lblTagline.setFont(POSTheme.fontRegular(14));
        lblTagline.setForeground(new Color(228, 239, 231));
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlBrandCenter.add(Box.createVerticalGlue());
        pnlBrandCenter.add(lblBrand);
        pnlBrandCenter.add(Box.createRigidArea(new Dimension(0, 6)));
        pnlBrandCenter.add(lblSubBrand);
        pnlBrandCenter.add(Box.createRigidArea(new Dimension(0, 16)));
        pnlBrandCenter.add(lblTagline);
        pnlBrandCenter.add(Box.createVerticalGlue());
        pnlBrand.add(pnlBrandCenter, BorderLayout.CENTER);

        JPanel pnlBrandFooter = new JPanel(new GridLayout(3, 1, 0, 8));
        pnlBrandFooter.setOpaque(false);
        pnlBrandFooter.add(createFeatureLine("Input Order & Kustomisasi Varian (S / R / L)"));
        pnlBrandFooter.add(createFeatureLine("Antrean Pesanan Auto-Refresh & Update Status"));
        pnlBrandFooter.add(createFeatureLine("Pembayaran Tunai, QRIS, Debit & Cetak Struk"));
        pnlBrand.add(pnlBrandFooter, BorderLayout.SOUTH);

        // === KANAN: FORM LOGIN MODERN ===
        JPanel pnlRight = new JPanel(new GridBagLayout());
        pnlRight.setBackground(POSTheme.BG_MAIN);
        pnlRight.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        // Kartu datar minimalis seragam dengan AdminLoginFrame
        JPanel cardOuter = new com.pos.ui.components.RoundedCardPanel(new BorderLayout(), 14, null);
        cardOuter.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        int row = 0;

        // Pill badge
        JPanel pnlPillWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlPillWrap.setOpaque(false);
        JLabel lblShiftPill = new JLabel("SHIFT KASIR");
        lblShiftPill.setFont(POSTheme.fontBold(10));
        lblShiftPill.setForeground(POSTheme.GREEN_PRIMARY);
        lblShiftPill.setOpaque(true);
        lblShiftPill.setBackground(POSTheme.GREEN_SOFT);
        lblShiftPill.setBorder(BorderFactory.createEmptyBorder(5, 11, 5, 11));
        pnlPillWrap.add(lblShiftPill);

        c.gridy = row++;
        c.insets = new Insets(0, 0, 14, 0);
        form.add(pnlPillWrap, c);

        // Title & Subtitle
        JLabel lblWelcome = new JLabel("Masuk ke Kasir POS");
        lblWelcome.setFont(POSTheme.fontTitle(24));
        lblWelcome.setForeground(POSTheme.ESPRESSO_DARK);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(lblWelcome, c);

        JLabel lblSub = new JLabel("Masuk menggunakan akun kasir Anda untuk memulai shift");
        lblSub.setFont(POSTheme.fontRegular(13));
        lblSub.setForeground(POSTheme.TEXT_MUTED);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 24, 0);
        form.add(lblSub, c);

        // Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(POSTheme.fontBold(12));
        lblUser.setForeground(POSTheme.ESPRESSO_DARK);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 6, 0);
        form.add(lblUser, c);

        txtUsername = new JTextField();
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan username");
        txtUsername.putClientProperty(FlatClientProperties.STYLE,
                "arc:10; margin:8,14,8,14; background:#FAFBF9; borderColor:#DCE0D9; focusedBorderColor:#135621");
        txtUsername.setPreferredSize(new Dimension(340, 44));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 16, 0);
        form.add(txtUsername, c);

        // Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(POSTheme.fontBold(12));
        lblPass.setForeground(POSTheme.ESPRESSO_DARK);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 6, 0);
        form.add(lblPass, c);

        txtPassword = new JPasswordField();
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
                "showRevealButton:true; arc:10; margin:8,14,8,14; background:#FAFBF9; borderColor:#DCE0D9; focusedBorderColor:#135621");
        txtPassword.setPreferredSize(new Dimension(340, 44));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 8, 0);
        form.add(txtPassword, c);

        // Inline Error Alert
        lblError = new JLabel(" ");
        lblError.setFont(POSTheme.fontBold(11));
        lblError.setForeground(POSTheme.DANGER);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 14, 0);
        form.add(lblError, c);

        // Login Button
        JButton btnLogin = new JButton("Masuk");
        btnLogin.setFont(POSTheme.fontBold(14));
        btnLogin.setPreferredSize(new Dimension(340, 46));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.putClientProperty(FlatClientProperties.STYLE,
                "background:#135621; foreground:#FFFFFF; hoverBackground:#1B6B2C; pressedBackground:#0F451A; borderWidth:0; arc:10");
        c.gridy = row;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(btnLogin, c);

        cardOuter.add(form, BorderLayout.CENTER);
        pnlRight.add(cardOuter);

        Runnable doLogin = () -> {
            String u = txtUsername.getText();
            String p = new String(txtPassword.getPassword());
            com.pos.core.dao.UserDAO.AuthResult result = KasirService.getInstance().authenticateKasir(u, p);
            if (result.isSuccess()) {
                lblError.setText(" ");
                txtUsername.putClientProperty(FlatClientProperties.OUTLINE, null);
                txtPassword.putClientProperty(FlatClientProperties.OUTLINE, null);
                onLoginSuccess.accept(result.getUser());
            } else {
                lblError.setText(result.getMessage());
                txtUsername.putClientProperty(FlatClientProperties.OUTLINE, "error");
                txtPassword.putClientProperty(FlatClientProperties.OUTLINE, "error");
            }
        };

        btnLogin.addActionListener(e -> doLogin.run());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> doLogin.run());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.44;
        add(pnlBrand, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.56;
        add(pnlRight, gbc);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean showBrand = getWidth() >= 840;
                if (pnlBrand.isVisible() != showBrand) {
                    pnlBrand.setVisible(showBrand);
                    revalidate();
                    repaint();
                }
            }
        });
    }

    private JLabel createFeatureLine(String text) {
        JLabel lbl = new JLabel("✓  " + text);
        lbl.setFont(POSTheme.fontRegular(12));
        lbl.setForeground(new Color(214, 232, 220));
        return lbl;
    }
}
