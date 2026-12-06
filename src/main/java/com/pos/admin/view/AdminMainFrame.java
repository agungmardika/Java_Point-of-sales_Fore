package com.pos.admin.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.config.AppConfig;
import com.pos.core.config.DatabaseConfig;
import com.pos.core.dao.ProductDAO;
import com.pos.core.model.Product;
import com.pos.core.model.User;
import com.pos.ui.components.ToastBanner;
import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Jendela Utama Back-Office Admin — desain FlatLaf terang minimalis seragam dengan App Kasir.
 */
public class AdminMainFrame extends JFrame {

    public static final String VIEW_DASHBOARD = "DASHBOARD";
    public static final String VIEW_MENU = "MENU";
    public static final String VIEW_STOCK = "STOCK";
    public static final String VIEW_CASHIER = "CASHIER";

    private final User currentAdmin;
    private final boolean exitOnClose;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, RefreshablePanel> registeredPanels = new LinkedHashMap<>();

    private final JLabel lblPageTitle = new JLabel();
    private final JLabel lblPageSubtitle = new JLabel();
    private final JLabel lblDbModeBadge = new JLabel();
    private final ToastBanner toastBanner = new ToastBanner();
    private String currentViewKey = VIEW_DASHBOARD;

    public AdminMainFrame(User currentAdmin) {
        this(currentAdmin, true);
    }

    public AdminMainFrame(User currentAdmin, boolean exitOnClose) {
        this.currentAdmin = currentAdmin;
        this.exitOnClose = exitOnClose;

        setTitle(AppConfig.BRAND_NAME + " — Admin Back-Office");
        setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        setSize(1340, 810);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(POSTheme.BG_MAIN);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel rightMain = new JPanel(new BorderLayout());
        rightMain.setBackground(POSTheme.BG_MAIN);
        rightMain.add(buildTopHeader(), BorderLayout.NORTH);

        contentArea.setOpaque(false);
        contentArea.setBorder(BorderFactory.createEmptyBorder(20, 26, 24, 26));
        initFeaturePanels();
        rightMain.add(contentArea, BorderLayout.CENTER);

        root.add(rightMain, BorderLayout.CENTER);
        setContentPane(root);

        switchView(VIEW_DASHBOARD);
        updateDbBadgeAndStockCounter();
    }

    private void initFeaturePanels() {
        DashboardReportPanel dashboardPanel = new DashboardReportPanel(currentAdmin);
        MenuManagementPanel menuPanel = new MenuManagementPanel(this::notifyGlobalDataChanged, this::showToast);
        StockRealtimePanel stockPanel = new StockRealtimePanel(this::updateDbBadgeAndStockCounterAsync, this::showToast);
        CashierAccountPanel cashierPanel = new CashierAccountPanel(currentAdmin, this::notifyGlobalDataChanged, this::showToast);

        registerView(VIEW_DASHBOARD, dashboardPanel, dashboardPanel);
        registerView(VIEW_MENU, menuPanel, menuPanel);
        registerView(VIEW_STOCK, stockPanel, stockPanel);
        registerView(VIEW_CASHIER, cashierPanel, cashierPanel);
    }

    private void registerView(String key, JPanel component, RefreshablePanel refreshable) {
        contentArea.add(component, key);
        registeredPanels.put(key, refreshable);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(POSTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(244, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, POSTheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 14, 18, 14)
        ));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        // Brand Header (seragam dengan KasirMainFrame)
        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(BorderFactory.createEmptyBorder(0, 6, 16, 6));
        brandBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandName = new JLabel("FORE COFFEE");
        brandName.setFont(POSTheme.fontTitle(18));
        brandName.setForeground(POSTheme.PRIMARY);

        JLabel badge = new JLabel("Admin Back-Office");
        badge.setFont(POSTheme.fontRegular(12));
        badge.setForeground(POSTheme.TEXT_SECONDARY);

        brandBox.add(brandName);
        brandBox.add(Box.createVerticalStrut(2));
        brandBox.add(badge);

        // User Profile Card (seragam dengan KasirMainFrame)
        JPanel userCard = new JPanel(new BorderLayout(10, 0));
        userCard.setBackground(POSTheme.PRIMARY_SOFT);
        userCard.putClientProperty(FlatClientProperties.STYLE, "arc:12");
        userCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel avatar = new JLabel(currentAdmin.getInitial(), SwingConstants.CENTER);
        avatar.setFont(POSTheme.fontBold(15));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(POSTheme.PRIMARY);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.putClientProperty(FlatClientProperties.STYLE, "arc:999");

        JPanel userText = new JPanel(new GridLayout(2, 1));
        userText.setOpaque(false);
        JLabel adminLbl = new JLabel(currentAdmin.getNamaLengkap());
        adminLbl.setFont(POSTheme.fontBold(13));
        adminLbl.setForeground(POSTheme.TEXT_PRIMARY);
        JLabel roleLbl = new JLabel("@" + currentAdmin.getUsername() + " • Admin");
        roleLbl.setFont(POSTheme.fontRegular(11));
        roleLbl.setForeground(POSTheme.PALETTE_OLIVE);
        userText.add(adminLbl);
        userText.add(roleLbl);

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userText, BorderLayout.CENTER);

        topSection.add(brandBox);
        topSection.add(userCard);
        topSection.add(Box.createVerticalStrut(18));

        // Navigation Pills
        addNavButton(topSection, VIEW_DASHBOARD, "Dashboard & Laporan");
        topSection.add(Box.createVerticalStrut(6));
        addNavButton(topSection, VIEW_MENU, "Manajemen Menu");
        topSection.add(Box.createVerticalStrut(6));
        addNavButton(topSection, VIEW_STOCK, "Kontrol Stok");
        topSection.add(Box.createVerticalStrut(6));
        addNavButton(topSection, VIEW_CASHIER, "Akun Kasir");

        // Footer Controls
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, POSTheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(14, 0, 0, 0)
        ));

        JButton btnDbSettings = POSTheme.createSecondaryButton("Pengaturan Database");
        btnDbSettings.setFont(POSTheme.fontSemiBold(12));
        btnDbSettings.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnDbSettings.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDbSettings.addActionListener(e -> {
            new DatabaseSettingsDialog(this, this::notifyGlobalDataChanged).setVisible(true);
        });

        JButton btnLogout = POSTheme.createDangerButton("Keluar");
        btnLogout.setFont(POSTheme.fontBold(13));
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> handleLogout());

        footer.add(btnDbSettings);
        footer.add(Box.createVerticalStrut(8));
        footer.add(btnLogout);

        sidebar.add(topSection, BorderLayout.NORTH);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel container, String key, String label) {
        JButton btn = new JButton(label);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(214, 42));
        btn.addActionListener(e -> switchView(key));
        POSTheme.styleNavButton(btn, false, SwingConstants.LEFT, "0,14,0,14");
        navButtons.put(key, btn);
        container.add(btn);
    }

    private JPanel buildTopHeader() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Color.WHITE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, POSTheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 26, 16, 26)
        ));

        JPanel titleBox = new JPanel(new BorderLayout(0, 2));
        titleBox.setOpaque(false);
        lblPageTitle.setFont(POSTheme.fontTitle(20));
        lblPageTitle.setForeground(POSTheme.TEXT_PRIMARY);
        lblPageSubtitle.setFont(POSTheme.fontRegular(12));
        lblPageSubtitle.setForeground(POSTheme.TEXT_SECONDARY);
        titleBox.add(lblPageTitle, BorderLayout.NORTH);
        titleBox.add(lblPageSubtitle, BorderLayout.SOUTH);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightActions.setOpaque(false);

        lblDbModeBadge.setOpaque(true);
        lblDbModeBadge.setFont(POSTheme.fontBold(11));
        lblDbModeBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblDbModeBadge.putClientProperty(FlatClientProperties.STYLE, "arc:999");

        JButton btnRefreshAll = POSTheme.createSecondaryButton("Sinkronkan");
        btnRefreshAll.setFont(POSTheme.fontSemiBold(12));
        btnRefreshAll.addActionListener(e -> {
            notifyGlobalDataChanged();
            showToast("Data berhasil disinkronkan.", ToastBanner.Type.INFO);
        });

        rightActions.add(toastBanner);
        rightActions.add(lblDbModeBadge);
        rightActions.add(btnRefreshAll);

        topbar.add(titleBox, BorderLayout.WEST);
        topbar.add(rightActions, BorderLayout.EAST);
        return topbar;
    }

    public void switchView(String viewKey) {
        this.currentViewKey = viewKey;
        cardLayout.show(contentArea, viewKey);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(viewKey);
            POSTheme.styleNavButton(entry.getValue(), active, SwingConstants.LEFT, "0,14,0,14");
        }

        switch (viewKey) {
            case VIEW_DASHBOARD -> {
                lblPageTitle.setText("Dashboard & Laporan Penjualan");
                lblPageSubtitle.setText("Ringkasan omzet, tren harian, produk terlaris, dan ekspor laporan");
            }
            case VIEW_MENU -> {
                lblPageTitle.setText("Manajemen Menu & Kategori");
                lblPageSubtitle.setText("Kelola produk, varian ukuran, harga, urutan kategori, dan foto menu");
            }
            case VIEW_STOCK -> {
                lblPageTitle.setText("Kontrol Stok Real-Time");
                lblPageSubtitle.setText("Perbarui jumlah stok dan ketersediaan produk atau varian secara instan");
            }
            case VIEW_CASHIER -> {
                lblPageTitle.setText("Manajemen Akun Kasir");
                lblPageSubtitle.setText("Kelola akun petugas kasir, pengaturan kata sandi, dan status akses");
            }
        }

        RefreshablePanel activePanel = registeredPanels.get(viewKey);
        if (activePanel != null) {
            activePanel.refreshData();
        }
        updateDbBadgeAndStockCounter();
    }

    public void notifyGlobalDataChanged() {
        RefreshablePanel activePanel = registeredPanels.get(currentViewKey);
        if (activePanel != null) {
            activePanel.refreshData();
        }
        updateDbBadgeAndStockCounter();
    }

    private void updateDbBadgeAndStockCounterAsync() {
        new javax.swing.SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                List<Product> products = new ProductDAO().findAll();
                int outCount = 0;
                for (Product p : products) {
                    if (!p.isBisaDipesan()) {
                        outCount++;
                    }
                }
                return outCount;
            }

            @Override
            protected void done() {
                try {
                    applyDbBadgeAndOutCount(get());
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    private void updateDbBadgeAndStockCounter() {
        List<Product> products = new ProductDAO().findAll();
        int outCount = 0;
        for (Product p : products) {
            if (!p.isBisaDipesan()) {
                outCount++;
            }
        }
        applyDbBadgeAndOutCount(outCount);
    }

    private void applyDbBadgeAndOutCount(int outCount) {
        if (DatabaseConfig.isUsingMySql()) {
            lblDbModeBadge.setText("\u25CF MySQL Terhubung");
            lblDbModeBadge.setBackground(POSTheme.SUCCESS_SOFT);
            lblDbModeBadge.setForeground(POSTheme.PRIMARY);
        } else {
            lblDbModeBadge.setText("\u25CF Penyimpanan Lokal");
            lblDbModeBadge.setBackground(POSTheme.INFO_SOFT);
            lblDbModeBadge.setForeground(POSTheme.PALETTE_TEAL);
        }

        JButton stockBtn = navButtons.get(VIEW_STOCK);
        if (stockBtn != null) {
            stockBtn.setText(outCount > 0
                    ? "Kontrol Stok (" + outCount + ")"
                    : "Kontrol Stok");
        }
    }

    public void showToast(String message, ToastBanner.Type type) {
        toastBanner.showToast(message, type);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin keluar dari sesi Admin?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            new AdminLoginFrame(exitOnClose).setVisible(true);
            dispose();
        }
    }
}
