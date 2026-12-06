package com.pos.kasir.view.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Order;
import com.pos.kasir.service.KasirService;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;
import com.pos.kasir.view.dialog.ReceiptDialog;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel Riwayat Transaksi & Shift modern berisi ringkasan omzet (4 KPI cards),
 * filter metode bayar, pencarian, dan tabel transaksi lengkap.
 */
public class ShiftHistoryPanel extends JPanel {
    private final KasirService service = KasirService.getInstance();

    private JPanel pnlKpis;
    private JLabel lblOmzetValue, lblOmzetSub;
    private JLabel lblCashValue, lblCashPct;
    private JLabel lblNonCashValue, lblNonCashPct;
    private JLabel lblAvgValue, lblAvgSub;

    private JTextField txtSearch;
    private JButton btnAll, btnTunai, btnQris, btnDebit;
    private JButton btnPrintSelected;
    private String methodFilter = "ALL";
    private String searchQuery = "";
    private int currentKpiCols = 4;

    private DefaultTableModel tableModel;
    private JTable table;
    private List<Order> displayedOrders;

    public ShiftHistoryPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(POSTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        initUI();
        refreshData();
        service.addDataChangeListener(() -> SwingUtilities.invokeLater(this::refreshData));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveLayout();
            }
        });
    }

    private void initUI() {
        // === TOP: HEADER + KPI CARDS ===
        JPanel pnlTop = new JPanel(new BorderLayout(0, 14));
        pnlTop.setOpaque(false);

        JPanel pnlHeader = new JPanel(new GridBagLayout());
        pnlHeader.setOpaque(false);

        JPanel pnlTitleGroup = new JPanel();
        pnlTitleGroup.setLayout(new BoxLayout(pnlTitleGroup, BoxLayout.Y_AXIS));
        pnlTitleGroup.setOpaque(false);

        JLabel lblTitle = new JLabel("Riwayat Transaksi & Shift");
        lblTitle.setFont(POSTheme.fontTitle(22));
        lblTitle.setForeground(POSTheme.ESPRESSO_DARK);

        JLabel lblSub = new JLabel("Rekapitulasi transaksi lunas & pemasukan pada shift aktif");
        lblSub.setFont(POSTheme.fontRegular(12));
        lblSub.setForeground(POSTheme.TEXT_MUTED);

        pnlTitleGroup.add(lblTitle);
        pnlTitleGroup.add(Box.createRigidArea(new Dimension(0, 2)));
        pnlTitleGroup.add(lblSub);

        JPanel pnlControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlControls.setOpaque(false);

        btnAll = createMethodFilterBtn("Semua", "ALL");
        btnTunai = createMethodFilterBtn("Tunai", "TUNAI");
        btnQris = createMethodFilterBtn("QRIS", "QRIS");
        btnDebit = createMethodFilterBtn("Debit", "DEBIT");
        updateMethodFilterStyles();

        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari kode / pelanggan...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc:12; margin:6,12,6,12; borderWidth:1; borderColor:#E0E4DD");
        txtSearch.setPreferredSize(new Dimension(200, 34));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onSearch(); }
            @Override public void removeUpdate(DocumentEvent e) { onSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { onSearch(); }
        });

        pnlControls.add(btnAll);
        pnlControls.add(btnTunai);
        pnlControls.add(btnQris);
        pnlControls.add(btnDebit);
        pnlControls.add(Box.createHorizontalStrut(4));
        pnlControls.add(txtSearch);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        pnlHeader.add(pnlTitleGroup, gbc);
        gbc.gridx = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        pnlHeader.add(pnlControls, gbc);

        pnlTop.add(pnlHeader, BorderLayout.NORTH);

        // 4 Modern KPI Cards
        pnlKpis = new JPanel(new GridLayout(1, 4, 14, 14));
        pnlKpis.setOpaque(false);

        lblOmzetValue = new JLabel("Rp 0");
        lblOmzetSub = new JLabel("0 transaksi lunas");
        lblCashValue = new JLabel("Rp 0");
        lblCashPct = new JLabel("0%");
        lblNonCashValue = new JLabel("Rp 0");
        lblNonCashPct = new JLabel("0%");
        lblAvgValue = new JLabel("Rp 0");
        lblAvgSub = new JLabel("per transaksi");

        pnlKpis.add(buildFeaturedKpiCard("Total Omzet Shift", lblOmzetValue, lblOmzetSub));
        pnlKpis.add(buildStandardKpiCard("Pemasukan Tunai", lblCashValue, lblCashPct, POSTheme.GREEN_OLIVE, POSTheme.OLIVE_SOFT));
        pnlKpis.add(buildStandardKpiCard("QRIS & Debit", lblNonCashValue, lblNonCashPct, POSTheme.SLATE_TEAL, POSTheme.TEAL_SOFT));
        pnlKpis.add(buildStandardKpiCard("Rata-rata Order", lblAvgValue, lblAvgSub, POSTheme.ESPRESSO_DARK, new Color(241, 243, 239)));

        pnlTop.add(pnlKpis, BorderLayout.CENTER);
        add(pnlTop, BorderLayout.NORTH);

        // === CENTER: FULL-WIDTH MODERN TRANSACTION TABLE CARD ===
        JPanel pnlTableCard = new JPanel(new BorderLayout());
        pnlTableCard.setBackground(Color.WHITE);
        pnlTableCard.putClientProperty(FlatClientProperties.STYLE, "arc:16; border:1,1,1,1,#E0E4DD");

        JPanel pnlTableInner = new JPanel(new BorderLayout(0, 10));
        pnlTableInner.setOpaque(false);
        pnlTableInner.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel pnlTableHeader = new JPanel(new BorderLayout());
        pnlTableHeader.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Daftar Transaksi");
        lblTableTitle.setFont(POSTheme.fontBold(15));
        lblTableTitle.setForeground(POSTheme.ESPRESSO_DARK);

        btnPrintSelected = new JButton("Lihat & Cetak Struk");
        btnPrintSelected.setFont(POSTheme.fontBold(12));
        btnPrintSelected.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrintSelected.putClientProperty(FlatClientProperties.STYLE,
                "background:#135428; foreground:#FFFFFF; hoverBackground:#1D6A36; pressedBackground:#0E401E; borderWidth:0; arc:10; margin:7,14,7,14");
        btnPrintSelected.addActionListener(e -> openSelectedReceipt());

        pnlTableHeader.add(lblTableTitle, BorderLayout.WEST);
        pnlTableHeader.add(btnPrintSelected, BorderLayout.EAST);
        pnlTableInner.add(pnlTableHeader, BorderLayout.NORTH);

        String[] cols = {"Kode Order", "Waktu Bayar", "Pelanggan", "Kasir", "Sumber", "Metode", "Status", "Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(POSTheme.GREEN_SOFT);
        table.setSelectionForeground(POSTheme.ESPRESSO_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(POSTheme.fontBold(12));
        header.setForeground(POSTheme.TEXT_MUTED);
        header.setBackground(new Color(249, 250, 248));
        header.setPreferredSize(new Dimension(0, 38));

        applyTableRenderers();

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedReceipt();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(POSTheme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        pnlTableInner.add(scroll, BorderLayout.CENTER);
        pnlTableCard.add(pnlTableInner, BorderLayout.CENTER);

        add(pnlTableCard, BorderLayout.CENTER);
    }

    private JPanel buildFeaturedKpiCard(String title, JLabel valLbl, JLabel subLbl) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 60, -25, 90, 90);
                g2.dispose();
            }
        };
        card.setBackground(POSTheme.GREEN_PRIMARY);
        card.putClientProperty(FlatClientProperties.STYLE, "arc:16");
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel lblCap = new JLabel(title);
        lblCap.setFont(POSTheme.fontBold(11));
        lblCap.setForeground(new Color(210, 232, 217));

        valLbl.setFont(POSTheme.fontTitle(21));
        valLbl.setForeground(Color.WHITE);

        subLbl.setFont(POSTheme.fontRegular(11));
        subLbl.setForeground(new Color(210, 232, 217));

        card.add(lblCap, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildStandardKpiCard(String title, JLabel valLbl, JLabel badgeLbl, Color accent, Color badgeBg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc:16; border:1,1,1,1,#E0E4DD");

        JPanel inner = new JPanel(new BorderLayout(0, 6));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblCap = new JLabel(title);
        lblCap.setFont(POSTheme.fontBold(11));
        lblCap.setForeground(POSTheme.TEXT_MUTED);

        badgeLbl.setFont(POSTheme.fontBold(10));
        badgeLbl.setOpaque(true);
        badgeLbl.setBackground(badgeBg);
        badgeLbl.setForeground(accent);
        badgeLbl.setBorder(BorderFactory.createEmptyBorder(2, 7, 2, 7));

        top.add(lblCap, BorderLayout.WEST);
        top.add(badgeLbl, BorderLayout.EAST);

        valLbl.setFont(POSTheme.fontTitle(20));
        valLbl.setForeground(accent);

        inner.add(top, BorderLayout.NORTH);
        inner.add(valLbl, BorderLayout.CENTER);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private void applyTableRenderers() {
        DefaultTableCellRenderer padRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (c == 0) lbl.setFont(POSTheme.fontBold(12));
                else if (c == 7) {
                    lbl.setFont(POSTheme.fontBold(13));
                    lbl.setForeground(POSTheme.GREEN_PRIMARY);
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    lbl.setFont(POSTheme.fontRegular(12));
                    lbl.setForeground(POSTheme.ESPRESSO_DARK);
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return lbl;
            }
        };

        DefaultTableCellRenderer badgeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                String text = val != null ? val.toString() : "";
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(POSTheme.fontBold(11));
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if ("QRIS".equals(text) || "DEBIT".equals(text) || "Pesan via App".equals(text) || "Sedang Disiapkan".equals(text)) {
                    lbl.setForeground(POSTheme.SLATE_TEAL);
                } else if ("TUNAI".equals(text) || "Kasir".equals(text)) {
                    lbl.setForeground(POSTheme.GREEN_OLIVE);
                } else if ("Siap Diambil".equals(text) || "Selesai".equals(text)) {
                    lbl.setForeground(POSTheme.GREEN_PRIMARY);
                } else {
                    lbl.setForeground(POSTheme.TEXT_MUTED);
                }
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 4 || i == 5 || i == 6) {
                table.getColumnModel().getColumn(i).setCellRenderer(badgeRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(padRenderer);
            }
        }
    }

    private JButton createMethodFilterBtn(String label, String key) {
        JButton b = new JButton(label);
        b.setFont(POSTheme.fontBold(11));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            methodFilter = key;
            updateMethodFilterStyles();
            refreshData();
        });
        return b;
    }

    private void updateMethodFilterStyles() {
        styleFilter(btnAll, "ALL".equals(methodFilter));
        styleFilter(btnTunai, "TUNAI".equals(methodFilter));
        styleFilter(btnQris, "QRIS".equals(methodFilter));
        styleFilter(btnDebit, "DEBIT".equals(methodFilter));
    }

    private void styleFilter(JButton b, boolean active) {
        if (active) {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "background:#2D2424; foreground:#FFFFFF; hoverBackground:#3E3333; borderWidth:0; arc:12; margin:6,12,6,12");
        } else {
            b.putClientProperty(FlatClientProperties.STYLE,
                    "background:#FFFFFF; foreground:#2D2424; hoverBackground:#EBF3ED; hoverForeground:#135428; borderWidth:1; borderColor:#E0E4DD; arc:12; margin:6,12,6,12");
        }
    }

    private void onSearch() {
        searchQuery = txtSearch.getText().trim().toLowerCase();
        refreshData();
    }

    private void updateResponsiveLayout() {
        int w = getWidth();
        if (w <= 0) return;

        int targetCols = w >= 920 ? 4 : (w >= 560 ? 2 : 1);
        if (targetCols != currentKpiCols) {
            currentKpiCols = targetCols;
            int rows = targetCols == 4 ? 1 : 0;
            pnlKpis.setLayout(new GridLayout(rows, targetCols, 14, 14));
            pnlKpis.revalidate();
        }
    }

    public void refreshData() {
        List<Order> allPaid = service.getAllOrders().stream()
                .filter(Order::isRevenueCounted)
                .collect(Collectors.toList());

        int cash = 0;
        int nonCash = 0;
        for (Order o : allPaid) {
            if (Order.METODE_TUNAI.equalsIgnoreCase(o.getMetodeBayar())) cash += o.getTotalHarga();
            else nonCash += o.getTotalHarga();
        }
        int grandTotal = cash + nonCash;
        int txCount = allPaid.size();
        int avg = txCount > 0 ? grandTotal / txCount : 0;
        int cashPct = grandTotal > 0 ? (int) Math.round((cash * 100.0) / grandTotal) : 0;
        int nonCashPct = grandTotal > 0 ? (100 - cashPct) : 0;

        lblOmzetValue.setText(AppConfig.formatRupiah(grandTotal));
        lblOmzetSub.setText(txCount + " transaksi lunas");
        lblCashValue.setText(AppConfig.formatRupiah(cash));
        lblCashPct.setText(cashPct + "%");
        lblNonCashValue.setText(AppConfig.formatRupiah(nonCash));
        lblNonCashPct.setText(nonCashPct + "%");
        lblAvgValue.setText(AppConfig.formatRupiah(avg));

        displayedOrders = allPaid.stream()
                .filter(o -> "ALL".equals(methodFilter)
                        || (o.getMetodeBayar() != null && o.getMetodeBayar().equalsIgnoreCase(methodFilter)))
                .filter(o -> searchQuery.isEmpty()
                        || o.getKodeOrder().toLowerCase().contains(searchQuery)
                        || o.getNamaPelanggan().toLowerCase().contains(searchQuery))
                .collect(Collectors.toList());

        tableModel.setRowCount(0);
        for (Order o : displayedOrders) {
            tableModel.addRow(new Object[]{
                    o.getKodeOrder(),
                    AppConfig.formatDateTime(o.getPaidAt() != null ? o.getPaidAt() : o.getCreatedAt()),
                    o.getNamaPelanggan(),
                    o.getNamaKasir() != null ? o.getNamaKasir() : "-",
                    Order.SUMBER_KIOSK.equalsIgnoreCase(o.getSumberOrder()) ? "Pesan via App" : "Kasir",
                    o.getMetodeBayar() != null ? o.getMetodeBayar() : "-",
                    o.getStatusDisplayLabel(),
                    AppConfig.formatRupiah(o.getTotalHarga())
            });
        }
    }

    private void openSelectedReceipt() {
        int row = table.getSelectedRow();
        if (row < 0 || displayedOrders == null || row >= displayedOrders.size()) {
            JOptionPane.showMessageDialog(this, "Pilih satu transaksi dari tabel terlebih dahulu.");
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        new ReceiptDialog(owner, displayedOrders.get(row)).setVisible(true);
    }
}
