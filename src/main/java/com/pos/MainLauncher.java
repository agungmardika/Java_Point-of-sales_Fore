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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Launcher utama Fore Coffee Point of Sale Suite.
 * Menggunakan desain FlatLaf terang minimalis yang seragam dengan Kiosk, Kasir, dan Admin.
 */
public class MainLauncher extends JFrame {

    private final JLabel lblDbStatus = new JLabel();

    public MainLauncher() {
        setTitle(AppConfig.BRAND_NAME + " — Point of Sale");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 580);
        setMinimumSize(new Dimension(840, 500));
        setLocationRelativeTo(null);

        try {
            File iconFile = new File(AppConfig.BRAND_ASSET_DIR + "/fore_mark.png");
            if (iconFile.exists()) {
                setIconImage(ImageIO.read(iconFile));
            }
        } catch (Exception ignored) {
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(POSTheme.BG_MAIN);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        refreshDbStatus();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, POSTheme.PRIMARY),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, POSTheme.BORDER_COLOR),
                        BorderFactory.createEmptyBorder(14, 32, 14, 32)
                )
        ));

        JPanel brandLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandLeft.setOpaque(false);

        JLabel logoIcon = loadBrandMark(34);
        if (logoIcon != null) {
            brandLeft.add(logoIcon);
        }

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("FORE COFFEE");
        lblBrand.setFont(POSTheme.fontTitle(18));
        lblBrand.setForeground(POSTheme.TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Point of Sale Suite");
        lblSub.setFont(POSTheme.fontRegular(12));
        lblSub.setForeground(POSTheme.TEXT_SECONDARY);

        titleStack.add(lblBrand);
        titleStack.add(lblSub);
        brandLeft.add(titleStack);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        JButton btnDb = POSTheme.createSecondaryButton("Pengaturan Database");
        btnDb.setFont(POSTheme.fontSemiBold(12));
        btnDb.addActionListener(e -> {
            new DatabaseSettingsDialog(this, this::refreshDbStatus).setVisible(true);
            refreshDbStatus();
        });

        JButton btnOpenAll = POSTheme.createPrimaryButton("Buka Semua Modul");
        btnOpenAll.setFont(POSTheme.fontBold(12));
        btnOpenAll.addActionListener(e -> {
            KioskApp.launch(false);
            KasirApp.launch(false);
            AdminApp.launch(false);
        });

        rightActions.add(btnDb);
        rightActions.add(btnOpenAll);

        header.add(brandLeft, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(POSTheme.BG_MAIN);
        outer.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);
        content.setPreferredSize(new Dimension(900, 360));
        content.setMaximumSize(new Dimension(1080, 420));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel lblHeading = new JLabel("Pilih Modul Aplikasi");
        lblHeading.setFont(POSTheme.fontTitle(22));
        lblHeading.setForeground(POSTheme.TEXT_PRIMARY);
        lblHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("Buka salah satu aplikasi secara terpisah atau jalankan seluruh modul bersamaan.");
        lblDesc.setFont(POSTheme.fontRegular(13));
        lblDesc.setForeground(POSTheme.TEXT_SECONDARY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        heading.add(lblHeading);
        heading.add(Box.createVerticalStrut(4));
        heading.add(lblDesc);
        content.add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 0));
        cards.setOpaque(false);

        cards.add(createModuleCard(
                "PELANGGAN",
                "Self-Order Kiosk",
                "Katalog menu, kustomisasi pesanan, pembuatan kode order, dan pelacakan status.",
                POSTheme.PALETTE_LEAF,
                "Buka Kiosk",
                () -> KioskApp.launch(false)
        ));

        cards.add(createModuleCard(
                "OPERASIONAL",
                "Kasir POS",
                "Antrean pesanan real-time, input transaksi kasir, pembayaran, dan cetak struk.",
                POSTheme.PRIMARY,
                "Buka Kasir",
                () -> KasirApp.launch(false)
        ));

        cards.add(createModuleCard(
                "MANAJEMEN",
                "Admin Back-Office",
                "Kelola menu & varian, kontrol stok real-time, akun kasir, serta laporan omzet.",
                POSTheme.PALETTE_TEAL,
                "Buka Admin",
                () -> AdminApp.launch(false)
        ));

        content.add(cards, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        outer.add(content, gbc);
        return outer;
    }

    private JPanel createModuleCard(String tag, String title, String description,
                                    Color accent, String buttonLabel, Runnable onOpen) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 18), 12, null);
        card.setBorder(BorderFactory.createEmptyBorder(24, 22, 22, 22));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lblTag = new JLabel(tag);
        lblTag.setFont(POSTheme.fontBold(10));
        lblTag.setForeground(accent);
        lblTag.setOpaque(true);
        lblTag.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
        lblTag.setBorder(BorderFactory.createEmptyBorder(4, 9, 4, 9));
        lblTag.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        lblTag.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(POSTheme.fontTitle(19));
        lblTitle.setForeground(POSTheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><body style='width:210px; line-height:1.5;'>" + description + "</body></html>");
        lblDesc.setFont(POSTheme.fontRegular(13));
        lblDesc.setForeground(POSTheme.TEXT_SECONDARY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(lblTag);
        top.add(Box.createVerticalStrut(14));
        top.add(lblTitle);
        top.add(Box.createVerticalStrut(8));
        top.add(lblDesc);

        JButton btn = POSTheme.createSecondaryButton(buttonLabel);
        btn.setFont(POSTheme.fontBold(13));
        btn.setPreferredSize(new Dimension(0, 40));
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
                BorderFactory.createEmptyBorder(11, 32, 11, 32)
        ));

        lblDbStatus.setFont(POSTheme.fontSemiBold(12));
        JLabel lblFoot = new JLabel(AppConfig.BRAND_NAME + " • " + AppConfig.BRAND_TAGLINE);
        lblFoot.setFont(POSTheme.fontRegular(12));
        lblFoot.setForeground(POSTheme.TEXT_SECONDARY);

        footer.add(lblDbStatus, BorderLayout.WEST);
        footer.add(lblFoot, BorderLayout.EAST);
        return footer;
    }

    private JLabel loadBrandMark(int size) {
        try {
            File f = new File(AppConfig.BRAND_ASSET_DIR + "/fore_mark.png");
            if (!f.exists()) {
                return null;
            }
            Image img = ImageIO.read(f).getScaledInstance(size, size, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(img));
        } catch (Exception ignored) {
            return null;
        }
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
