package com.pos.kasir.view.panel;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.*;
import com.pos.kasir.service.KasirService;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;
import com.pos.ui.components.WrapLayout;
import com.pos.kasir.view.components.CartItemPanel;
import com.pos.kasir.view.components.ProductCard;
import com.pos.kasir.view.dialog.PaymentDialog;
import com.pos.kasir.view.dialog.ReceiptDialog;
import com.pos.kasir.view.dialog.VariantDialog;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Panel utama input order manual Kasir (katalog responsif + keranjang pesanan).
 */
public class POSPanel extends JPanel {
    private final KasirService service = KasirService.getInstance();
    private final List<CartItemPanel> cartPanels = new ArrayList<>();
    private final List<JButton> categoryButtons = new ArrayList<>();

    private ScrollableWrapPanel gridProduk;
    private JPanel pnlCartItems;
    private JPanel pnlRight;
    private JTextField txtSearch;
    private JTextField txtCustomerName;
    private JLabel lblCustomerError;
    private JLabel lblItemCount;
    private JLabel lblTotal;
    private JButton btnPay;

    private Integer selectedCategoryId = null;
    private String searchQuery = "";

    public POSPanel() {
        setLayout(new BorderLayout());
        setBackground(POSTheme.BG_MAIN);
        initUI();
        refreshCatalog();

        service.addDataChangeListener(() -> SwingUtilities.invokeLater(this::refreshCatalog));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                if (w > 0 && pnlRight != null) {
                    int cartW = Math.max(280, Math.min(370, (int) (w * 0.32)));
                    pnlRight.setPreferredSize(new Dimension(cartW, 0));
                    pnlRight.revalidate();
                    gridProduk.revalidate();
                }
            }
        });
    }

    private void initUI() {
        // === KIRI: KATALOG MENU ===
        JPanel pnlLeft = new JPanel(new BorderLayout(0, 12));
        pnlLeft.setBackground(POSTheme.BG_MAIN);
        pnlLeft.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 14));

        // Header: Judul + Search Bar (pakai GridBagLayout agar tidak pernah bertumpuk)
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 10));
        pnlHeader.setOpaque(false);

        JPanel pnlTopRow = new JPanel(new GridBagLayout());
        pnlTopRow.setOpaque(false);

        JPanel pnlTitleGroup = new JPanel();
        pnlTitleGroup.setLayout(new BoxLayout(pnlTitleGroup, BoxLayout.Y_AXIS));
        pnlTitleGroup.setOpaque(false);
        JLabel lblTitle = new JLabel("Menu Fore Coffee");
        lblTitle.setFont(POSTheme.fontTitle(20));
        lblTitle.setForeground(POSTheme.ESPRESSO_DARK);
        JLabel lblSub = new JLabel("Pilih menu untuk kustomisasi ukuran & catatan");
        lblSub.setFont(POSTheme.fontRegular(12));
        lblSub.setForeground(POSTheme.TEXT_MUTED);
        pnlTitleGroup.add(lblTitle);
        pnlTitleGroup.add(lblSub);

        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari menu...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc:12; margin:6,12,6,12; borderWidth:1; borderColor:#E0E4DD");
        txtSearch.setPreferredSize(new Dimension(210, 38));
        txtSearch.setMinimumSize(new Dimension(140, 38));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST;
        pnlTopRow.add(pnlTitleGroup, gbc);

        gbc.gridx = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST; gbc.insets = new Insets(0, 12, 0, 0);
        pnlTopRow.add(txtSearch, gbc);

        // Category Filter Tabs
        ScrollableWrapPanel pnlTabs = new ScrollableWrapPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        pnlTabs.setOpaque(false);

        JButton btnAll = createCategoryBtn("Semua", null);
        categoryButtons.add(btnAll);
        pnlTabs.add(btnAll);

        for (Category cat : service.getActiveCategories()) {
            JButton btnCat = createCategoryBtn(cat.getNamaKategori(), cat.getIdCategory());
            categoryButtons.add(btnCat);
            pnlTabs.add(btnCat);
        }

        pnlHeader.add(pnlTopRow, BorderLayout.NORTH);
        pnlHeader.add(pnlTabs, BorderLayout.CENTER);
        pnlLeft.add(pnlHeader, BorderLayout.NORTH);

        // Product Grid dengan ScrollableWrapPanel agar otomatis wrap sesuai lebar viewport
        gridProduk = new ScrollableWrapPanel(new WrapLayout(FlowLayout.LEFT, 14, 14));
        gridProduk.setBackground(POSTheme.BG_MAIN);

        JScrollPane scrollCatalog = new JScrollPane(gridProduk);
        scrollCatalog.setBorder(BorderFactory.createEmptyBorder());
        scrollCatalog.getVerticalScrollBar().setUnitIncrement(18);
        scrollCatalog.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollCatalog.getViewport().setBackground(POSTheme.BG_MAIN);
        pnlLeft.add(scrollCatalog, BorderLayout.CENTER);

        // === KANAN: KERANJANG PESANAN ===
        pnlRight = new JPanel(new BorderLayout());
        pnlRight.setPreferredSize(new Dimension(340, 0));
        pnlRight.setBackground(POSTheme.CARD_BG);
        pnlRight.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, POSTheme.BORDER));

        JPanel pnlCartTop = new JPanel(new BorderLayout(0, 10));
        pnlCartTop.setBackground(POSTheme.CARD_BG);
        pnlCartTop.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, POSTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 18, 14, 18)
        ));

        JPanel pnlCartTitleRow = new JPanel(new BorderLayout());
        pnlCartTitleRow.setOpaque(false);
        JLabel lblCartTitle = new JLabel("Pesanan Baru");
        lblCartTitle.setFont(POSTheme.fontTitle(17));
        lblCartTitle.setForeground(POSTheme.ESPRESSO_DARK);

        JButton btnClear = new JButton("Kosongkan");
        btnClear.setFont(POSTheme.fontBold(11));
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClear.putClientProperty(FlatClientProperties.STYLE,
                "background:#FFF7F7; foreground:#B92D37; hoverBackground:#FCEDEE; pressedBackground:#F6D7DA; borderWidth:1; borderColor:#F1C8CC; arc:10; margin:5,12,5,12");
        btnClear.addActionListener(e -> clearCart());

        pnlCartTitleRow.add(lblCartTitle, BorderLayout.WEST);
        pnlCartTitleRow.add(btnClear, BorderLayout.EAST);

        JPanel pnlCustomerField = new JPanel();
        pnlCustomerField.setLayout(new BoxLayout(pnlCustomerField, BoxLayout.Y_AXIS));
        pnlCustomerField.setOpaque(false);

        JLabel lblCustCaption = new JLabel("Nama Pelanggan *");
        lblCustCaption.setFont(POSTheme.fontBold(12));
        lblCustCaption.setForeground(POSTheme.ESPRESSO_DARK);
        lblCustCaption.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtCustomerName = new JTextField();
        txtCustomerName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Wajib diisi (contoh: Budi)");
        txtCustomerName.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:6,12,6,12");
        txtCustomerName.setPreferredSize(new Dimension(0, 36));
        txtCustomerName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtCustomerName.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblCustomerError = new JLabel(" ");
        lblCustomerError.setFont(POSTheme.fontBold(11));
        lblCustomerError.setForeground(POSTheme.DANGER);
        lblCustomerError.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtCustomerName.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { clearCustomerError(); }
            @Override public void removeUpdate(DocumentEvent e) { clearCustomerError(); }
            @Override public void changedUpdate(DocumentEvent e) { clearCustomerError(); }
        });

        pnlCustomerField.add(lblCustCaption);
        pnlCustomerField.add(Box.createRigidArea(new Dimension(0, 4)));
        pnlCustomerField.add(txtCustomerName);
        pnlCustomerField.add(Box.createRigidArea(new Dimension(0, 3)));
        pnlCustomerField.add(lblCustomerError);

        pnlCartTop.add(pnlCartTitleRow, BorderLayout.NORTH);
        pnlCartTop.add(pnlCustomerField, BorderLayout.SOUTH);
        pnlRight.add(pnlCartTop, BorderLayout.NORTH);

        pnlCartItems = new JPanel();
        pnlCartItems.setLayout(new BoxLayout(pnlCartItems, BoxLayout.Y_AXIS));
        pnlCartItems.setBackground(POSTheme.CARD_BG);
        pnlCartItems.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        JScrollPane scrollCart = new JScrollPane(pnlCartItems);
        scrollCart.setBorder(BorderFactory.createEmptyBorder());
        scrollCart.getVerticalScrollBar().setUnitIncrement(16);
        scrollCart.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollCart.getViewport().setBackground(POSTheme.CARD_BG);
        pnlRight.add(scrollCart, BorderLayout.CENTER);

        JPanel pnlCheckout = new JPanel(new BorderLayout(0, 12));
        pnlCheckout.setBackground(POSTheme.CARD_BG);
        pnlCheckout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, POSTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 18, 18, 18)
        ));

        JPanel pnlSummary = new JPanel(new GridLayout(2, 1, 0, 6));
        pnlSummary.setOpaque(false);

        JPanel rowQty = new JPanel(new BorderLayout());
        rowQty.setOpaque(false);
        JLabel l1 = new JLabel("Total Item");
        l1.setFont(POSTheme.fontRegular(13));
        l1.setForeground(POSTheme.TEXT_MUTED);
        lblItemCount = new JLabel("0 item");
        lblItemCount.setFont(POSTheme.fontBold(13));
        lblItemCount.setForeground(POSTheme.TEXT_TITLE);
        rowQty.add(l1, BorderLayout.WEST);
        rowQty.add(lblItemCount, BorderLayout.EAST);

        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        JLabel l2 = new JLabel("Total Tagihan");
        l2.setFont(POSTheme.fontBold(14));
        l2.setForeground(POSTheme.ESPRESSO_DARK);
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(POSTheme.fontTitle(19));
        lblTotal.setForeground(POSTheme.GREEN_PRIMARY);
        rowTotal.add(l2, BorderLayout.WEST);
        rowTotal.add(lblTotal, BorderLayout.EAST);

        pnlSummary.add(rowQty);
        pnlSummary.add(rowTotal);

        btnPay = new JButton("Proses Pembayaran");
        btnPay.setPreferredSize(new Dimension(0, 46));
        btnPay.setFont(POSTheme.fontBold(14));
        btnPay.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPay.setEnabled(false);
        btnPay.putClientProperty(FlatClientProperties.STYLE, "background:#E0E4DD; foreground:#8C918C; borderWidth:0; arc:12");
        btnPay.addActionListener(e -> processPayment());

        pnlCheckout.add(pnlSummary, BorderLayout.NORTH);
        pnlCheckout.add(btnPay, BorderLayout.SOUTH);
        pnlRight.add(pnlCheckout, BorderLayout.SOUTH);

        add(pnlLeft, BorderLayout.CENTER);
        add(pnlRight, BorderLayout.EAST);
        updateCategoryButtonStyles();
    }

    private JButton createCategoryBtn(String text, Integer catId) {
        JButton btn = new JButton(text);
        btn.setFont(POSTheme.fontBold(12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("catId", catId);
        btn.addActionListener(e -> {
            selectedCategoryId = catId;
            updateCategoryButtonStyles();
            refreshCatalog();
        });
        return btn;
    }

    private void updateCategoryButtonStyles() {
        for (JButton btn : categoryButtons) {
            Integer catId = (Integer) btn.getClientProperty("catId");
            boolean active = Objects.equals(catId, selectedCategoryId);
            if (active) {
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "background:#135428; foreground:#FFFFFF; hoverBackground:#1D6A36; pressedBackground:#0E401E; arc:16; borderWidth:0; margin:6,14,6,14");
            } else {
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "background:#FFFFFF; foreground:#2D2424; hoverBackground:#EBF3ED; hoverForeground:#135428; pressedBackground:#DCEADF; arc:16; borderWidth:1; borderColor:#E0E4DD; margin:6,14,6,14");
            }
        }
    }

    private void onSearchChanged() {
        searchQuery = txtSearch.getText().trim().toLowerCase();
        refreshCatalog();
    }

    public void refreshCatalog() {
        gridProduk.removeAll();
        for (Product p : service.getAllProducts()) {
            boolean matchesCat = (selectedCategoryId == null || p.getIdCategory() == selectedCategoryId);
            boolean matchesSearch = searchQuery.isEmpty()
                    || p.getNamaProduk().toLowerCase().contains(searchQuery)
                    || (p.getDeskripsi() != null && p.getDeskripsi().toLowerCase().contains(searchQuery));
            if (matchesCat && matchesSearch) {
                gridProduk.add(new ProductCard(p, this::openVariantDialog));
            }
        }
        gridProduk.revalidate();
        gridProduk.repaint();
    }

    private void openVariantDialog(Product p) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        VariantDialog dialog = new VariantDialog(owner, p);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) return;

        ProductVariant variant = dialog.getSelectedVariant();
        int qty = dialog.getQty();
        String note = dialog.getCustomNote();

        for (CartItemPanel cip : cartPanels) {
            OrderItem existing = cip.getOrderItem();
            if (Objects.equals(existing.getIdVariant(), variant.getIdVariant())
                    && Objects.equals(existing.getCatatanKustom(), note)) {
                existing.setQty(existing.getQty() + qty);
                cip.refresh();
                updateTotals();
                return;
            }
        }

        OrderItem newItem = new OrderItem(
                0, 0, p.getIdProduct(), variant.getIdVariant(),
                p.getNamaProduk(), variant.getUkuran(), variant.getHarga(), qty, note
        );
        CartItemPanel row = new CartItemPanel(newItem, this::updateTotals, this::removeCartItem);
        cartPanels.add(row);
        pnlCartItems.add(row);
        pnlCartItems.revalidate();
        pnlCartItems.repaint();
        updateTotals();
    }

    private void removeCartItem(CartItemPanel row) {
        cartPanels.remove(row);
        pnlCartItems.remove(row);
        pnlCartItems.revalidate();
        pnlCartItems.repaint();
        updateTotals();
    }

    private void clearCart() {
        cartPanels.clear();
        pnlCartItems.removeAll();
        pnlCartItems.revalidate();
        pnlCartItems.repaint();
        txtCustomerName.setText("");
        clearCustomerError();
        updateTotals();
    }

    private void updateTotals() {
        int totalQty = 0;
        int totalHarga = 0;
        for (CartItemPanel cip : cartPanels) {
            totalQty += cip.getOrderItem().getQty();
            totalHarga += cip.getOrderItem().getSubtotal();
        }
        lblItemCount.setText(totalQty + " item");
        lblTotal.setText(AppConfig.formatRupiah(totalHarga));

        boolean hasItems = totalHarga > 0;
        btnPay.setEnabled(hasItems);
        if (hasItems) {
            btnPay.putClientProperty(FlatClientProperties.STYLE,
                    "background:#135428; foreground:#FFFFFF; hoverBackground:#1D6A36; pressedBackground:#0E401E; borderWidth:0; arc:12");
        } else {
            btnPay.putClientProperty(FlatClientProperties.STYLE,
                    "background:#E0E4DD; foreground:#8C918C; borderWidth:0; arc:12");
        }
    }

    private void clearCustomerError() {
        if (lblCustomerError != null) {
            lblCustomerError.setText(" ");
        }
        if (txtCustomerName != null) {
            txtCustomerName.putClientProperty(FlatClientProperties.OUTLINE, null);
        }
    }

    private void processPayment() {
        int total = cartPanels.stream().mapToInt(c -> c.getOrderItem().getSubtotal()).sum();
        if (total <= 0) return;

        String customer = txtCustomerName.getText().trim();
        if (customer.isEmpty()) {
            lblCustomerError.setText("Nama pelanggan wajib diisi sebelum pembayaran.");
            txtCustomerName.putClientProperty(FlatClientProperties.OUTLINE, "error");
            txtCustomerName.requestFocusInWindow();
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        PaymentDialog dlg = new PaymentDialog(owner, "Order Kasir • " + customer, total);
        dlg.setVisible(true);
        if (!dlg.isSuccess()) return;

        List<OrderItem> items = new ArrayList<>();
        for (CartItemPanel cip : cartPanels) {
            items.add(cip.getOrderItem());
        }
        Order created = service.createKasirOrderAndPay(customer, items, dlg.getSelectedMethod(), dlg.getUangBayar());
        clearCart();

        new ReceiptDialog(owner, created).setVisible(true);
    }

    /**
     * JPanel yang mengikuti lebar JViewport agar WrapLayout otomatis membungkus baris saat jendela dipersempit.
     */
    private static class ScrollableWrapPanel extends JPanel implements Scrollable {
        ScrollableWrapPanel(LayoutManager layout) {
            super(layout);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) { return 60; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
