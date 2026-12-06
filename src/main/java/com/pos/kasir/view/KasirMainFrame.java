package com.pos.kasir.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.User;
import com.pos.kasir.service.KasirService;
import com.pos.ui.theme.POSTheme;
import com.pos.kasir.view.panel.LoginPanel;
import com.pos.kasir.view.panel.POSPanel;
import com.pos.kasir.view.panel.QueuePanel;
import com.pos.kasir.view.panel.ShiftHistoryPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Frame utama App Kasir (POS) Fore Coffee dengan navigasi Login -> Workspace responsif.
 */
public class KasirMainFrame extends JFrame {
    private final KasirService service = KasirService.getInstance();
    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);

    private JPanel sidebar;
    private JPanel pnlBrand;
    private JPanel pnlUserCard;
    private JPanel pnlUserText;
    private CardLayout contentLayout;
    private JPanel contentPanel;
    private JButton btnToggleSidebar, btnPOS, btnQueue, btnHistory, btnLogout;
    private JLabel lblAvatar, lblCashierName, lblClock;

    private String activeTab = "POS";
    private boolean sidebarCollapsed = false;
    private boolean manualCollapseOverride = false;

    public KasirMainFrame() {
        setTitle("Fore Coffee — Kasir POS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 600));
        setSize(1240, 760);
        setLocationRelativeTo(null);

        LoginPanel loginPanel = new LoginPanel(this::onLoginSuccess);
        JPanel workspacePanel = buildWorkspace();

        rootPanel.add(loginPanel, "LOGIN");
        rootPanel.add(workspacePanel, "WORKSPACE");
        setContentPane(rootPanel);
        rootLayout.show(rootPanel, "LOGIN");

        service.addDataChangeListener(() -> SwingUtilities.invokeLater(this::updateQueueBadge));
        new Timer(1000, e -> updateClock()).start();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (!manualCollapseOverride) {
                    boolean shouldCollapse = getWidth() < 1020;
                    if (shouldCollapse != sidebarCollapsed) {
                        setSidebarCollapsed(shouldCollapse);
                    }
                }
            }
        });
    }

    private JPanel buildWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());

        sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(POSTheme.CARD_BG);
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, POSTheme.BORDER));

        // Top Bar inside Sidebar (Brand + Collapse Toggle)
        JPanel pnlTopBar = new JPanel(new BorderLayout(6, 0));
        pnlTopBar.setOpaque(false);
        pnlTopBar.setBorder(BorderFactory.createEmptyBorder(18, 14, 12, 14));
        pnlTopBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        pnlBrand = new JPanel();
        pnlBrand.setLayout(new BoxLayout(pnlBrand, BoxLayout.Y_AXIS));
        pnlBrand.setOpaque(false);

        JLabel lblLogo = new JLabel("FORE COFFEE");
        lblLogo.setFont(POSTheme.fontTitle(18));
        lblLogo.setForeground(POSTheme.GREEN_PRIMARY);

        lblClock = new JLabel(" ");
        lblClock.setFont(POSTheme.fontRegular(11));
        lblClock.setForeground(POSTheme.TEXT_MUTED);

        pnlBrand.add(lblLogo);
        pnlBrand.add(Box.createRigidArea(new Dimension(0, 2)));
        pnlBrand.add(lblClock);

        btnToggleSidebar = new JButton("«");
        btnToggleSidebar.setFont(POSTheme.fontBold(15));
        btnToggleSidebar.setPreferredSize(new Dimension(34, 34));
        btnToggleSidebar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleSidebar.setToolTipText("Perkecil / Perbesar Sidebar");
        btnToggleSidebar.putClientProperty(FlatClientProperties.STYLE,
                "background:#F1F3EF; foreground:#2D2424; hoverBackground:#E2E6DF; pressedBackground:#D5DBD1; borderWidth:0; arc:10; margin:0,0,0,0");
        btnToggleSidebar.addActionListener(e -> {
            manualCollapseOverride = true;
            setSidebarCollapsed(!sidebarCollapsed);
        });

        pnlTopBar.add(pnlBrand, BorderLayout.CENTER);
        pnlTopBar.add(btnToggleSidebar, BorderLayout.EAST);
        sidebar.add(pnlTopBar);

        // Cashier Profile Card
        pnlUserCard = new JPanel(new BorderLayout(10, 0));
        pnlUserCard.setBackground(POSTheme.GREEN_SOFT);
        pnlUserCard.putClientProperty(FlatClientProperties.STYLE, "arc:12");
        pnlUserCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        pnlUserCard.setMaximumSize(new Dimension(196, 56));
        pnlUserCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblAvatar = new JLabel("K", SwingConstants.CENTER);
        lblAvatar.setFont(POSTheme.fontBold(15));
        lblAvatar.setForeground(Color.WHITE);
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(POSTheme.GREEN_PRIMARY);
        lblAvatar.setPreferredSize(new Dimension(34, 34));
        lblAvatar.putClientProperty(FlatClientProperties.STYLE, "arc:999");

        pnlUserText = new JPanel(new GridLayout(2, 1));
        pnlUserText.setOpaque(false);
        lblCashierName = new JLabel("Kasir");
        lblCashierName.setFont(POSTheme.fontBold(13));
        lblCashierName.setForeground(POSTheme.ESPRESSO_DARK);
        JLabel lblRole = new JLabel("KASIR • Shift Aktif");
        lblRole.setFont(POSTheme.fontRegular(11));
        lblRole.setForeground(POSTheme.GREEN_OLIVE);
        pnlUserText.add(lblCashierName);
        pnlUserText.add(lblRole);

        pnlUserCard.add(lblAvatar, BorderLayout.WEST);
        pnlUserCard.add(pnlUserText, BorderLayout.CENTER);
        sidebar.add(pnlUserCard);
        sidebar.add(Box.createRigidArea(new Dimension(0, 18)));

        // Nav buttons
        btnPOS = createNavBtn("Kasir / Input Order");
        btnQueue = createNavBtn("Antrean Pesanan");
        btnHistory = createNavBtn("Riwayat & Shift");

        btnPOS.addActionListener(e -> showTab("POS"));
        btnQueue.addActionListener(e -> showTab("QUEUE"));
        btnHistory.addActionListener(e -> showTab("HISTORY"));

        sidebar.add(btnPOS);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(btnQueue);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(btnHistory);
        sidebar.add(Box.createVerticalGlue());

        btnLogout = createNavBtn("Keluar Shift");
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Akhiri sesi kasir saat ini?",
                    "Logout Kasir", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.logout();
                rootLayout.show(rootPanel, "LOGIN");
            }
        });
        sidebar.add(btnLogout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 18)));

        // Content CardLayout
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.add(new POSPanel(), "POS");
        contentPanel.add(new QueuePanel(), "QUEUE");
        contentPanel.add(new ShiftHistoryPanel(), "HISTORY");

        workspace.add(sidebar, BorderLayout.WEST);
        workspace.add(contentPanel, BorderLayout.CENTER);

        showTab("POS");
        updateQueueBadge();
        updateClock();
        return workspace;
    }

    private JButton createNavBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(POSTheme.fontBold(13));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(196, 44));
        btn.setPreferredSize(new Dimension(196, 44));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void setSidebarCollapsed(boolean collapsed) {
        this.sidebarCollapsed = collapsed;
        sidebar.setPreferredSize(new Dimension(collapsed ? 74 : 224, 0));
        pnlBrand.setVisible(!collapsed);
        pnlUserText.setVisible(!collapsed);
        pnlUserCard.setMaximumSize(new Dimension(collapsed ? 52 : 196, 54));
        btnToggleSidebar.setText(collapsed ? "»" : "«");

        int btnW = collapsed ? 52 : 196;
        JButton[] allBtns = {btnPOS, btnQueue, btnHistory, btnLogout};
        for (JButton b : allBtns) {
            b.setMaximumSize(new Dimension(btnW, 44));
            b.setPreferredSize(new Dimension(btnW, 44));
        }

        if (collapsed) {
            btnPOS.setText("POS");
            btnPOS.setToolTipText("Kasir / Input Order");
            long unpaid = service.getUnpaidKioskCount();
            btnQueue.setText(unpaid > 0 ? "Q (" + unpaid + ")" : "Q");
            btnQueue.setToolTipText("Antrean Pesanan");
            btnHistory.setText("Log");
            btnHistory.setToolTipText("Riwayat & Shift");
            btnLogout.setText("Out");
            btnLogout.setToolTipText("Keluar Shift");
        } else {
            btnPOS.setText("Kasir / Input Order");
            updateQueueBadge();
            btnHistory.setText("Riwayat & Shift");
            btnLogout.setText("Keluar Shift");
        }

        applyNavStyles();
        sidebar.revalidate();
        sidebar.repaint();
    }

    private void showTab(String cardName) {
        this.activeTab = cardName;
        contentLayout.show(contentPanel, cardName);
        applyNavStyles();
    }

    private void applyNavStyles() {
        int align = sidebarCollapsed ? SwingConstants.CENTER : SwingConstants.LEFT;
        String margin = sidebarCollapsed ? "0,4,0,4" : "0,14,0,14";

        styleNavButton(btnPOS, "POS".equals(activeTab), align, margin);
        styleNavButton(btnQueue, "QUEUE".equals(activeTab), align, margin);
        styleNavButton(btnHistory, "HISTORY".equals(activeTab), align, margin);

        btnLogout.setHorizontalAlignment(align);
        btnLogout.putClientProperty(FlatClientProperties.STYLE,
                "borderWidth:0; background:#FCEDEE; foreground:#B92D37; "
                + "hoverBackground:#F7D9DC; pressedBackground:#F2C4C9; "
                + "arc:12; margin:" + margin);
    }

    private void styleNavButton(JButton b, boolean isActive, int align, String margin) {
        b.setHorizontalAlignment(align);
        if (isActive) {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "borderWidth:0; background:#135428; foreground:#FFFFFF; "
                    + "hoverBackground:#1D6A36; pressedBackground:#0E401E; "
                    + "arc:12; margin:" + margin);
        } else {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "borderWidth:0; background:#FFFFFF; foreground:#2D2424; "
                    + "hoverBackground:#EBF3ED; hoverForeground:#135428; pressedBackground:#DCEADF; "
                    + "arc:12; margin:" + margin);
        }
    }

    private void onLoginSuccess(User user) {
        lblAvatar.setText(user.getInitial());
        lblCashierName.setText(user.getNamaLengkap());
        updateQueueBadge();
        rootLayout.show(rootPanel, "WORKSPACE");
    }

    private void updateQueueBadge() {
        if (btnQueue == null) return;
        long unpaidCount = service.getUnpaidKioskCount();
        if (sidebarCollapsed) {
            btnQueue.setText(unpaidCount > 0 ? "Q (" + unpaidCount + ")" : "Q");
        } else {
            btnQueue.setText(unpaidCount > 0 ? "Antrean Pesanan (" + unpaidCount + ")" : "Antrean Pesanan");
        }
    }

    private void updateClock() {
        if (lblClock != null) {
            lblClock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM • HH:mm:ss")));
        }
    }
}
