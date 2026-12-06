package com.pos.admin.view;

import com.pos.core.config.AppConfig;
import com.pos.core.config.DatabaseConfig;
import com.pos.core.dao.UserDAO;
import com.pos.core.dao.UserDAO.AuthResult;
import com.pos.ui.components.RoundedCardPanel;
import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Halaman Login khusus Aplikasi Admin (Back-Office) — Jobdesk Giffa.
 * Menggunakan palet warna standar kelompok (#291F1E, #0D455C, #135621, #2F7020, #30561D).
 */
public class AdminLoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");
    private final JLabel lblDbBadge = new JLabel();
    private final boolean exitOnClose;
    private char defaultEchoChar;

    public AdminLoginFrame() {
        this(true);
    }

    public AdminLoginFrame(boolean exitOnClose) {
        this.exitOnClose = exitOnClose;
        setTitle(AppConfig.BRAND_NAME + " — Admin Back-Office");
        setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(860, 540));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildLeftBrandHero());
        root.add(buildRightLoginForm());
        setContentPane(root);

        refreshDbStatusBadge();
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private JPanel buildLeftBrandHero() {
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, POSTheme.PALETTE_ESPRESSO,
                        getWidth(), getHeight(), POSTheme.PALETTE_TEAL);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(47, 112, 32, 48));
                g2.fillOval(getWidth() - 180, -60, 260, 260);
                g2.setColor(new Color(48, 86, 29, 52));
                g2.fillOval(-80, getHeight() - 190, 250, 250);
                g2.dispose();
            }
        };
        hero.setBorder(BorderFactory.createEmptyBorder(44, 42, 36, 42));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel rolePill = new JLabel("  ADMIN BACK-OFFICE  ");
        rolePill.setOpaque(true);
        rolePill.setBackground(POSTheme.PALETTE_EMERALD);
        rolePill.setForeground(Color.WHITE);
        rolePill.setFont(POSTheme.fontBold(11));
        rolePill.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel brandTitle = new JLabel(AppConfig.BRAND_NAME);
        brandTitle.setFont(POSTheme.fontBold(32));
        brandTitle.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("<html>Manajemen terpusat untuk katalog menu, kontrol stok real-time,<br>"
                + "pengelolaan kasir, serta analitik omzet harian.</html>");
        subtitle.setFont(POSTheme.fontRegular(14));
        subtitle.setForeground(new Color(220, 232, 224));

        content.add(rolePill);
        content.add(Box.createVerticalStrut(20));
        content.add(brandTitle);
        content.add(Box.createVerticalStrut(12));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(32));

        content.add(createFeatureBullet("Kelola Menu, Kategori & Varian Ukuran"));
        content.add(Box.createVerticalStrut(10));
        content.add(createFeatureBullet("Kontrol Stok & Ketersediaan Real-Time"));
        content.add(Box.createVerticalStrut(10));
        content.add(createFeatureBullet("Manajemen Akun & Akses Kasir"));
        content.add(Box.createVerticalStrut(10));
        content.add(createFeatureBullet("Dashboard Omzet & Ekspor Laporan CSV / PDF"));

        JPanel bottomInfo = new JPanel(new BorderLayout(0, 10));
        bottomInfo.setOpaque(false);

        lblDbBadge.setFont(POSTheme.fontSemiBold(12));

        JButton btnConfigDb = new JButton("Pengaturan Database");
        btnConfigDb.setFont(POSTheme.fontSemiBold(12));
        btnConfigDb.setForeground(Color.WHITE);
        btnConfigDb.setBackground(POSTheme.PALETTE_OLIVE);
        btnConfigDb.setFocusPainted(false);
        btnConfigDb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConfigDb.addActionListener(e -> {
            DatabaseSettingsDialog dlg = new DatabaseSettingsDialog(this, this::refreshDbStatusBadge);
            dlg.setVisible(true);
        });

        JPanel dbRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dbRow.setOpaque(false);
        dbRow.add(btnConfigDb);

        bottomInfo.add(lblDbBadge, BorderLayout.NORTH);
        bottomInfo.add(dbRow, BorderLayout.SOUTH);

        hero.add(content, BorderLayout.NORTH);
        hero.add(bottomInfo, BorderLayout.SOUTH);
        return hero;
    }

    private JLabel createFeatureBullet(String text) {
        JLabel lbl = new JLabel("\u2713  " + text);
        lbl.setFont(POSTheme.fontSemiBold(13));
        lbl.setForeground(new Color(240, 248, 241));
        return lbl;
    }

    private JPanel buildRightLoginForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(POSTheme.BG_APP);
        wrapper.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(), 16, POSTheme.PALETTE_EMERALD);
        card.setBorder(BorderFactory.createEmptyBorder(34, 34, 32, 34));
        card.setPreferredSize(new Dimension(400, 410));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Masuk ke Admin");
        welcome.setFont(POSTheme.fontBold(24));
        welcome.setForeground(POSTheme.TEXT_PRIMARY);
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Masukkan akun administrator Anda untuk melanjutkan");
        hint.setFont(POSTheme.fontRegular(13));
        hint.setForeground(POSTheme.TEXT_SECONDARY);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(POSTheme.fontSemiBold(13));
        lblUser.setForeground(POSTheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(LEFT_ALIGNMENT);

        POSTheme.styleTextField(txtUsername, "Masukkan username");
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(POSTheme.fontSemiBold(13));
        lblPass.setForeground(POSTheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(LEFT_ALIGNMENT);

        txtPassword.setFont(POSTheme.fontRegular(13));
        txtPassword.putClientProperty("JTextField.placeholderText", "Masukkan password");
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);
        defaultEchoChar = txtPassword.getEchoChar();

        JCheckBox chkShowPass = new JCheckBox("Tampilkan password");
        chkShowPass.setOpaque(false);
        chkShowPass.setFont(POSTheme.fontRegular(12));
        chkShowPass.setForeground(POSTheme.TEXT_SECONDARY);
        chkShowPass.setAlignmentX(LEFT_ALIGNMENT);
        chkShowPass.addActionListener(e ->
                txtPassword.setEchoChar(chkShowPass.isSelected() ? (char) 0 : defaultEchoChar));

        lblError.setFont(POSTheme.fontSemiBold(12));
        lblError.setForeground(POSTheme.DANGER);
        lblError.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnLogin = POSTheme.createPrimaryButton("Masuk");
        btnLogin.setFont(POSTheme.fontBold(14));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> attemptLogin());

        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> attemptLogin());

        box.add(welcome);
        box.add(Box.createVerticalStrut(4));
        box.add(hint);
        box.add(Box.createVerticalStrut(24));
        box.add(lblUser);
        box.add(Box.createVerticalStrut(6));
        box.add(txtUsername);
        box.add(Box.createVerticalStrut(16));
        box.add(lblPass);
        box.add(Box.createVerticalStrut(6));
        box.add(txtPassword);
        box.add(Box.createVerticalStrut(10));
        box.add(chkShowPass);
        box.add(Box.createVerticalStrut(10));
        box.add(lblError);
        box.add(Box.createVerticalStrut(12));
        box.add(btnLogin);

        card.add(box, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        wrapper.add(card, gbc);
        return wrapper;
    }

    private void attemptLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        AuthResult result = userDAO.authenticateAdmin(username, password);
        if (!result.isSuccess()) {
            lblError.setText("<html>" + result.getMessage() + "</html>");
            return;
        }

        lblError.setText(" ");
        AdminMainFrame mainFrame = new AdminMainFrame(result.getUser(), exitOnClose);
        mainFrame.setVisible(true);
        dispose();
    }

    private void refreshDbStatusBadge() {
        if (DatabaseConfig.isUsingMySql()) {
            lblDbBadge.setText("\u25CF Terhubung ke MySQL");
            lblDbBadge.setForeground(new Color(167, 243, 208));
        } else {
            lblDbBadge.setText("\u25CF Penyimpanan Lokal Aktif");
            lblDbBadge.setForeground(new Color(253, 224, 71));
        }
    }
}
