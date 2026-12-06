package com.pos;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.admin.AdminApp;
import com.pos.admin.view.DatabaseSettingsDialog;
import com.pos.core.config.AppConfig;
import com.pos.core.config.DatabaseConfig;
import com.pos.core.dao.LocalDataStore;
import com.pos.kasir.KasirApp;
import com.pos.kiosk.KioskApp;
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
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Launcher Terpadu & Integration Hub untuk 3 Aplikasi Fore Coffee POS:
 *   1. App Pembeli / Self-Order Kiosk (Jobdesk Habi)
 *   2. App Kasir / POS (Jobdesk Haikal)
 *   3. App Admin / Back-Office (Jobdesk Giffa)
 * Menggunakan satu core DAO (Jobdesk Elfandy) & satu tema FlatLaf + Output (Jobdesk Agung).
 */
public class MainLauncher extends JFrame {

    private final JLabel lblDbStatus = new JLabel();

    public MainLauncher() {
        setTitle(AppConfig.BRAND_NAME + " — Unified POS Suite (3 Role)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 560);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(POSTheme.BG_MAIN);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        refreshDbStatus();
    }

    private JPanel buildHeader() {
        JPanel hero = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, POSTheme.PALETTE_ESPRESSO, getWidth(), getHeight(), POSTheme.PALETTE_EMERALD));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        hero.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("FORE COFFEE — UNIFIED POS SUITE");
        lblBrand.setFont(POSTheme.fontTitle(24));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Integrasi 3 Aplikasi (Kiosk • Kasir • Admin) dalam Satu Core Database db_pos_app");
        lblSub.setFont(POSTheme.fontRegular(13));
        lblSub.setForeground(new Color(216, 236, 222));

        titleBox.add(lblBrand);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblSub);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBox.setOpaque(false);

        JButton btnDb = new JButton("Pengaturan Database");
        btnDb.setFont(POSTheme.fontBold(12));
        btnDb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDb.putClientProperty(FlatClientProperties.STYLE,
                "background:#FFFFFF; foreground:#291F1E; hoverBackground:#EBF3ED; borderWidth:0; arc:10; margin:8,14,8,14");
        btnDb.addActionListener(e -> {
            new DatabaseSettingsDialog(this, this::refreshDbStatus).setVisible(true);
            refreshDbStatus();
        });
        rightBox.add(btnDb);

        hero.add(titleBox, BorderLayout.CENTER);
        hero.add(rightBox, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 28));

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);

        cards.add(createRoleCard(
                "APP PEMBELI (KIOSK)",
                "Self-Order Kiosk",
                "Katalog menu real-time, status stok habis, kustomisasi pesanan, checkout kode order UNPAID, dan pelacakan status.",
                "Jobdesk: Habi",
                POSTheme.PALETTE_LEAF,
                "Buka App Kiosk",
                () -> KioskApp.launch(false)
        ));

        cards.add(createRoleCard(
                "APP KASIR (POS)",
                "Point of Sale Kasir",
                "Login kasir, antrean order auto-refresh dari Kiosk, input order manual, pembayaran Tunai/QRIS/Debit, dan cetak struk.",
                "Jobdesk: Haikal • Login: haikal / kasir123",
                POSTheme.PALETTE_EMERALD,
                "Buka App Kasir",
                () -> KasirApp.launch(false)
        ));

        cards.add(createRoleCard(
                "APP ADMIN (BACK-OFFICE)",
                "Manajemen & Laporan",
                "Login admin, CRUD menu/kategori/varian & foto, toggle stok real-time, kelola akun kasir, dashboard omzet & export CSV/PDF.",
                "Jobdesk: Giffa • Login: admin / admin123",
                POSTheme.PALETTE_TEAL,
                "Buka App Admin",
                () -> AdminApp.launch(false)
        ));

        body.add(cards, BorderLayout.CENTER);

        RoundedCardPanel qaBar = new RoundedCardPanel(new BorderLayout(16, 0), 14, null);
        qaBar.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel qaText = new JPanel();
        qaText.setOpaque(false);
        qaText.setLayout(new BoxLayout(qaText, BoxLayout.Y_AXIS));

        JLabel qaTitle = new JLabel("Mode Uji Integrasi 3 Aplikasi (QA — Agung)");
        qaTitle.setFont(POSTheme.fontBold(14));
        qaTitle.setForeground(POSTheme.TEXT_PRIMARY);

        JLabel qaDesc = new JLabel("Buka Kiosk, Kasir, dan Admin secara bersamaan untuk menguji alur Checkout Kiosk → Bayar di Kasir → Laporan Omzet Admin.");
        qaDesc.setFont(POSTheme.fontRegular(12));
        qaDesc.setForeground(POSTheme.TEXT_SECONDARY);

        qaText.add(qaTitle);
        qaText.add(Box.createVerticalStrut(2));
        qaText.add(qaDesc);

        JButton btnAll = POSTheme.createPrimaryButton("Buka Semua 3 App");
        btnAll.setPreferredSize(new Dimension(175, 40));
        btnAll.addActionListener(e -> {
            KioskApp.launch(false);
            KasirApp.launch(false);
            AdminApp.launch(false);
        });

        qaBar.add(qaText, BorderLayout.CENTER);
        qaBar.add(btnAll, BorderLayout.EAST);
        body.add(qaBar, BorderLayout.SOUTH);

        return body;
    }

    private JPanel createRoleCard(String badge, String title, String description, String meta,
                                  Color accent, String btnLabel, Runnable onOpen) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 12), 16, accent);
        card.setBorder(BorderFactory.createEmptyBorder(20, 18, 18, 18));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lblBadge = new JLabel(badge);
        lblBadge.setFont(POSTheme.fontBold(10));
        lblBadge.setForeground(accent);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(POSTheme.fontTitle(18));
        lblTitle.setForeground(POSTheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html><body style='width:210px; line-height:1.45;'>" + description + "</body></html>");
        lblDesc.setFont(POSTheme.fontRegular(12));
        lblDesc.setForeground(POSTheme.TEXT_SECONDARY);

        top.add(lblBadge);
        top.add(Box.createVerticalStrut(4));
        top.add(lblTitle);
        top.add(Box.createVerticalStrut(10));
        top.add(lblDesc);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        JLabel lblMeta = new JLabel("<html><body style='width:210px;'>" + meta + "</body></html>");
        lblMeta.setFont(POSTheme.fontBold(11));
        lblMeta.setForeground(POSTheme.PALETTE_OLIVE);

        JButton btn = new JButton(btnLabel);
        btn.setFont(POSTheme.fontBold(13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(accent);
        btn.setPreferredSize(new Dimension(0, 40));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> onOpen.run());

        bottom.add(lblMeta, BorderLayout.NORTH);
        bottom.add(btn, BorderLayout.SOUTH);

        card.add(top, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, POSTheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 28, 10, 28)
        ));

        lblDbStatus.setFont(POSTheme.fontBold(12));
        JLabel lblVer = new JLabel(AppConfig.APP_VERSION);
        lblVer.setFont(POSTheme.fontRegular(11));
        lblVer.setForeground(POSTheme.TEXT_SECONDARY);

        footer.add(lblDbStatus, BorderLayout.WEST);
        footer.add(lblVer, BorderLayout.EAST);
        return footer;
    }

    private void refreshDbStatus() {
        boolean mysql = DatabaseConfig.isUsingMySql();
        lblDbStatus.setText((mysql ? "● MySQL Aktif: " : "● Mode Lokal: ") + DatabaseConfig.getLastStatusMessage());
        lblDbStatus.setForeground(mysql ? POSTheme.PALETTE_LEAF : POSTheme.AMBER_WARM);
    }

    public static void main(String[] args) {
        POSTheme.setup();
        LocalDataStore.getInstance();
        SwingUtilities.invokeLater(() -> new MainLauncher().setVisible(true));
    }
}
