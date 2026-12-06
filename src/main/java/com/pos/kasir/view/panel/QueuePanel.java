package com.pos.kasir.view.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Order;
import com.pos.kasir.service.KasirService;
import com.pos.ui.theme.POSTheme;
import com.pos.kasir.view.components.OrderQueueCard;
import com.pos.kasir.view.dialog.PaymentDialog;
import com.pos.kasir.view.dialog.ReceiptDialog;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Papan antrean order modern (auto-refresh 5 detik) dengan filter sumber, pencarian,
 * header kolom ber-badge jumlah, dan layout responsif (3 -> 2 -> 1 kolom).
 */
public class QueuePanel extends JPanel {
    private final KasirService service = KasirService.getInstance();
    private JPanel pnlBoard;
    private JPanel colUnpaidList, colProcessList, colReadyList;
    private JLabel lblUnpaidCount, lblProcessCount, lblReadyCount;
    private JLabel lblLastSync;
    private JTextField txtSearch;
    private JButton btnFilterAll, btnFilterKiosk, btnFilterKasir;

    private String sourceFilter = "ALL"; // ALL | KIOSK | KASIR
    private String searchQuery = "";
    private int currentCols = 3;

    public QueuePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(POSTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        initHeader();
        initBoard();
        refreshBoard();

        service.addDataChangeListener(() -> SwingUtilities.invokeLater(this::refreshBoard));

        Timer autoRefreshTimer = new Timer(5000, e -> refreshBoard());
        autoRefreshTimer.start();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveColumns();
            }
        });
    }

    private void initHeader() {
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 12));
        pnlHeader.setOpaque(false);

        // Row 1: Title + Live Badge & Action Buttons
        JPanel pnlTopRow = new JPanel(new GridBagLayout());
        pnlTopRow.setOpaque(false);

        JPanel pnlTitle = new JPanel();
        pnlTitle.setLayout(new BoxLayout(pnlTitle, BoxLayout.Y_AXIS));
        pnlTitle.setOpaque(false);

        JLabel lblTitle = new JLabel("Antrean Pesanan");
        lblTitle.setFont(POSTheme.fontTitle(22));
        lblTitle.setForeground(POSTheme.ESPRESSO_DARK);

        lblLastSync = new JLabel("● Live Sync (5d)");
        lblLastSync.setFont(POSTheme.fontBold(11));
        lblLastSync.setForeground(POSTheme.GREEN_BOTANICAL);

        pnlTitle.add(lblTitle);
        pnlTitle.add(Box.createRigidArea(new Dimension(0, 2)));
        pnlTitle.add(lblLastSync);

        JPanel pnlControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlControls.setOpaque(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(POSTheme.fontBold(12));
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.putClientProperty(FlatClientProperties.STYLE,
                "background:#FFFFFF; foreground:#2D2424; hoverBackground:#EBF3ED; hoverForeground:#135428; borderWidth:1; borderColor:#E0E4DD; arc:10; margin:8,14,8,14");
        btnRefresh.addActionListener(e -> refreshBoard());

        pnlControls.add(btnRefresh);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        pnlTopRow.add(pnlTitle, gbc);
        gbc.gridx = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        pnlTopRow.add(pnlControls, gbc);

        // Row 2: Filter Sumber (Semua / Kiosk / Kasir) + Search Bar
        JPanel pnlFilterRow = new JPanel(new BorderLayout(12, 8));
        pnlFilterRow.setOpaque(false);

        JPanel pnlSeg = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlSeg.setOpaque(false);
        btnFilterAll = createFilterBtn("Semua Sumber", "ALL");
        btnFilterKiosk = createFilterBtn("Pesan via App", "KIOSK");
        btnFilterKasir = createFilterBtn("Kasir", "KASIR");
        pnlSeg.add(btnFilterAll);
        pnlSeg.add(btnFilterKiosk);
        pnlSeg.add(btnFilterKasir);
        updateFilterStyles();

        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari kode order atau nama pelanggan...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc:12; margin:6,12,6,12; borderWidth:1; borderColor:#E0E4DD");
        txtSearch.setPreferredSize(new Dimension(250, 36));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onSearch(); }
            @Override public void removeUpdate(DocumentEvent e) { onSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { onSearch(); }
        });

        pnlFilterRow.add(pnlSeg, BorderLayout.WEST);
        pnlFilterRow.add(txtSearch, BorderLayout.EAST);

        pnlHeader.add(pnlTopRow, BorderLayout.NORTH);
        pnlHeader.add(pnlFilterRow, BorderLayout.SOUTH);
        add(pnlHeader, BorderLayout.NORTH);
    }

    private JButton createFilterBtn(String label, String key) {
        JButton b = new JButton(label);
        b.setFont(POSTheme.fontBold(12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            sourceFilter = key;
            updateFilterStyles();
            refreshBoard();
        });
        return b;
    }

    private void updateFilterStyles() {
        styleFilterBtn(btnFilterAll, "ALL".equals(sourceFilter));
        styleFilterBtn(btnFilterKiosk, "KIOSK".equals(sourceFilter));
        styleFilterBtn(btnFilterKasir, "KASIR".equals(sourceFilter));
    }

    private void styleFilterBtn(JButton b, boolean active) {
        if (active) {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "background:#2D2424; foreground:#FFFFFF; hoverBackground:#3E3333; borderWidth:0; arc:14; margin:6,14,6,14");
        } else {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "background:#FFFFFF; foreground:#2D2424; hoverBackground:#EBF3ED; hoverForeground:#135428; borderWidth:1; borderColor:#E0E4DD; arc:14; margin:6,14,6,14");
        }
    }

    private void onSearch() {
        searchQuery = txtSearch.getText().trim().toLowerCase();
        refreshBoard();
    }

    private void initBoard() {
        pnlBoard = new JPanel(new GridLayout(1, 3, 16, 16));
        pnlBoard.setOpaque(false);

        colUnpaidList = createListContainer();
        colProcessList = createListContainer();
        colReadyList = createListContainer();

        lblUnpaidCount = createCountBadge(POSTheme.AMBER_SOFT, POSTheme.AMBER_WARM);
        lblProcessCount = createCountBadge(POSTheme.TEAL_SOFT, POSTheme.SLATE_TEAL);
        lblReadyCount = createCountBadge(POSTheme.GREEN_SOFT, POSTheme.GREEN_PRIMARY);

        pnlBoard.add(buildColumn("Menunggu Bayar", "UNPAID", POSTheme.AMBER_WARM, lblUnpaidCount, colUnpaidList));
        pnlBoard.add(buildColumn("Diproses Barista", "PAID / PREPARING", POSTheme.SLATE_TEAL, lblProcessCount, colProcessList));
        pnlBoard.add(buildColumn("Siap Diambil", "READY", POSTheme.GREEN_PRIMARY, lblReadyCount, colReadyList));

        add(pnlBoard, BorderLayout.CENTER);
    }

    private JLabel createCountBadge(Color bg, Color fg) {
        JLabel lbl = new JLabel("0", SwingConstants.CENTER);
        lbl.setFont(POSTheme.fontBold(12));
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        lbl.putClientProperty(FlatClientProperties.STYLE, "arc:999");
        return lbl;
    }

    private void updateResponsiveColumns() {
        int w = getWidth();
        if (w <= 0 || pnlBoard == null) return;
        int targetCols = w >= 880 ? 3 : (w >= 580 ? 2 : 1);
        if (targetCols != currentCols) {
            currentCols = targetCols;
            int rows = targetCols == 3 ? 1 : 0;
            pnlBoard.setLayout(new GridLayout(rows, targetCols, 16, 16));
            pnlBoard.revalidate();
            pnlBoard.repaint();
        }
    }

    private JPanel createListContainer() {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        list.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return list;
    }

    private JPanel buildColumn(String title, String subtitle, Color accent, JLabel countBadge, JPanel listContainer) {
        JPanel lane = new JPanel(new BorderLayout(0, 0));
        lane.setBackground(new Color(238, 240, 235));
        lane.putClientProperty(FlatClientProperties.STYLE, "arc:16; border:1,1,1,1,#E0E4DD");

        // Modern Lane Header with top accent bar
        JPanel pnlLaneTop = new JPanel(new BorderLayout());
        pnlLaneTop.setBackground(Color.WHITE);
        pnlLaneTop.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, POSTheme.BORDER));

        JPanel accentStrip = new JPanel();
        accentStrip.setBackground(accent);
        accentStrip.setPreferredSize(new Dimension(0, 4));
        pnlLaneTop.add(accentStrip, BorderLayout.NORTH);

        JPanel pnlHeaderInner = new JPanel(new BorderLayout(8, 0));
        pnlHeaderInner.setOpaque(false);
        pnlHeaderInner.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel pnlTitles = new JPanel();
        pnlTitles.setLayout(new BoxLayout(pnlTitles, BoxLayout.Y_AXIS));
        pnlTitles.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(POSTheme.fontBold(14));
        lblTitle.setForeground(POSTheme.ESPRESSO_DARK);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(POSTheme.fontBold(10));
        lblSub.setForeground(accent);

        pnlTitles.add(lblTitle);
        pnlTitles.add(lblSub);

        pnlHeaderInner.add(pnlTitles, BorderLayout.CENTER);
        pnlHeaderInner.add(countBadge, BorderLayout.EAST);
        pnlLaneTop.add(pnlHeaderInner, BorderLayout.CENTER);
        lane.add(pnlLaneTop, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(listContainer, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        lane.add(scroll, BorderLayout.CENTER);
        return lane;
    }

    public void refreshBoard() {
        List<Order> filtered = service.getAllOrders().stream()
                .filter(o -> "ALL".equals(sourceFilter) || sourceFilter.equalsIgnoreCase(o.getSumberOrder()))
                .filter(o -> searchQuery.isEmpty()
                        || o.getKodeOrder().toLowerCase().contains(searchQuery)
                        || o.getNamaPelanggan().toLowerCase().contains(searchQuery))
                .collect(Collectors.toList());

        List<Order> unpaid = filtered.stream()
                .filter(o -> Order.STATUS_UNPAID.equalsIgnoreCase(o.getStatus()))
                .collect(Collectors.toList());
        List<Order> process = filtered.stream()
                .filter(o -> Order.STATUS_PAID.equalsIgnoreCase(o.getStatus())
                        || Order.STATUS_PREPARING.equalsIgnoreCase(o.getStatus()))
                .collect(Collectors.toList());
        List<Order> ready = filtered.stream()
                .filter(o -> Order.STATUS_READY.equalsIgnoreCase(o.getStatus()))
                .collect(Collectors.toList());

        lblUnpaidCount.setText(String.valueOf(unpaid.size()));
        lblProcessCount.setText(String.valueOf(process.size()));
        lblReadyCount.setText(String.valueOf(ready.size()));

        populateColumn(colUnpaidList, unpaid, "Tidak ada antrean UNPAID");
        populateColumn(colProcessList, process, "Belum ada pesanan diproses");
        populateColumn(colReadyList, ready, "Belum ada pesanan siap ambil");

        lblLastSync.setText("● Live Sync (5d) • Diperbarui "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void populateColumn(JPanel container, List<Order> orders, String emptyMsg) {
        container.removeAll();
        if (orders.isEmpty()) {
            JPanel pnlEmpty = new JPanel();
            pnlEmpty.setLayout(new BoxLayout(pnlEmpty, BoxLayout.Y_AXIS));
            pnlEmpty.setOpaque(false);
            pnlEmpty.setBorder(BorderFactory.createEmptyBorder(36, 12, 36, 12));
            pnlEmpty.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblIcon = new JLabel("✓", SwingConstants.CENTER);
            lblIcon.setFont(POSTheme.fontBold(16));
            lblIcon.setForeground(POSTheme.TEXT_MUTED);
            lblIcon.setOpaque(true);
            lblIcon.setBackground(Color.WHITE);
            lblIcon.setPreferredSize(new Dimension(38, 38));
            lblIcon.setMaximumSize(new Dimension(38, 38));
            lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblIcon.putClientProperty(FlatClientProperties.STYLE, "arc:999; border:1,1,1,1,#E0E4DD");

            JLabel lblEmpty = new JLabel(emptyMsg, SwingConstants.CENTER);
            lblEmpty.setFont(POSTheme.fontRegular(12));
            lblEmpty.setForeground(POSTheme.TEXT_MUTED);
            lblEmpty.setAlignmentX(Component.CENTER_ALIGNMENT);

            pnlEmpty.add(lblIcon);
            pnlEmpty.add(Box.createRigidArea(new Dimension(0, 8)));
            pnlEmpty.add(lblEmpty);
            container.add(pnlEmpty);
        } else {
            for (Order o : orders) {
                OrderQueueCard card = new OrderQueueCard(
                        o,
                        this::handlePayOrder,
                        this::handleAdvanceStatus,
                        this::handleCancelOrder,
                        this::handleShowReceipt
                );
                card.setAlignmentX(Component.CENTER_ALIGNMENT);
                container.add(card);
                container.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        container.revalidate();
        container.repaint();
    }

    private void handlePayOrder(Order order) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        PaymentDialog dlg = new PaymentDialog(owner, order.getKodeOrder() + " • " + order.getNamaPelanggan(), order.getTotalHarga());
        dlg.setVisible(true);
        if (dlg.isSuccess()) {
            Order paidOrder = service.payExistingOrder(order, dlg.getSelectedMethod(), dlg.getUangBayar());
            new ReceiptDialog(owner, paidOrder != null ? paidOrder : order).setVisible(true);
        }
    }

    private void handleAdvanceStatus(Order order) {
        String st = order.getStatus() == null ? "" : order.getStatus().toUpperCase();
        String next = switch (st) {
            case Order.STATUS_PAID -> Order.STATUS_PREPARING;
            case Order.STATUS_PREPARING -> Order.STATUS_READY;
            case Order.STATUS_READY -> Order.STATUS_COMPLETED;
            default -> st;
        };
        service.updateOrderStatus(order, next);
    }

    private void handleCancelOrder(Order order) {
        int res = JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan " + order.getKodeOrder() + " (" + order.getNamaPelanggan() + ")?",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            service.updateOrderStatus(order, Order.STATUS_CANCELLED);
        }
    }

    private void handleShowReceipt(Order order) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        new ReceiptDialog(owner, order).setVisible(true);
    }
}
