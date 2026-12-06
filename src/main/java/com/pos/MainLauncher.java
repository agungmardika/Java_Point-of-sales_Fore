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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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
 * Launcher utama Fore Coffee Point of Sale Suite.
 * Menyediakan akses cepat ke Self-Order Kiosk, Kasir POS, dan Admin Back-Office.
 */
public class MainLauncher extends JFrame {

    private final JLabel lblDbStatus = new JLabel();

    public MainLauncher() {
        setTitle(AppConfig.BRAND_NAME + " — Point of Sale");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setMinimumSize(new Dimension(860, 520));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(POSTheme.BG_MAIN);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenteredBody(), BorderLayout.CENTER);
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
        hero.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("FORE COFFEE");
        lblBrand.setFont(POSTheme.fontTitle(26));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistem Point of Sale Terpadu — Kiosk, Kasir & Back-Office");
        lblSub.setFont(POSTheme.fontRegular(13));
        lblSub.setForeground(new Color(216, 236, 222));

        titleBox.add(lblBrand);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(lblSub);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBox.setOpaque(false);

        JButton btnDb = new JButton("Pengaturan Database");
        btnDb.setFont(POSTheme.fontSemiBold(12));
        btnDb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDb.putClientProperty(FlatClientProperties.STYLE,
                "background:#FFFFFF; foreground:#291F1E; hoverBackground:#EBF3ED; borderWidth:0; arc:10; margin:8,16,8,16");
        btnDb.addActionListener(e -> {
            new DatabaseSettingsDialog(this, this::refreshDbStatus).setVisible(true);
            refreshDbStatus();
        });
        rightBox.add(btnDb);

        hero.add(titleBox, BorderLayout.CENTER);
        hero.add(rightBox, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildCenteredBody() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(POSTheme.BG_MAIN);
        outer.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel container = new JPanel(new BorderLayout(0, 22));
        container.setOpaque(false);
        container.setPreferredSize(new Dimension(920, 390));
        container.setMaximumSize(new Dimension(1120, 460));

        JPanel cards = new JPanel(new GridLayout(1, 3, 22, 0));
        cards.setOpaque(false);

        cards.add(createRoleCard(
                "PELANGGAN",
                "Self-Order Kiosk",
                "Pemesanan mandiri pelanggan, kustomisasi minuman & pastry, pembuatan kode order, serta pelacakan status pesanan.",
                POSTheme.PALETTE_LEAF,
                "Buka Kiosk",
                () -> KioskApp.launch(false)
        ));

        cards.add(createRoleCard(
                "OPERASIONAL",
                "Kasir POS",
                "Kelola antrean pesanan secara real-time, input pesanan langsung di kasir, proses pembayaran, dan cetak struk.",
                POSTheme.PALETTE_EMERALD,
                "Buka Kasir",
                () -> KasirApp.launch(false)
        ));

        cards.add(createRoleCard(
                "MANAJEMEN",
                "Admin Back-Office",
                "Kelola katalog menu & varian ukuran, atur ketersediaan stok real-time, akun kasir, serta laporan omzet.",
                POSTheme.PALETTE_TEAL,
                "Buka Admin",
                () -> AdminApp.launch(false)
        ));

        container.add(cards, BorderLayout.CENTER);

        RoundedCardPanel suiteBar = new RoundedCardPanel(new BorderLayout(20, 0), 12, null);
        suiteBar.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel barText = new JPanel();
        barText.setOpaque(false);
        barText.setLayout(new BoxLayout(barText, BoxLayout.Y_AXIS));

        JLabel barTitle = new JLabel("Jalankan Seluruh Modul Sekaligus");
        barTitle.setFont(POSTheme.fontBold(14));
        barTitle.setForeground(POSTheme.TEXT_PRIMARY);

        JLabel barDesc = new JLabel("Buka Kiosk, Kasir, dan Admin secara bersamaan dalam satu sesi terintegrasi.");
        barDesc.setFont(POSTheme.fontRegular(12));
        barDesc.setForeground(POSTheme.TEXT_SECONDARY);

        barText.add(barTitle);
        barText.add(Box.createVerticalStrut(3));
        barText.add(barDesc);

        JButton btnAll = POSTheme.createPrimaryButton("Buka Semua Modul");
        btnAll.setPreferredSize(new Dimension(180, 40));
        btnAll.addActionListener(e -> {
            KioskApp.launch(false);
            KasirApp.launch(false);
            AdminApp.launch(false);
        });

        suiteBar.add(barText, BorderLayout.CENTER);
        suiteBar.add(btnAll, BorderLayout.EAST);
        container.add(suiteBar, BorderLayout.SOUTH);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        outer.add(container, gbc);
        return outer;
    }

    private JPanel createRoleCard(String badge, String title, String description,
                                  Color accent, String btnLabel, Runnable onOpen) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 16), 14, accent);
        card.setBorder(BorderFactory.createEmptyBorder(24, 22, 22, 22));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lblBadge = new JLabel(badge);
        lblBadge.setFont(POSTheme.fontBold(11));
        lblBadge.setForeground(accent);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(POSTheme.fontTitle(20));
        lblTitle.setForeground(POSTheme.TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html><body style='width:215px; line-height:1.5;'>" + description + "</body></html>");
        lblDesc.setFont(POSTheme.fontRegular(13));
        lblDesc.setForeground(POSTheme.TEXT_SECONDARY);

        top.add(lblBadge);
        top.add(Box.createVerticalStrut(6));
        top.add(lblTitle);
        top.add(Box.createVerticalStrut(12));
        top.add(lblDesc);

        JButton btn = new JButton(btnLabel);
        btn.setFont(POSTheme.fontBold(13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(accent);
        btn.setPreferredSize(new Dimension(0, 42));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> onOpen.run());

        card.add(top, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, POSTheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 36, 12, 36)
        ));

        lblDbStatus.setFont(POSTheme.fontSemiBold(12));
        JLabel lblBrandFoot = new JLabel(AppConfig.BRAND_NAME + " • " + AppConfig.BRAND_TAGLINE);
        lblBrandFoot.setFont(POSTheme.fontRegular(12));
        lblBrandFoot.setForeground(POSTheme.TEXT_SECONDARY);

        footer.add(lblDbStatus, BorderLayout.WEST);
        footer.add(lblBrandFoot, BorderLayout.EAST);
        return footer;
    }

    private void refreshDbStatus() {
        boolean mysql = DatabaseConfig.isUsingMySql();
        lblDbStatus.setText(mysql ? "\u25CF Terhubung ke MySQL" : "\u25CF Penyimpanan Lokal Aktif");
        lblDbStatus.setForeground(mysql ? POSTheme.PALETTE_LEAF : POSTheme.PALETTE_TEAL);
    }

    public static void main(String[] args) {
        POSTheme.setup();
        LocalDataStore.getInstance();
        SwingUtilities.invokeLater(() -> new MainLauncher().setVisible(true));
    }
}
