package com.pos.kiosk;

import com.pos.core.dao.LocalDataStore;
import com.pos.kiosk.service.KioskService;
import com.pos.kiosk.service.KioskService.*;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.color.ColorSpace;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import com.pos.ui.components.WrapLayout;
import com.pos.ui.theme.POSTheme;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class KioskApp extends JFrame {

    private static final Color BG_CANVAS = new Color(246, 245, 240); // Warm Oat Linen #F6F5F0
    private static final Color BG_SURFACE = Color.WHITE; // Pure Surface #FFFFFF
    private static final Color BG_DISABLED = new Color(238, 236, 230); // Muted Linen #EEECE6
    private static final Color FORE_GREEN = new Color(19, 86, 33); // Deep Botanical Green #135621
    private static final Color FORE_GREEN_HOVER = new Color(47, 112, 32); // Vibrant Leaf Green #2F7020
    private static final Color FORE_GREEN_DARK = new Color(48, 86, 29); // Moss Olive Green #30561D
    private static final Color FORE_SAGE = new Color(233, 241, 232); // Soft Botanical Tint #E9F1E8
    private static final Color FORE_SAGE_BORDER = new Color(189, 212, 187); // Botanical Border #BDD4BB
    private static final Color ACCENT_TEAL = new Color(13, 69, 92); // Deep Ocean Teal #0D455C
    private static final Color ACCENT_TEAL_BG = new Color(225, 238, 243); // Soft Teal Tint #E1EEF3
    private static final Color TEXT_PRIMARY = new Color(41, 31, 30); // Dark Espresso #291F1E
    private static final Color TEXT_SECONDARY = new Color(108, 100, 96); // Muted Espresso Stone #6C6460
    private static final Color BORDER_HAIRLINE = new Color(224, 221, 214); // Warm Hairline #E0DDD6
    private static final Color AMBER_BG = new Color(254, 243, 199); // UNPAID / Low Stock BG
    private static final Color AMBER_FG = new Color(161, 74, 10); // Warm Roast Amber
    private static final Color CRIMSON_BG = new Color(253, 232, 232); // Sold Out / Cancelled BG
    private static final Color CRIMSON_FG = new Color(165, 36, 36); // Muted Crimson

    private static final String FONT_FAMILY = "Segoe UI";
    private static final String CARD_MENU = "MENU";
    private static final String CARD_STATUS = "STATUS";
    private static final String MENU_SEARCH_HINT = "Cari menu kopi, non-kopi, atau pastry...";
    private static final String ORDER_SEARCH_HINT = "Cari kode order (cth: FR-1001)";

    private final KioskService service = new KioskService();
    private Category activeCategory = Category.SEMUA;
    private OrderType selectedOrderType = OrderType.DINE_IN;
    private String selectedOrderCode = null;

    private CardLayout mainCards;
    private JPanel mainContentPanel;
    private ForeButton navMenuBtn;
    private ForeButton navStatusBtn;

    private final List<ForeButton> categoryButtons = new ArrayList<>();
    private JTextField searchField;
    private JPanel menuGridPanel;

    private JLabel cartCountLabel;
    private ForeButton dineInBtn;
    private ForeButton takeAwayBtn;
    private JTextField customerNameField;
    private JPanel tableInputRow;
    private JTextField tableNumberField;
    private JPanel cartItemsContainer;
    private JLabel subtotalValueLabel;
    private JLabel taxValueLabel;
    private JLabel totalValueLabel;
    private RoundedPanel cartErrorBanner;
    private JLabel cartErrorLabel;
    private ForeButton checkoutBtn;

    private JTextField orderSearchField;
    private JScrollPane orderListScroll;
    private JPanel orderListContainer;
    private JPanel orderDetailContainer;

    public KioskApp() {
        setupFrame();
        refreshAllViews();
        service.addDataChangeListener(() -> SwingUtilities.invokeLater(() -> {
            refreshAllViews();
            refreshOrderStatusScreen();
        }));
        new Timer(5000, e -> {
            if (isShowing()) {
                refreshAllViews();
                refreshOrderStatusScreen();
            }
        }).start();
    }

    private void setupFrame() {
        setTitle("FORE COFFEE — Self-Order Kiosk");
        setSize(1180, 760);
        setMinimumSize(new Dimension(1020, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_CANVAS);
        setLayout(new BorderLayout());
        BufferedImage appIcon = loadLogoImage("fore_mark.png");
        if (appIcon != null) {
            setIconImage(appIcon);
        }

        add(buildTopHeader(), BorderLayout.NORTH);

        mainCards = new CardLayout();
        mainContentPanel = new JPanel(mainCards);
        mainContentPanel.setBackground(BG_CANVAS);
        mainContentPanel.add(buildMenuKioskView(), CARD_MENU);
        mainContentPanel.add(buildOrderStatusView(), CARD_STATUS);

        add(mainContentPanel, BorderLayout.CENTER);
        applyModernScrollbars(getContentPane());
        switchScreen(CARD_MENU);
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_SURFACE);
        header.setPreferredSize(new Dimension(0, 72));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, FORE_GREEN),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE),
                        BorderFactory.createEmptyBorder(11, 24, 11, 24))));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);
        brandPanel.add(new ForeBrandMark());

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);

        JLabel brandTitle = new JLabel("FORE COFFEE");
        brandTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        brandTitle.setForeground(TEXT_PRIMARY);

        JLabel brandSub = new JLabel("Self-Order Kiosk");
        brandSub.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        brandSub.setForeground(ACCENT_TEAL);

        titleStack.add(brandTitle);
        titleStack.add(brandSub);
        brandPanel.add(titleStack);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        navPanel.setOpaque(false);

        navMenuBtn = ForeButton.primary("Katalog Menu", 13);
        navMenuBtn.setPreferredSize(new Dimension(132, 38));
        navMenuBtn.addActionListener(e -> switchScreen(CARD_MENU));

        navStatusBtn = ForeButton.outline("Status Pesanan", 13);
        navStatusBtn.setPreferredSize(new Dimension(168, 38));
        navStatusBtn.addActionListener(e -> {
            refreshOrderStatusScreen();
            switchScreen(CARD_STATUS);
        });

        navPanel.add(navMenuBtn);
        navPanel.add(navStatusBtn);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(navPanel, BorderLayout.EAST);
        return header;
    }

    private void switchScreen(String cardName) {
        mainCards.show(mainContentPanel, cardName);
        boolean isMenu = CARD_MENU.equals(cardName);
        navMenuBtn.setStyle(isMenu ? ForeButton.Style.PRIMARY : ForeButton.Style.OUTLINE);
        navStatusBtn.setStyle(isMenu ? ForeButton.Style.OUTLINE : ForeButton.Style.PRIMARY);
    }

    private JPanel buildMenuKioskView() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);

        JPanel catalogArea = new JPanel(new BorderLayout(0, 14));
        catalogArea.setBackground(BG_CANVAS);
        catalogArea.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 18));

        catalogArea.add(buildFilterBar(), BorderLayout.NORTH);

        menuGridPanel = new JPanel(new GridLayout(0, 2, 14, 14));
        menuGridPanel.setBackground(BG_CANVAS);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(BG_CANVAS);
        gridWrapper.add(menuGridPanel, BorderLayout.NORTH);

        JScrollPane menuScroll = new JScrollPane(gridWrapper);
        menuScroll.setBorder(BorderFactory.createEmptyBorder());
        menuScroll.getViewport().setBackground(BG_CANVAS);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);
        catalogArea.add(menuScroll, BorderLayout.CENTER);

        JPanel cartSidebar = buildCartSidebar();

        root.add(catalogArea, BorderLayout.CENTER);
        root.add(cartSidebar, BorderLayout.EAST);
        return root;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(0, 10));
        bar.setOpaque(false);

        RoundedPanel searchBox = new RoundedPanel(10, BG_SURFACE, BORDER_HAIRLINE);
        searchBox.setLayout(new BorderLayout(8, 0));
        searchBox.setPreferredSize(new Dimension(0, 42));
        searchBox.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 8));

        searchField = new JTextField(MENU_SEARCH_HINT);
        searchField.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        searchField.setForeground(TEXT_SECONDARY);
        searchField.setBackground(BG_SURFACE);
        searchField.setCaretColor(FORE_GREEN);
        searchField.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        JButton clearSearchBtn = new JButton("Hapus");
        clearSearchBtn.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        clearSearchBtn.setForeground(TEXT_SECONDARY);
        clearSearchBtn.setBorderPainted(false);
        clearSearchBtn.setContentAreaFilled(false);
        clearSearchBtn.setFocusPainted(false);
        clearSearchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearSearchBtn.setVisible(false);
        clearSearchBtn.addActionListener(e -> {
            resetPlaceholderField(searchField, MENU_SEARCH_HINT);
            clearSearchBtn.setVisible(false);
            refreshMenuGrid();
        });

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                searchBox.setBorderColor(FORE_GREEN);
                if (MENU_SEARCH_HINT.equals(searchField.getText())) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                searchBox.setBorderColor(BORDER_HAIRLINE);
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setText(MENU_SEARCH_HINT);
                    searchField.setForeground(TEXT_SECONDARY);
                    clearSearchBtn.setVisible(false);
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void onChange() {
                String current = getActualText(searchField, MENU_SEARCH_HINT);
                clearSearchBtn.setVisible(!current.isEmpty());
                refreshMenuGrid();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                onChange();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onChange();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onChange();
            }
        });

        searchBox.add(new SearchIcon(), BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);
        searchBox.add(clearSearchBtn, BorderLayout.EAST);

        JPanel catRow = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        catRow.setOpaque(false);

        categoryButtons.clear();
        for (Category cat : Category.values()) {
            ForeButton btn = (cat == activeCategory)
                    ? ForeButton.primary(cat.getLabel(), 12)
                    : ForeButton.outline(cat.getLabel(), 12);
            btn.putClientProperty("category", cat);
            int width = switch (cat) {
                case SEMUA ->
                    82;
                case SIGNATURE ->
                    128;
                case NON_COFFEE ->
                    104;
                default ->
                    90;
            };
            btn.setPreferredSize(new Dimension(width, 34));
            btn.addActionListener(e -> {
                activeCategory = cat;
                updateCategoryPillStyles();
                refreshMenuGrid();
            });
            categoryButtons.add(btn);
            catRow.add(btn);
        }

        bar.add(searchBox, BorderLayout.NORTH);
        bar.add(catRow, BorderLayout.CENTER);
        return bar;
    }

    private void updateCategoryPillStyles() {
        for (ForeButton btn : categoryButtons) {
            Category cat = (Category) btn.getClientProperty("category");
            btn.setStyle(cat == activeCategory ? ForeButton.Style.PRIMARY : ForeButton.Style.OUTLINE);
        }
    }

    private void refreshMenuGrid() {
        menuGridPanel.removeAll();
        String query = getActualText(searchField, MENU_SEARCH_HINT);
        List<MenuItem> filtered = service.filterMenu(activeCategory, query);

        if (filtered.isEmpty()) {
            JPanel emptyBox = new JPanel(new BorderLayout());
            emptyBox.setBackground(BG_CANVAS);
            emptyBox.setBorder(BorderFactory.createEmptyBorder(48, 12, 12, 12));
            JLabel msg = new JLabel("Menu tidak ditemukan untuk pencarian tersebut.", SwingConstants.CENTER);
            msg.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
            msg.setForeground(TEXT_SECONDARY);
            emptyBox.add(msg, BorderLayout.CENTER);
            menuGridPanel.setLayout(new BorderLayout());
            menuGridPanel.add(emptyBox, BorderLayout.NORTH);
        } else {
            menuGridPanel.setLayout(new GridLayout(0, 2, 14, 14));
            for (MenuItem item : filtered) {
                menuGridPanel.add(createMenuCard(item));
            }
        }

        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private JPanel createMenuCard(MenuItem item) {
        int remaining = service.getRemainingAvailableStock(item);
        boolean soldOut = item.getStock() <= 0;
        boolean maxedInCart = !soldOut && remaining <= 0;

        RoundedPanel card = new RoundedPanel(12, soldOut ? BG_DISABLED : BG_SURFACE, BORDER_HAIRLINE);
        card.setLayout(new BorderLayout(12, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        MenuThumbnail thumb = new MenuThumbnail(item, soldOut, 86);
        topRow.add(thumb, BorderLayout.WEST);

        JPanel infoCol = new JPanel();
        infoCol.setLayout(new BoxLayout(infoCol, BoxLayout.Y_AXIS));
        infoCol.setOpaque(false);

        JLabel catLabel = new JLabel(item.getCategory().getLabel().toUpperCase());
        catLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        catLabel.setForeground(soldOut ? TEXT_SECONDARY : FORE_GREEN);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        nameLabel.setForeground(soldOut ? TEXT_SECONDARY : TEXT_PRIMARY);

        JLabel descLabel = new JLabel("<html><body style='width:148px'>" + item.getDescription() + "</body></html>");
        descLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        descLabel.setForeground(TEXT_SECONDARY);

        infoCol.add(catLabel);
        infoCol.add(Box.createVerticalStrut(2));
        infoCol.add(nameLabel);
        infoCol.add(Box.createVerticalStrut(4));
        infoCol.add(descLabel);

        topRow.add(infoCol, BorderLayout.CENTER);
        card.add(topRow, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new BorderLayout(8, 0));
        bottomRow.setOpaque(false);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel priceStockPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        priceStockPanel.setOpaque(false);

        JLabel priceLabel = new JLabel(KioskService.formatRupiah(item.getBasePrice()));
        priceLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        priceLabel.setForeground(soldOut ? TEXT_SECONDARY : TEXT_PRIMARY);
        priceStockPanel.add(priceLabel);

        StatusBadge stockBadge;
        if (soldOut) {
            stockBadge = new StatusBadge("STOK HABIS", CRIMSON_BG, CRIMSON_FG);
        } else if (maxedInCart) {
            stockBadge = new StatusBadge("MAKS. DI KERANJANG", AMBER_BG, AMBER_FG);
        } else if (remaining <= 3) {
            stockBadge = new StatusBadge("Sisa " + remaining, AMBER_BG, AMBER_FG);
        } else {
            stockBadge = new StatusBadge("Stok " + remaining, FORE_SAGE, FORE_GREEN);
        }
        priceStockPanel.add(stockBadge);

        ForeButton addBtn;
        if (soldOut) {
            addBtn = ForeButton.disabled("Habis", 12);
            addBtn.setEnabled(false);
        } else if (maxedInCart) {
            addBtn = ForeButton.disabled("Penuh", 12);
            addBtn.setEnabled(false);
        } else {
            addBtn = ForeButton.softSage("+ Pilih", 12);
            addBtn.addActionListener(e -> openCustomizeDialog(item));
        }
        addBtn.setPreferredSize(new Dimension(82, 32));

        bottomRow.add(priceStockPanel, BorderLayout.CENTER);
        bottomRow.add(addBtn, BorderLayout.EAST);
        card.add(bottomRow, BorderLayout.SOUTH);

        if (!soldOut && !maxedInCart) {
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBorderColor(FORE_GREEN);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBorderColor(BORDER_HAIRLINE);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    openCustomizeDialog(item);
                }
            });
        }

        return card;
    }

    private void openCustomizeDialog(MenuItem item) {
        int remainingStock = service.getRemainingAvailableStock(item);
        if (item.getStock() <= 0 || remainingStock <= 0) {
            showValidationError("Stok \"" + item.getName() + "\" tidak tersedia lagi.");
            return;
        }

        JDialog dialog = new JDialog(this, "Kustomisasi Pesanan", true);
        dialog.setSize(485, item.isBeverage() ? 615 : 430);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_SURFACE);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(BG_SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        MenuThumbnail modalThumb = new MenuThumbnail(item, false, 56);

        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setOpaque(false);

        JLabel title = new JLabel(item.getName());
        title.setFont(new Font(FONT_FAMILY, Font.BOLD, 17));
        title.setForeground(TEXT_PRIMARY);

        JLabel sub = new JLabel(KioskService.formatRupiah(item.getBasePrice())
                + "  •  Tersedia " + remainingStock + " porsi");
        sub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        sub.setForeground(FORE_GREEN);

        headerText.add(title);
        headerText.add(Box.createVerticalStrut(3));
        headerText.add(sub);

        header.add(modalThumb, BorderLayout.WEST);
        header.add(headerText, BorderLayout.CENTER);
        dialog.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        final String[] sizeChoice = { "Regular" };
        final String[] tempChoice = { "Iced" };
        final String[] iceChoice = { "Normal Ice" };
        final String[] sugarChoice = { "Normal Sugar" };
        final String[] servingChoice = { "Dihangatkan" };
        final int[] qtyState = { 1 };

        JCheckBox chkEspresso = createCleanCheckBox("Extra Shot Espresso (+Rp 5.000)");
        JCheckBox chkOatMilk = createCleanCheckBox("Ganti Oat Milk (+Rp 7.000)");
        JTextField noteField = createStyledTextField("Contoh: tanpa sedotan, kurang manis...");

        ForeButton ctaBtn = ForeButton.primary("", 13);
        JLabel qtyValueLabel = new JLabel("1", SwingConstants.CENTER);

        Runnable updateLiveTotal = () -> {
            ItemCustomization draft = new ItemCustomization(
                    sizeChoice[0], tempChoice[0],
                    "Hot".equals(tempChoice[0]) ? "N/A" : iceChoice[0],
                    sugarChoice[0], chkEspresso.isSelected(), chkOatMilk.isSelected(),
                    servingChoice[0], noteField.getText());
            int totalPrice = draft.calculateUnitPrice(item) * qtyState[0];
            ctaBtn.setText("Tambah ke Keranjang  •  " + KioskService.formatRupiah(totalPrice));
        };

        if (item.isBeverage()) {
            body.add(createSectionLabel("Ukuran Gelas"));
            body.add(Box.createVerticalStrut(6));
            body.add(createOptionRow(
                    new String[] { "Regular", "Large (+6rb)" },
                    new String[] { "Regular", "Large" },
                    sizeChoice, null, updateLiveTotal));
            body.add(Box.createVerticalStrut(12));

            JPanel iceSection = new JPanel();
            iceSection.setLayout(new BoxLayout(iceSection, BoxLayout.Y_AXIS));
            iceSection.setOpaque(false);
            iceSection.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel iceTitle = createSectionLabel("Takaran Es");
            JPanel iceOptionsRow = createOptionRow(
                    new String[] { "Normal Ice", "Less Ice", "No Ice" },
                    new String[] { "Normal Ice", "Less Ice", "No Ice" },
                    iceChoice, null, updateLiveTotal);
            iceSection.add(iceTitle);
            iceSection.add(Box.createVerticalStrut(6));
            iceSection.add(iceOptionsRow);

            body.add(createSectionLabel("Penyajian Suhu"));
            body.add(Box.createVerticalStrut(6));
            body.add(createOptionRow(
                    new String[] { "Iced", "Hot" },
                    new String[] { "Iced", "Hot" },
                    tempChoice,
                    chosen -> {
                        boolean isIced = "Iced".equals(chosen);
                        setContainerEnabled(iceOptionsRow, isIced);
                        iceTitle.setForeground(isIced ? TEXT_PRIMARY : TEXT_SECONDARY);
                    },
                    updateLiveTotal));
            body.add(Box.createVerticalStrut(12));
            body.add(iceSection);
            body.add(Box.createVerticalStrut(12));

            body.add(createSectionLabel("Tingkat Kemanisan"));
            body.add(Box.createVerticalStrut(6));
            body.add(createOptionRow(
                    new String[] { "Normal Sugar", "Less Sugar", "No Sugar" },
                    new String[] { "Normal Sugar", "Less Sugar", "No Sugar" },
                    sugarChoice, null, updateLiveTotal));
            body.add(Box.createVerticalStrut(12));

            body.add(createSectionLabel("Tambahan (Opsional)"));
            body.add(Box.createVerticalStrut(6));
            chkEspresso.addActionListener(e -> updateLiveTotal.run());
            chkOatMilk.addActionListener(e -> updateLiveTotal.run());
            body.add(chkEspresso);
            body.add(Box.createVerticalStrut(6));
            body.add(chkOatMilk);
            body.add(Box.createVerticalStrut(12));
        } else {
            body.add(createSectionLabel("Opsi Penyajian Pastry"));
            body.add(Box.createVerticalStrut(6));
            body.add(createOptionRow(
                    new String[] { "Dihangatkan", "Suhu Ruang" },
                    new String[] { "Dihangatkan", "Suhu Ruang" },
                    servingChoice, null, updateLiveTotal));
            body.add(Box.createVerticalStrut(14));
        }

        body.add(createSectionLabel("Catatan Khusus (Maks. 60 karakter)"));
        body.add(Box.createVerticalStrut(6));
        noteField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        noteField.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(noteField);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(bodyScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(BG_SURFACE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        JPanel qtyStepper = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        qtyStepper.setOpaque(false);
        ForeButton minusBtn = ForeButton.outline("-", 14);
        minusBtn.setPreferredSize(new Dimension(36, 38));
        qtyValueLabel.setPreferredSize(new Dimension(28, 38));
        qtyValueLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        ForeButton plusBtn = ForeButton.outline("+", 14);
        plusBtn.setPreferredSize(new Dimension(36, 38));

        minusBtn.addActionListener(e -> {
            if (qtyState[0] > 1) {
                qtyState[0]--;
                qtyValueLabel.setText(String.valueOf(qtyState[0]));
                updateLiveTotal.run();
            }
        });
        plusBtn.addActionListener(e -> {
            if (qtyState[0] < remainingStock) {
                qtyState[0]++;
                qtyValueLabel.setText(String.valueOf(qtyState[0]));
                updateLiveTotal.run();
            } else {
                showValidationError("Maksimal stok tersedia hanya " + remainingStock + " porsi.");
            }
        });

        qtyStepper.add(minusBtn);
        qtyStepper.add(qtyValueLabel);
        qtyStepper.add(plusBtn);

        ctaBtn.setPreferredSize(new Dimension(0, 40));
        ctaBtn.addActionListener(e -> {
            String noteText = getActualText(noteField, "Contoh: tanpa sedotan, kurang manis...");
            ItemCustomization cust = new ItemCustomization(
                    sizeChoice[0],
                    tempChoice[0],
                    "Hot".equals(tempChoice[0]) ? "N/A" : iceChoice[0],
                    sugarChoice[0],
                    chkEspresso.isSelected(),
                    chkOatMilk.isSelected(),
                    servingChoice[0],
                    noteText);
            ValidationResult<CartItem> res = service.addToCart(item, cust, qtyState[0]);
            if (!res.isValid()) {
                showValidationError(res.getMessage());
                return;
            }
            dialog.dispose();
            refreshAllViews();
        });

        updateLiveTotal.run();
        footer.add(qtyStepper, BorderLayout.WEST);
        footer.add(ctaBtn, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);

        applyModernScrollbars(dialog.getContentPane());
        dialog.setVisible(true);
    }

    private JPanel createOptionRow(
            String[] labels,
            String[] values,
            String[] targetHolder,
            java.util.function.Consumer<String> onSelect,
            Runnable onChange) {
        JPanel row = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup group = new ButtonGroup();
        List<ModernOptionChip> chips = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            final String val = values[i];
            ModernOptionChip chip = new ModernOptionChip(labels[i], i == 0);
            chip.addActionListener(e -> {
                targetHolder[0] = val;
                if (onSelect != null) {
                    onSelect.accept(val);
                }
                for (ModernOptionChip c : chips) {
                    c.repaint();
                }
                onChange.run();
            });
            group.add(chip);
            chips.add(chip);
            row.add(chip);
        }
        return row;
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JCheckBox createCleanCheckBox(String text) {
        ModernCheckChip cb = new ModernCheckChip(text);
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        return cb;
    }

    private void setContainerEnabled(JComponent container, boolean enabled) {
        for (Component comp : container.getComponents()) {
            comp.setEnabled(enabled);
        }
    }

    private JPanel buildCartSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BG_SURFACE);
        sidebar.setPreferredSize(new Dimension(385, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_HAIRLINE));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(BG_SURFACE);
        topSection.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(18, 20, 14, 20)));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftTitle.setOpaque(false);
        JLabel cartTitle = new JLabel("Keranjang");
        cartTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        cartTitle.setForeground(TEXT_PRIMARY);

        cartCountLabel = new JLabel("0 item");
        cartCountLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        cartCountLabel.setForeground(TEXT_SECONDARY);
        leftTitle.add(cartTitle);
        leftTitle.add(cartCountLabel);

        JButton clearCartBtn = new JButton("Kosongkan");
        clearCartBtn.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        clearCartBtn.setForeground(CRIMSON_FG);
        clearCartBtn.setBorderPainted(false);
        clearCartBtn.setContentAreaFilled(false);
        clearCartBtn.setFocusPainted(false);
        clearCartBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearCartBtn.addActionListener(e -> {
            if (!service.getCart().isEmpty()) {
                service.clearCart();
                refreshAllViews();
            }
        });

        titleRow.add(leftTitle, BorderLayout.WEST);
        titleRow.add(clearCartBtn, BorderLayout.EAST);

        JPanel typeToggle = new JPanel(new GridLayout(1, 2, 8, 0));
        typeToggle.setOpaque(false);
        typeToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        typeToggle.setAlignmentX(Component.LEFT_ALIGNMENT);

        dineInBtn = ForeButton.primary("Dine In", 12);
        takeAwayBtn = ForeButton.outline("Take Away", 12);
        dineInBtn.addActionListener(e -> setOrderType(OrderType.DINE_IN));
        takeAwayBtn.addActionListener(e -> setOrderType(OrderType.TAKE_AWAY));
        typeToggle.add(dineInBtn);
        typeToggle.add(takeAwayBtn);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 2, 0);

        JLabel lblNama = new JLabel("Nama Pemesan *");
        lblNama.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblNama.setForeground(TEXT_SECONDARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        formGrid.add(lblNama, gbc);

        customerNameField = createStyledTextField("Masukkan nama Anda...");
        customerNameField.setPreferredSize(new Dimension(0, 34));
        attachClearErrorListener(customerNameField);
        gbc.gridy = 1;
        formGrid.add(customerNameField, gbc);

        tableInputRow = new JPanel(new BorderLayout(0, 4));
        tableInputRow.setOpaque(false);
        JLabel lblMeja = new JLabel("Nomor Meja (1 - 50) *");
        lblMeja.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblMeja.setForeground(TEXT_SECONDARY);
        tableNumberField = createStyledTextField("Cth: 08");
        tableNumberField.setPreferredSize(new Dimension(0, 34));
        attachClearErrorListener(tableNumberField);
        tableInputRow.add(lblMeja, BorderLayout.NORTH);
        tableInputRow.add(tableNumberField, BorderLayout.CENTER);

        gbc.gridy = 2;
        gbc.insets = new Insets(8, 0, 0, 0);
        formGrid.add(tableInputRow, gbc);

        topSection.add(titleRow);
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(typeToggle);
        topSection.add(Box.createVerticalStrut(10));
        topSection.add(formGrid);

        sidebar.add(topSection, BorderLayout.NORTH);

        cartItemsContainer = new JPanel();
        cartItemsContainer.setLayout(new BoxLayout(cartItemsContainer, BoxLayout.Y_AXIS));
        cartItemsContainer.setBackground(BG_SURFACE);

        JPanel cartScrollWrapper = new JPanel(new BorderLayout());
        cartScrollWrapper.setBackground(BG_SURFACE);
        cartScrollWrapper.add(cartItemsContainer, BorderLayout.NORTH);

        JScrollPane cartScroll = new JScrollPane(cartScrollWrapper);
        cartScroll.setBorder(BorderFactory.createEmptyBorder());
        cartScroll.getViewport().setBackground(BG_SURFACE);
        cartScroll.getVerticalScrollBar().setUnitIncrement(16);
        sidebar.add(cartScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(BG_SURFACE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(14, 20, 18, 20)));

        subtotalValueLabel = new JLabel("Rp 0");
        taxValueLabel = new JLabel("Rp 0");
        totalValueLabel = new JLabel("Rp 0");

        footer.add(createSummaryRow("Subtotal", subtotalValueLabel, false));
        footer.add(Box.createVerticalStrut(4));
        footer.add(createSummaryRow("PB1 (10%)", taxValueLabel, false));
        footer.add(Box.createVerticalStrut(8));
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_HAIRLINE);
        footer.add(sep);
        footer.add(Box.createVerticalStrut(8));
        footer.add(createSummaryRow("Total Pembayaran", totalValueLabel, true));
        footer.add(Box.createVerticalStrut(10));

        cartErrorBanner = new RoundedPanel(8, CRIMSON_BG, new Color(240, 185, 185));
        cartErrorBanner.setLayout(new BorderLayout(8, 0));
        cartErrorBanner.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        cartErrorBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        cartErrorBanner.setVisible(false);

        cartErrorLabel = new JLabel();
        cartErrorLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        cartErrorLabel.setForeground(CRIMSON_FG);
        cartErrorBanner.add(new AlertBadgeIcon(CRIMSON_FG, 18, false), BorderLayout.WEST);
        cartErrorBanner.add(cartErrorLabel, BorderLayout.CENTER);

        footer.add(cartErrorBanner);
        footer.add(Box.createVerticalStrut(8));

        checkoutBtn = ForeButton.primary("Checkout  •  Buat Kode Order", 13);
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        checkoutBtn.setPreferredSize(new Dimension(0, 44));
        checkoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkoutBtn.addActionListener(e -> handleCheckout());

        footer.add(checkoutBtn);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void setOrderType(OrderType type) {
        selectedOrderType = type;
        boolean isDineIn = (type == OrderType.DINE_IN);
        dineInBtn.setStyle(isDineIn ? ForeButton.Style.PRIMARY : ForeButton.Style.OUTLINE);
        takeAwayBtn.setStyle(isDineIn ? ForeButton.Style.OUTLINE : ForeButton.Style.PRIMARY);
        tableInputRow.setVisible(isDineIn);
        clearCartInlineError();
        if (tableInputRow.getParent() != null) {
            tableInputRow.getParent().revalidate();
            tableInputRow.getParent().repaint();
        }
    }

    private JPanel createSummaryRow(String title, JLabel valueLabel, boolean isTotal) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font(FONT_FAMILY, isTotal ? Font.BOLD : Font.PLAIN, isTotal ? 14 : 12));
        titleLbl.setForeground(isTotal ? TEXT_PRIMARY : TEXT_SECONDARY);

        valueLabel.setFont(new Font(FONT_FAMILY, isTotal ? Font.BOLD : Font.PLAIN, isTotal ? 16 : 12));
        valueLabel.setForeground(isTotal ? FORE_GREEN : TEXT_PRIMARY);

        row.add(titleLbl, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private void refreshCartSidebar() {
        cartItemsContainer.removeAll();
        List<CartItem> items = service.getCart();
        int totalCount = service.getTotalCartCount();
        cartCountLabel.setText(totalCount + " item");

        if (items.isEmpty()) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
            emptyPanel.setBackground(BG_SURFACE);
            emptyPanel.setBorder(BorderFactory.createEmptyBorder(56, 24, 32, 24));

            JLabel emptyTitle = new JLabel("Keranjang masih kosong");
            emptyTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
            emptyTitle.setForeground(TEXT_PRIMARY);
            emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel emptySub = new JLabel(
                    "<html><center>Pilih menu kopi atau pastry di sebelah kiri untuk memulai pesanan.</center></html>");
            emptySub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
            emptySub.setForeground(TEXT_SECONDARY);
            emptySub.setAlignmentX(Component.CENTER_ALIGNMENT);

            emptyPanel.add(emptyTitle);
            emptyPanel.add(Box.createVerticalStrut(6));
            emptyPanel.add(emptySub);
            cartItemsContainer.add(emptyPanel);
        } else {
            for (int i = 0; i < items.size(); i++) {
                cartItemsContainer.add(createCartRow(items.get(i), i));
            }
        }

        subtotalValueLabel.setText(KioskService.formatRupiah(service.getCartSubtotal()));
        taxValueLabel.setText(KioskService.formatRupiah(service.getCartTax()));
        totalValueLabel.setText(KioskService.formatRupiah(service.getCartTotal()));
        clearCartInlineError();

        cartItemsContainer.revalidate();
        cartItemsContainer.repaint();
    }

    private JPanel createCartRow(CartItem ci, int index) {
        JPanel row = new JPanel(new BorderLayout(8, 6));
        row.setBackground(BG_SURFACE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel name = new JLabel(ci.getMenuItem().getName());
        name.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        name.setForeground(TEXT_PRIMARY);

        JLabel summary = new JLabel("<html><body style='width:210px'>"
                + ci.getCustomization().getSummary(ci.getMenuItem()) + "</body></html>");
        summary.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        summary.setForeground(TEXT_SECONDARY);

        info.add(name);
        info.add(Box.createVerticalStrut(2));
        info.add(summary);

        if (!ci.getCustomization().getNote().isEmpty()) {
            JLabel note = new JLabel("Catatan: " + ci.getCustomization().getNote());
            note.setFont(new Font(FONT_FAMILY, Font.ITALIC, 11));
            note.setForeground(FORE_GREEN);
            info.add(Box.createVerticalStrut(2));
            info.add(note);
        }

        JPanel controls = new JPanel(new BorderLayout());
        controls.setOpaque(false);

        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        stepper.setOpaque(false);

        ForeButton minus = ForeButton.outline("-", 12);
        minus.setPreferredSize(new Dimension(26, 26));
        minus.addActionListener(e -> {
            service.updateCartItemQuantity(index, ci.getQuantity() - 1);
            refreshAllViews();
        });

        JLabel qtyLbl = new JLabel(String.valueOf(ci.getQuantity()), SwingConstants.CENTER);
        qtyLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        qtyLbl.setPreferredSize(new Dimension(22, 26));

        ForeButton plus = ForeButton.outline("+", 12);
        plus.setPreferredSize(new Dimension(26, 26));
        plus.addActionListener(e -> {
            ValidationResult<Void> res = service.updateCartItemQuantity(index, ci.getQuantity() + 1);
            if (!res.isValid()) {
                showValidationError(res.getMessage());
            } else {
                refreshAllViews();
            }
        });

        stepper.add(minus);
        stepper.add(qtyLbl);
        stepper.add(plus);

        JLabel subLbl = new JLabel(KioskService.formatRupiah(ci.getSubtotal()));
        subLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        subLbl.setForeground(TEXT_PRIMARY);

        controls.add(stepper, BorderLayout.WEST);
        controls.add(subLbl, BorderLayout.EAST);

        JButton removeBtn = new JButton("Hapus");
        removeBtn.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        removeBtn.setForeground(TEXT_SECONDARY);
        removeBtn.setBorderPainted(false);
        removeBtn.setContentAreaFilled(false);
        removeBtn.setFocusPainted(false);
        removeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        removeBtn.addActionListener(e -> {
            service.removeCartItem(index);
            refreshAllViews();
        });

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(info, BorderLayout.CENTER);
        topRow.add(removeBtn, BorderLayout.EAST);

        row.add(topRow, BorderLayout.CENTER);
        row.add(controls, BorderLayout.SOUTH);
        return row;
    }

    private void handleCheckout() {
        clearCartInlineError();
        String name = getActualText(customerNameField, "Masukkan nama Anda...");
        String table = getActualText(tableNumberField, "Cth: 08");

        ValidationResult<Order> result = service.checkout(name, selectedOrderType, table);
        if (!result.isValid()) {
            String msg = result.getMessage();
            showCartInlineError(msg);
            if (msg.toLowerCase().contains("nama")) {
                markFieldError(customerNameField);
                customerNameField.requestFocus();
            } else if (msg.toLowerCase().contains("meja")) {
                markFieldError(tableNumberField);
                tableNumberField.requestFocus();
            }
            return;
        }

        Order order = result.getData();
        selectedOrderCode = order.getOrderCode();

        resetPlaceholderField(customerNameField, "Masukkan nama Anda...");
        resetPlaceholderField(tableNumberField, "Cth: 08");
        refreshAllViews();

        showUnpaidOrderTicketDialog(order);
    }

    private void showUnpaidOrderTicketDialog(Order order) {
        JDialog ticket = new JDialog(this, "Kode Order Dibuat", true);
        ticket.getContentPane().setBackground(BG_CANVAS);
        ticket.setLayout(new BorderLayout());

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BG_CANVAS);
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        GridBagConstraints rootGbc = new GridBagConstraints();
        rootGbc.gridx = 0;
        rootGbc.gridy = 0;
        rootGbc.weightx = 1.0;
        rootGbc.fill = GridBagConstraints.HORIZONTAL;

        RoundedPanel codeCard = new RoundedPanel(12, BG_SURFACE, FORE_SAGE_BORDER);
        codeCard.setLayout(new GridBagLayout());
        codeCard.setBorder(BorderFactory.createEmptyBorder(22, 20, 22, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel ticketLogo = createScaledLogoLabel("fore_logo.png", 52);
        if (ticketLogo != null) {
            ticketLogo.setHorizontalAlignment(SwingConstants.CENTER);
            gbc.insets = new Insets(0, 0, 10, 0);
            codeCard.add(ticketLogo, gbc);
            gbc.gridy++;
        }

        JLabel caption = new JLabel("KODE ORDER ANDA", SwingConstants.CENTER);
        caption.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        caption.setForeground(TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 4, 0);
        codeCard.add(caption, gbc);
        gbc.gridy++;

        JLabel codeLbl = new JLabel(order.getOrderCode(), SwingConstants.CENTER);
        codeLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 34));
        codeLbl.setForeground(FORE_GREEN);
        gbc.insets = new Insets(0, 0, 10, 0);
        codeCard.add(codeLbl, gbc);
        gbc.gridy++;

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(new StatusBadge("UNPAID — MENUNGGU PEMBAYARAN", AMBER_BG, AMBER_FG));
        gbc.insets = new Insets(0, 0, 14, 0);
        codeCard.add(badgeWrap, gbc);
        gbc.gridy++;

        JLabel guideLbl = new JLabel(
                "<html><div style='width:330px; text-align:center;'>Tunjukkan kode order ini ke Kasir atau scan QRIS untuk menyelesaikan pembayaran sebelum pesanan diracik.</div></html>",
                SwingConstants.CENTER);
        guideLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        guideLbl.setForeground(TEXT_SECONDARY);
        gbc.insets = new Insets(0, 0, 0, 0);
        codeCard.add(guideLbl, gbc);

        rootGbc.insets = new Insets(0, 0, 14, 0);
        content.add(codeCard, rootGbc);

        RoundedPanel summaryCard = new RoundedPanel(12, BG_SURFACE, BORDER_HAIRLINE);
        summaryCard.setLayout(new GridBagLayout());
        summaryCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        GridBagConstraints sumGbc = new GridBagConstraints();
        sumGbc.gridy = 0;
        sumGbc.fill = GridBagConstraints.HORIZONTAL;

        String tipeInfo = order.getOrderType() == OrderType.DINE_IN
                ? "Dine In (Meja " + order.getTableNumber() + ")"
                : "Take Away";

        java.util.function.BiConsumer<String[], Boolean> addRow = (pair, isBold) -> {
            JLabel left = new JLabel(pair[0]);
            left.setFont(new Font(FONT_FAMILY, isBold ? Font.BOLD : Font.PLAIN, 12));
            left.setForeground(isBold ? TEXT_PRIMARY : TEXT_SECONDARY);

            JLabel right = new JLabel(pair[1], SwingConstants.RIGHT);
            right.setFont(new Font(FONT_FAMILY, isBold ? Font.BOLD : Font.PLAIN, isBold ? 14 : 12));
            right.setForeground(isBold ? FORE_GREEN : TEXT_PRIMARY);

            sumGbc.gridx = 0;
            sumGbc.weightx = 1.0;
            sumGbc.insets = new Insets(0, 0, 6, 12);
            summaryCard.add(left, sumGbc);

            sumGbc.gridx = 1;
            sumGbc.weightx = 0.0;
            sumGbc.insets = new Insets(0, 0, 6, 0);
            summaryCard.add(right, sumGbc);
            sumGbc.gridy++;
        };

        addRow.accept(new String[] { "Pemesan", order.getCustomerName() + " • " + tipeInfo }, false);
        for (CartItem ci : order.getItems()) {
            addRow.accept(new String[] {
                    ci.getQuantity() + "x " + ci.getMenuItem().getName(),
                    KioskService.formatRupiah(ci.getSubtotal())
            }, false);
        }

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_HAIRLINE);
        sumGbc.gridx = 0;
        sumGbc.gridwidth = 2;
        sumGbc.weightx = 1.0;
        sumGbc.insets = new Insets(4, 0, 10, 0);
        summaryCard.add(sep, sumGbc);
        sumGbc.gridy++;
        sumGbc.gridwidth = 1;

        addRow.accept(new String[] { "Total Tagihan (termasuk PB1 10%)", KioskService.formatRupiah(order.getTotal()) },
                true);

        rootGbc.gridy = 1;
        rootGbc.insets = new Insets(0, 0, 0, 0);
        content.add(summaryCard, rootGbc);

        class ScrollableViewportPanel extends JPanel implements javax.swing.Scrollable {
            ScrollableViewportPanel() {
                super(new BorderLayout());
                setBackground(BG_CANVAS);
            }

            @Override
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            @Override
            public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
                return 16;
            }

            @Override
            public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
                return 64;
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                return false;
            }
        }

        ScrollableViewportPanel viewportWrapper = new ScrollableViewportPanel();
        viewportWrapper.add(content, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(viewportWrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(BG_CANVAS);
        ticket.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setBackground(BG_SURFACE);
        actions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)));

        ForeButton againBtn = ForeButton.outline("Pesan Menu Lain", 13);
        againBtn.setPreferredSize(new Dimension(0, 40));
        againBtn.addActionListener(e -> ticket.dispose());

        ForeButton trackBtn = ForeButton.primary("Lihat Status Pesanan", 13);
        trackBtn.setPreferredSize(new Dimension(0, 40));
        trackBtn.addActionListener(e -> {
            ticket.dispose();
            refreshOrderStatusScreen();
            switchScreen(CARD_STATUS);
        });

        actions.add(againBtn);
        actions.add(trackBtn);
        ticket.add(actions, BorderLayout.SOUTH);

        ticket.pack();
        int finalWidth = 520;
        int finalHeight = Math.min(ticket.getPreferredSize().height + 24, getHeight() - 40);
        ticket.setSize(finalWidth, Math.max(460, finalHeight));
        ticket.validate();
        ticket.setResizable(false);
        ticket.setLocationRelativeTo(this);
        applyModernScrollbars(ticket.getContentPane());
        ticket.setVisible(true);
    }

    private JPanel createReceiptLine(String left, String right, boolean bold) {
        JPanel line = new JPanel(new BorderLayout(8, 0));
        line.setOpaque(false);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        JLabel l = new JLabel(left);
        l.setFont(new Font(FONT_FAMILY, bold ? Font.BOLD : Font.PLAIN, 12));
        l.setForeground(bold ? TEXT_PRIMARY : TEXT_SECONDARY);
        JLabel r = new JLabel(right);
        r.setFont(new Font(FONT_FAMILY, bold ? Font.BOLD : Font.PLAIN, bold ? 14 : 12));
        r.setForeground(bold ? FORE_GREEN : TEXT_PRIMARY);
        line.add(l, BorderLayout.WEST);
        line.add(r, BorderLayout.EAST);
        return line;
    }

    private JPanel buildOrderStatusView() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);

        JPanel searchBar = new JPanel(new BorderLayout(0, 12));
        searchBar.setBackground(BG_CANVAS);
        searchBar.setBorder(BorderFactory.createEmptyBorder(18, 24, 14, 24));

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);
        JLabel title = new JLabel("Layar Status Pesanan");
        title.setFont(new Font(FONT_FAMILY, Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("Pantau status pembayaran dan kesiapan pesanan Anda secara langsung.");
        sub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        sub.setForeground(TEXT_SECONDARY);
        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(sub);

        JPanel lookupRow = new JPanel(new BorderLayout(10, 0));
        lookupRow.setOpaque(false);

        RoundedPanel orderSearchBox = new RoundedPanel(10, BG_SURFACE, BORDER_HAIRLINE);
        orderSearchBox.setLayout(new BorderLayout(8, 0));
        orderSearchBox.setPreferredSize(new Dimension(260, 40));
        orderSearchBox.setMinimumSize(new Dimension(200, 40));
        orderSearchBox.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 8));

        orderSearchField = new JTextField(ORDER_SEARCH_HINT);
        orderSearchField.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        orderSearchField.setForeground(TEXT_SECONDARY);
        orderSearchField.setBackground(BG_SURFACE);
        orderSearchField.setCaretColor(FORE_GREEN);
        orderSearchField.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        orderSearchField.addActionListener(e -> handleOrderLookup());

        JButton clearOrderSearchBtn = new JButton("Hapus");
        clearOrderSearchBtn.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        clearOrderSearchBtn.setForeground(TEXT_SECONDARY);
        clearOrderSearchBtn.setBorderPainted(false);
        clearOrderSearchBtn.setContentAreaFilled(false);
        clearOrderSearchBtn.setFocusPainted(false);
        clearOrderSearchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearOrderSearchBtn.setVisible(false);
        clearOrderSearchBtn.addActionListener(e -> {
            resetPlaceholderField(orderSearchField, ORDER_SEARCH_HINT);
            clearOrderSearchBtn.setVisible(false);
            refreshOrderStatusScreen();
        });

        orderSearchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                orderSearchBox.setBorderColor(FORE_GREEN);
                if (ORDER_SEARCH_HINT.equals(orderSearchField.getText())) {
                    orderSearchField.setText("");
                    orderSearchField.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                orderSearchBox.setBorderColor(BORDER_HAIRLINE);
                if (orderSearchField.getText().trim().isEmpty()) {
                    orderSearchField.setText(ORDER_SEARCH_HINT);
                    orderSearchField.setForeground(TEXT_SECONDARY);
                    clearOrderSearchBtn.setVisible(false);
                }
            }
        });

        orderSearchField.getDocument().addDocumentListener(new DocumentListener() {
            private void onChange() {
                String current = getActualText(orderSearchField, ORDER_SEARCH_HINT);
                clearOrderSearchBtn.setVisible(!current.isEmpty());
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                onChange();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onChange();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onChange();
            }
        });

        orderSearchBox.add(new SearchIcon(), BorderLayout.WEST);
        orderSearchBox.add(orderSearchField, BorderLayout.CENTER);
        orderSearchBox.add(clearOrderSearchBtn, BorderLayout.EAST);

        JPanel lookupBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        lookupBtns.setOpaque(false);

        ForeButton findBtn = ForeButton.primary("Cari Kode", 12);
        findBtn.setPreferredSize(new Dimension(104, 40));
        findBtn.addActionListener(e -> handleOrderLookup());

        ForeButton showAllBtn = ForeButton.outline("Semua", 12);
        showAllBtn.setPreferredSize(new Dimension(82, 40));
        showAllBtn.addActionListener(e -> {
            resetPlaceholderField(orderSearchField, ORDER_SEARCH_HINT);
            clearOrderSearchBtn.setVisible(false);
            refreshOrderStatusScreen();
        });

        lookupBtns.add(findBtn);
        lookupBtns.add(showAllBtn);

        lookupRow.add(orderSearchBox, BorderLayout.CENTER);
        lookupRow.add(lookupBtns, BorderLayout.EAST);

        searchBar.add(titleGroup, BorderLayout.NORTH);
        searchBar.add(lookupRow, BorderLayout.CENTER);
        root.add(searchBar, BorderLayout.NORTH);

        JPanel split = new JPanel(new BorderLayout(18, 0));
        split.setBackground(BG_CANVAS);
        split.setBorder(BorderFactory.createEmptyBorder(4, 24, 24, 24));

        orderListContainer = new JPanel();
        orderListContainer.setLayout(new BoxLayout(orderListContainer, BoxLayout.Y_AXIS));
        orderListContainer.setBackground(BG_CANVAS);

        JPanel listWrapper = new JPanel(new BorderLayout());
        listWrapper.setBackground(BG_CANVAS);
        listWrapper.add(orderListContainer, BorderLayout.NORTH);

        orderListScroll = new JScrollPane(listWrapper);
        orderListScroll.setPreferredSize(new Dimension(310, 0));
        orderListScroll.setMinimumSize(new Dimension(280, 0));
        orderListScroll.setBorder(BorderFactory.createEmptyBorder());
        orderListScroll.getViewport().setBackground(BG_CANVAS);
        orderListScroll.getVerticalScrollBar().setUnitIncrement(16);

        orderDetailContainer = new JPanel(new BorderLayout());
        orderDetailContainer.setBackground(BG_CANVAS);

        split.add(orderListScroll, BorderLayout.WEST);
        split.add(orderDetailContainer, BorderLayout.CENTER);
        root.add(split, BorderLayout.CENTER);

        return root;
    }

    private void handleOrderLookup() {
        String code = getActualText(orderSearchField, ORDER_SEARCH_HINT);
        ValidationResult<Order> res = service.findOrderByCode(code);
        if (!res.isValid()) {
            showValidationError(res.getMessage());
            orderSearchField.requestFocus();
            return;
        }
        selectedOrderCode = res.getData().getOrderCode();
        refreshOrderStatusScreen();
    }

    private void refreshOrderStatusScreen() {
        orderListContainer.removeAll();
        orderDetailContainer.removeAll();

        List<Order> orders = service.getOrders();
        orderListScroll.setVisible(!orders.isEmpty());
        if (orders.isEmpty()) {
            RoundedPanel emptyCard = new RoundedPanel(12, BG_SURFACE, BORDER_HAIRLINE);
            emptyCard.setLayout(new GridBagLayout());
            JPanel inner = new JPanel();
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
            inner.setOpaque(false);
            inner.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

            JLabel emptyLogo = createScaledLogoLabel("fore_mark.png", 56);
            if (emptyLogo != null) {
                emptyLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
                inner.add(emptyLogo);
                inner.add(Box.createVerticalStrut(12));
            }

            JLabel emptyLbl = new JLabel("Belum ada pesanan yang dibuat");
            emptyLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
            emptyLbl.setForeground(TEXT_PRIMARY);
            emptyLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel subLbl = new JLabel(
                    "<html><center>Buat pesanan melalui Katalog Menu untuk mendapatkan kode order UNPAID.</center></html>");
            subLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
            subLbl.setForeground(TEXT_SECONDARY);
            subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            ForeButton goMenuBtn = ForeButton.primary("Buka Katalog Menu", 13);
            goMenuBtn.setPreferredSize(new Dimension(170, 38));
            goMenuBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            goMenuBtn.addActionListener(e -> switchScreen(CARD_MENU));

            inner.add(emptyLbl);
            inner.add(Box.createVerticalStrut(6));
            inner.add(subLbl);
            inner.add(Box.createVerticalStrut(16));
            inner.add(goMenuBtn);
            emptyCard.add(inner);

            orderDetailContainer.add(emptyCard, BorderLayout.CENTER);
        } else {
            Order activeOrder = null;
            if (selectedOrderCode != null) {
                ValidationResult<Order> found = service.findOrderByCode(selectedOrderCode);
                if (found.isValid()) {
                    activeOrder = found.getData();
                }
            }
            if (activeOrder == null) {
                activeOrder = orders.get(0);
                selectedOrderCode = activeOrder.getOrderCode();
            }

            for (Order ord : orders) {
                boolean isSelected = ord.getOrderCode().equals(activeOrder.getOrderCode());
                orderListContainer.add(createOrderSummaryCard(ord, isSelected));
                orderListContainer.add(Box.createVerticalStrut(10));
            }

            orderDetailContainer.add(createOrderDetailPanel(activeOrder), BorderLayout.CENTER);
        }

        orderListContainer.revalidate();
        orderListContainer.repaint();
        orderDetailContainer.revalidate();
        orderDetailContainer.repaint();
    }

    private JPanel createOrderSummaryCard(Order ord, boolean selected) {
        RoundedPanel card = new RoundedPanel(
                10,
                selected ? FORE_SAGE : BG_SURFACE,
                selected ? FORE_GREEN : BORDER_HAIRLINE);
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel codeLbl = new JLabel(ord.getOrderCode());
        codeLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        codeLbl.setForeground(ACCENT_TEAL);

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(createBadgeForStatus(ord.getStatus()));

        top.add(codeLbl, BorderLayout.CENTER);
        top.add(badgeWrap, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setOpaque(false);

        JPanel meta = new JPanel();
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setOpaque(false);

        JLabel custLbl = new JLabel(ord.getCustomerName() + " • " + ord.getOrderType().getLabel());
        custLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        custLbl.setForeground(TEXT_PRIMARY);

        JLabel timeLbl = new JLabel(KioskService.formatTimestamp(ord.getCreatedAt()));
        timeLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        timeLbl.setForeground(TEXT_SECONDARY);

        meta.add(custLbl);
        meta.add(Box.createVerticalStrut(2));
        meta.add(timeLbl);

        JLabel totalLbl = new JLabel(KioskService.formatRupiah(ord.getTotal()));
        totalLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        totalLbl.setForeground(TEXT_PRIMARY);
        totalLbl.setVerticalAlignment(SwingConstants.BOTTOM);

        bottom.add(meta, BorderLayout.CENTER);
        bottom.add(totalLbl, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.SOUTH);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedOrderCode = ord.getOrderCode();
                refreshOrderStatusScreen();
            }
        });
        return card;
    }

    private JPanel createOrderDetailPanel(Order order) {
        RoundedPanel detailCard = new RoundedPanel(12, BG_SURFACE, BORDER_HAIRLINE);
        detailCard.setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(18, 22, 16, 22)));

        JPanel leftInfo = new JPanel();
        leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));
        leftInfo.setOpaque(false);

        JLabel codeLbl = new JLabel("Order " + order.getOrderCode());
        codeLbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 20));
        codeLbl.setForeground(TEXT_PRIMARY);

        String tipe = order.getOrderType() == OrderType.DINE_IN
                ? "Dine In — Meja " + order.getTableNumber()
                : "Take Away";
        JLabel metaLbl = new JLabel("<html>" + order.getCustomerName() + " &bull; " + tipe
                + " &bull; " + KioskService.formatTimestamp(order.getCreatedAt()) + "</html>");
        metaLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        metaLbl.setForeground(TEXT_SECONDARY);

        leftInfo.add(codeLbl);
        leftInfo.add(Box.createVerticalStrut(4));
        leftInfo.add(metaLbl);

        JPanel statusBadgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        statusBadgeWrap.setOpaque(false);
        statusBadgeWrap.add(createBadgeForStatus(order.getStatus()));

        top.add(leftInfo, BorderLayout.CENTER);
        top.add(statusBadgeWrap, BorderLayout.EAST);
        detailCard.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(BG_SURFACE);
        center.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel statusDesc = new JLabel(order.getStatus().getDescription());
        statusDesc.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        statusDesc.setForeground(order.getStatus() == OrderStatus.CANCELLED ? CRIMSON_FG : FORE_GREEN);
        statusDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel trackerCard = new RoundedPanel(12, BG_CANVAS, BORDER_HAIRLINE);
        trackerCard.setLayout(new BorderLayout());
        trackerCard.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        trackerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        trackerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));
        trackerCard.add(new OrderProgressTracker(order.getStatus()), BorderLayout.CENTER);

        JLabel itemsHeader = new JLabel("Rincian Pesanan");
        itemsHeader.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        itemsHeader.setForeground(TEXT_PRIMARY);
        itemsHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(statusDesc);
        center.add(Box.createVerticalStrut(12));
        center.add(trackerCard);
        center.add(Box.createVerticalStrut(18));
        center.add(itemsHeader);
        center.add(Box.createVerticalStrut(8));

        for (CartItem ci : order.getItems()) {
            JPanel itemRow = new JPanel(new BorderLayout(12, 2));
            itemRow.setOpaque(false);
            itemRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemRow.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

            JPanel itemText = new JPanel();
            itemText.setLayout(new BoxLayout(itemText, BoxLayout.Y_AXIS));
            itemText.setOpaque(false);

            JLabel itemName = new JLabel(ci.getQuantity() + "x  " + ci.getMenuItem().getName());
            itemName.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
            itemName.setForeground(TEXT_PRIMARY);

            String notePart = ci.getCustomization().getNote().isEmpty()
                    ? ""
                    : " • Catatan: " + ci.getCustomization().getNote();
            JLabel itemCust = new JLabel(
                    "<html>" + ci.getCustomization().getSummary(ci.getMenuItem()) + notePart + "</html>");
            itemCust.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
            itemCust.setForeground(TEXT_SECONDARY);

            itemText.add(itemName);
            itemText.add(Box.createVerticalStrut(2));
            itemText.add(itemCust);

            JLabel itemPrice = new JLabel(KioskService.formatRupiah(ci.getSubtotal()));
            itemPrice.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
            itemPrice.setForeground(TEXT_PRIMARY);
            itemPrice.setVerticalAlignment(SwingConstants.TOP);

            itemRow.add(itemText, BorderLayout.CENTER);
            itemRow.add(itemPrice, BorderLayout.EAST);
            itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(46, itemRow.getPreferredSize().height)));
            center.add(itemRow);
        }

        center.add(Box.createVerticalStrut(10));
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        center.add(sep);
        center.add(Box.createVerticalStrut(10));
        center.add(createReceiptLine("Subtotal", KioskService.formatRupiah(order.getSubtotal()), false));
        center.add(Box.createVerticalStrut(4));
        center.add(createReceiptLine("PB1 (10%)", KioskService.formatRupiah(order.getTax()), false));
        center.add(Box.createVerticalStrut(6));
        center.add(createReceiptLine("Total Pembayaran", KioskService.formatRupiah(order.getTotal()), true));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(BG_SURFACE);
        centerWrapper.add(center, BorderLayout.NORTH);

        JScrollPane centerScroll = new JScrollPane(centerWrapper);
        centerScroll.setBorder(BorderFactory.createEmptyBorder());
        centerScroll.getViewport().setBackground(BG_SURFACE);
        centerScroll.getVerticalScrollBar().setUnitIncrement(16);
        detailCard.add(centerScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new WrapLayout(FlowLayout.RIGHT, 10, 6));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(10, 22, 10, 22)));

        if (order.getStatus() == OrderStatus.UNPAID) {
            ForeButton cancelBtn = ForeButton.dangerOutline("Batalkan Pesanan", 12);
            cancelBtn.setPreferredSize(new Dimension(142, 38));
            cancelBtn.addActionListener(e -> {
                boolean confirmed = showForeConfirmDialog(
                        "Batalkan Pesanan?",
                        "Pesanan " + order.getOrderCode()
                                + " akan dibatalkan dan seluruh stok menu akan dikembalikan ke katalog.",
                        "Ya, Batalkan",
                        "Kembali");
                if (confirmed) {
                    ValidationResult<Order> res = service.cancelUnpaidOrder(order.getOrderCode());
                    if (res.isValid()) {
                        refreshAllViews();
                        refreshOrderStatusScreen();
                    } else {
                        showValidationError(res.getMessage());
                    }
                }
            });

            ForeButton payBtn = ForeButton.primary("Simulasi Bayar di Kasir", 12);
            payBtn.setPreferredSize(new Dimension(180, 38));
            payBtn.addActionListener(e -> advanceOrderAndRefresh(order.getOrderCode()));

            footer.add(cancelBtn);
            footer.add(payBtn);
        } else if (order.getStatus() == OrderStatus.PAID) {
            ForeButton readyBtn = ForeButton.primary("Tandai Siap Diambil", 12);
            readyBtn.setPreferredSize(new Dimension(170, 38));
            readyBtn.addActionListener(e -> advanceOrderAndRefresh(order.getOrderCode()));
            footer.add(readyBtn);
        } else if (order.getStatus() == OrderStatus.READY) {
            ForeButton doneBtn = ForeButton.primary("Selesaikan Pengambilan", 12);
            doneBtn.setPreferredSize(new Dimension(185, 38));
            doneBtn.addActionListener(e -> advanceOrderAndRefresh(order.getOrderCode()));
            footer.add(doneBtn);
        } else {
            JLabel finalNote = new JLabel(order.getStatus() == OrderStatus.COMPLETED
                    ? "Terima kasih telah memesan di Fore Coffee."
                    : "Pesanan dibatalkan • Stok telah dikembalikan ke katalog.");
            finalNote.setFont(new Font(FONT_FAMILY, Font.ITALIC, 12));
            finalNote.setForeground(TEXT_SECONDARY);
            footer.add(finalNote);
        }

        detailCard.add(footer, BorderLayout.SOUTH);
        applyModernScrollbars(detailCard);
        return detailCard;
    }

    private void advanceOrderAndRefresh(String orderCode) {
        ValidationResult<Order> res = service.advanceOrderStatus(orderCode);
        if (!res.isValid()) {
            showValidationError(res.getMessage());
            return;
        }
        refreshAllViews();
        refreshOrderStatusScreen();
    }

    private StatusBadge createBadgeForStatus(OrderStatus status) {
        return switch (status) {
            case UNPAID ->
                new StatusBadge(status.getBadgeText(), AMBER_BG, AMBER_FG);
            case PAID ->
                new StatusBadge(status.getBadgeText(), ACCENT_TEAL_BG, ACCENT_TEAL);
            case READY ->
                new StatusBadge(status.getBadgeText(), FORE_GREEN_HOVER, Color.WHITE);
            case COMPLETED ->
                new StatusBadge(status.getBadgeText(), FORE_SAGE, FORE_GREEN);
            case CANCELLED ->
                new StatusBadge(status.getBadgeText(), CRIMSON_BG, CRIMSON_FG);
        };
    }

    private void refreshAllViews() {
        refreshMenuGrid();
        refreshCartSidebar();
        int activeCount = 0;
        for (Order o : service.getOrders()) {
            if (o.getStatus() != OrderStatus.COMPLETED && o.getStatus() != OrderStatus.CANCELLED) {
                activeCount++;
            }
        }
        navStatusBtn.setText(activeCount > 0 ? "Status Pesanan (" + activeCount + ")" : "Status Pesanan");
    }

    private void showCartInlineError(String message) {
        cartErrorLabel.setText("<html><body style='width:285px'>" + message + "</body></html>");
        cartErrorBanner.setVisible(true);
        cartErrorBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, cartErrorBanner.getPreferredSize().height));
        if (cartErrorBanner.getParent() != null) {
            cartErrorBanner.getParent().revalidate();
            cartErrorBanner.getParent().repaint();
        }
    }

    private void clearCartInlineError() {
        if (cartErrorBanner != null && cartErrorBanner.isVisible()) {
            cartErrorBanner.setVisible(false);
            if (cartErrorBanner.getParent() != null) {
                cartErrorBanner.getParent().revalidate();
                cartErrorBanner.getParent().repaint();
            }
        }
        resetFieldBorder(customerNameField);
        resetFieldBorder(tableNumberField);
    }

    private void markFieldError(JTextField field) {
        if (field != null) {
            field.putClientProperty("hasValidationError", Boolean.TRUE);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(CRIMSON_FG, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        }
    }

    private void resetFieldBorder(JTextField field) {
        if (field != null) {
            field.putClientProperty("hasValidationError", Boolean.FALSE);
            Color borderCol = field.isFocusOwner() ? FORE_GREEN : BORDER_HAIRLINE;
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderCol, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        }
    }

    private void attachClearErrorListener(JTextField field) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void onUserEdit() {
                if (!Boolean.TRUE.equals(field.getClientProperty("suppressErrorClear"))) {
                    clearCartInlineError();
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                onUserEdit();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onUserEdit();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onUserEdit();
            }
        });
    }

    private Window resolveDialogOwner() {
        Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        return active != null ? active : this;
    }

    private void showValidationError(String message) {
        JDialog alert = new JDialog(resolveDialogOwner(), "Validasi Kiosk", Dialog.ModalityType.APPLICATION_MODAL);
        alert.setResizable(false);
        alert.getContentPane().setBackground(BG_SURFACE);
        alert.setLayout(new BorderLayout());

        JPanel accentBar = new JPanel();
        accentBar.setBackground(AMBER_FG);
        accentBar.setPreferredSize(new Dimension(0, 4));
        alert.add(accentBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBackground(BG_SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));

        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        iconWrap.setOpaque(false);
        iconWrap.add(new AlertBadgeIcon(AMBER_FG, 38, false));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel title = new JLabel("Perhatian");
        title.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JLabel msgLbl = new JLabel("<html><body style='width:270px'>" + message + "</body></html>");
        msgLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        msgLbl.setForeground(TEXT_SECONDARY);

        textCol.add(title);
        textCol.add(Box.createVerticalStrut(6));
        textCol.add(msgLbl);

        body.add(iconWrap, BorderLayout.WEST);
        body.add(textCol, BorderLayout.CENTER);
        alert.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setBackground(BG_CANVAS);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        ForeButton okBtn = ForeButton.primary("Mengerti", 12);
        okBtn.setPreferredSize(new Dimension(112, 36));
        okBtn.addActionListener(e -> alert.dispose());
        footer.add(okBtn);
        alert.add(footer, BorderLayout.SOUTH);

        alert.getRootPane().setDefaultButton(okBtn);
        alert.getRootPane().registerKeyboardAction(
                e -> alert.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        alert.pack();
        alert.setLocationRelativeTo(resolveDialogOwner());
        alert.setVisible(true);
    }

    private boolean showForeConfirmDialog(String titleText, String message, String confirmText, String cancelText) {
        final boolean[] confirmed = { false };
        JDialog confirm = new JDialog(resolveDialogOwner(), titleText, Dialog.ModalityType.APPLICATION_MODAL);
        confirm.setResizable(false);
        confirm.getContentPane().setBackground(BG_SURFACE);
        confirm.setLayout(new BorderLayout());

        JPanel accentBar = new JPanel();
        accentBar.setBackground(CRIMSON_FG);
        accentBar.setPreferredSize(new Dimension(0, 4));
        confirm.add(accentBar, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setBackground(BG_SURFACE);
        body.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));

        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        iconWrap.setOpaque(false);
        iconWrap.add(new AlertBadgeIcon(CRIMSON_FG, 38, true));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JLabel msgLbl = new JLabel("<html><body style='width:280px'>" + message + "</body></html>");
        msgLbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        msgLbl.setForeground(TEXT_SECONDARY);

        textCol.add(title);
        textCol.add(Box.createVerticalStrut(6));
        textCol.add(msgLbl);

        body.add(iconWrap, BorderLayout.WEST);
        body.add(textCol, BorderLayout.CENTER);
        confirm.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(BG_CANVAS);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(12, 22, 12, 22)));

        ForeButton cancelBtn = ForeButton.outline(cancelText, 12);
        cancelBtn.setPreferredSize(new Dimension(96, 36));
        cancelBtn.addActionListener(e -> confirm.dispose());

        ForeButton okBtn = ForeButton.dangerSolid(confirmText, 12);
        okBtn.setPreferredSize(new Dimension(126, 36));
        okBtn.addActionListener(e -> {
            confirmed[0] = true;
            confirm.dispose();
        });

        footer.add(cancelBtn);
        footer.add(okBtn);
        confirm.add(footer, BorderLayout.SOUTH);

        confirm.getRootPane().registerKeyboardAction(
                e -> confirm.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        confirm.pack();
        confirm.setLocationRelativeTo(resolveDialogOwner());
        confirm.setVisible(true);
        return confirmed[0];
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        field.setForeground(TEXT_SECONDARY);
        field.setBackground(BG_SURFACE);
        field.setCaretColor(FORE_GREEN);
        Border defaultBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_HAIRLINE, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));
        Border focusedBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FORE_GREEN, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));
        field.setBorder(defaultBorder);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (!Boolean.TRUE.equals(field.getClientProperty("hasValidationError"))) {
                    field.setBorder(focusedBorder);
                }
                if (placeholder.equals(field.getText())) {
                    field.putClientProperty("suppressErrorClear", Boolean.TRUE);
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                    field.putClientProperty("suppressErrorClear", Boolean.FALSE);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (!Boolean.TRUE.equals(field.getClientProperty("hasValidationError"))) {
                    field.setBorder(defaultBorder);
                }
                if (field.getText().trim().isEmpty()) {
                    field.putClientProperty("suppressErrorClear", Boolean.TRUE);
                    field.setText(placeholder);
                    field.setForeground(TEXT_SECONDARY);
                    field.putClientProperty("suppressErrorClear", Boolean.FALSE);
                }
            }
        });
        return field;
    }

    private String getActualText(JTextField field, String placeholder) {
        String text = field.getText();
        if (text == null || text.equals(placeholder)) {
            return "";
        }
        return text.trim();
    }

    private void resetPlaceholderField(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(TEXT_SECONDARY);
    }

    private static class AlertBadgeIcon extends JComponent {
        private final Color accentColor;
        private final int size;
        private final boolean isDanger;

        public AlertBadgeIcon(Color accentColor, int size, boolean isDanger) {
            this.accentColor = accentColor;
            this.size = size;
            this.isDanger = isDanger;
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isDanger ? CRIMSON_BG : AMBER_BG);
            g2.fillOval(0, 0, size, size);

            g2.setColor(accentColor);
            int cx = size / 2;
            int top = Math.max(4, size / 4);
            int bottom = size - top - Math.max(4, size / 6);
            g2.setStroke(new BasicStroke(Math.max(1.8f, size / 14.0f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx, top, cx, bottom);
            int dotSize = Math.max(2, size / 11);
            g2.fillOval(cx - dotSize / 2, size - top - dotSize / 2, dotSize, dotSize);
            g2.dispose();
        }
    }

    private static class SearchIcon extends JComponent {

        public SearchIcon() {
            setPreferredSize(new Dimension(18, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TEXT_SECONDARY);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cy = (getHeight() - 14) / 2;
            g2.drawOval(2, cy + 1, 10, 10);
            g2.drawLine(10, cy + 9, 15, cy + 14);
            g2.dispose();
        }
    }

    private static class ModernOptionChip extends JToggleButton {

        public ModernOptionChip(String text, boolean selected) {
            super(text, selected);
            setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(new Font(FONT_FAMILY, Font.BOLD, 12));
            int w = 14 + 14 + 8 + fm.stringWidth(getText()) + 14;
            return new Dimension(w, 36);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean enabled = isEnabled();
            boolean selected = isSelected();
            boolean hovered = enabled && getModel().isRollover();

            Color bg;
            Color border;
            Color textCol;
            if (!enabled) {
                bg = BG_DISABLED;
                border = BORDER_HAIRLINE;
                textCol = TEXT_SECONDARY;
            } else if (selected) {
                bg = FORE_SAGE;
                border = FORE_GREEN;
                textCol = FORE_GREEN;
            } else {
                bg = hovered ? BG_CANVAS : BG_SURFACE;
                border = hovered ? FORE_SAGE_BORDER : BORDER_HAIRLINE;
                textCol = TEXT_PRIMARY;
            }

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(selected && enabled ? 1.6f : 1.0f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            // Indikator titik radio modern di kiri
            int dotX = 12;
            int dotY = (getHeight() - 14) / 2;
            if (!enabled) {
                g2.setColor(BORDER_HAIRLINE);
                g2.drawOval(dotX, dotY, 13, 13);
            } else if (selected) {
                g2.setColor(FORE_GREEN);
                g2.fillOval(dotX, dotY, 14, 14);
                g2.setColor(Color.WHITE);
                g2.fillOval(dotX + 4, dotY + 4, 6, 6);
            } else {
                g2.setColor(TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawOval(dotX, dotY, 13, 13);
            }

            Font textFont = new Font(FONT_FAMILY, selected ? Font.BOLD : Font.PLAIN, 12);
            g2.setFont(textFont);
            FontMetrics fm = g2.getFontMetrics();
            int textX = dotX + 14 + 8;
            int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(textCol);
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }

    private static class ModernCheckChip extends JCheckBox {

        public ModernCheckChip(String text) {
            super(text);
            setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(new Font(FONT_FAMILY, Font.BOLD, 12));
            return new Dimension(14 + 16 + 10 + fm.stringWidth(getText()) + 16, 38);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean selected = isSelected();
            boolean hovered = getModel().isRollover();
            Color bg = selected ? FORE_SAGE : (hovered ? BG_CANVAS : BG_SURFACE);
            Color border = selected ? FORE_GREEN : (hovered ? FORE_SAGE_BORDER : BORDER_HAIRLINE);

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(selected ? 1.5f : 1.0f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            int boxX = 12;
            int boxY = (getHeight() - 16) / 2;
            if (selected) {
                g2.setColor(FORE_GREEN);
                g2.fillRoundRect(boxX, boxY, 16, 16, 5, 5);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(boxX + 4, boxY + 8, boxX + 7, boxY + 11);
                g2.drawLine(boxX + 7, boxY + 11, boxX + 12, boxY + 5);
            } else {
                g2.setColor(TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRoundRect(boxX, boxY, 15, 15, 5, 5);
            }

            Font textFont = new Font(FONT_FAMILY, selected ? Font.BOLD : Font.PLAIN, 12);
            g2.setFont(textFont);
            FontMetrics fm = g2.getFontMetrics();
            int textX = boxX + 16 + 10;
            int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(selected ? FORE_GREEN : TEXT_PRIMARY);
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }

    private static class RoundedPanel extends JPanel {

        private final int radius;
        private Color fillColor;
        private Color borderColor;

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class StatusBadge extends JLabel {

        private final Color bgColor;

        public StatusBadge(String text, Color bgColor, Color fgColor) {
            super(text, SwingConstants.CENTER);
            this.bgColor = bgColor;
            setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            setForeground(fgColor);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(4, 9, 4, 9));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ForeButton extends JButton {

        enum Style {
            PRIMARY, OUTLINE, SOFT_SAGE, DANGER_OUTLINE, DANGER_SOLID, DISABLED
        }

        private Style style;

        private ForeButton(String text, Style style, int fontSize) {
            super(text);
            this.style = style;
            setFont(new Font(FONT_FAMILY, Font.BOLD, fontSize));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(style == Style.DISABLED
                    ? new Cursor(Cursor.DEFAULT_CURSOR)
                    : new Cursor(Cursor.HAND_CURSOR));
        }

        public static ForeButton primary(String text, int size) {
            return new ForeButton(text, Style.PRIMARY, size);
        }

        public static ForeButton outline(String text, int size) {
            return new ForeButton(text, Style.OUTLINE, size);
        }

        public static ForeButton softSage(String text, int size) {
            return new ForeButton(text, Style.SOFT_SAGE, size);
        }

        public static ForeButton dangerOutline(String text, int size) {
            return new ForeButton(text, Style.DANGER_OUTLINE, size);
        }

        public static ForeButton dangerSolid(String text, int size) {
            return new ForeButton(text, Style.DANGER_SOLID, size);
        }

        public static ForeButton disabled(String text, int size) {
            return new ForeButton(text, Style.DISABLED, size);
        }

        public void setStyle(Style style) {
            this.style = style;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            Color border = null;
            boolean hovered = getModel().isRollover() && isEnabled();
            boolean pressed = getModel().isPressed() && isEnabled();

            switch (style) {
                case PRIMARY:
                    bg = pressed ? FORE_GREEN_DARK : (hovered ? FORE_GREEN_HOVER : FORE_GREEN);
                    fg = Color.WHITE;
                    break;
                case SOFT_SAGE:
                    bg = pressed ? FORE_SAGE_BORDER : (hovered ? new Color(218, 232, 217) : FORE_SAGE);
                    fg = FORE_GREEN;
                    break;
                case DANGER_OUTLINE:
                    bg = hovered ? CRIMSON_BG : BG_SURFACE;
                    fg = CRIMSON_FG;
                    border = new Color(240, 185, 185);
                    break;
                case DANGER_SOLID:
                    bg = pressed ? new Color(128, 22, 22) : (hovered ? new Color(145, 28, 28) : CRIMSON_FG);
                    fg = Color.WHITE;
                    break;
                case DISABLED:
                    bg = BG_DISABLED;
                    fg = TEXT_SECONDARY;
                    break;
                default:
                    bg = pressed ? FORE_SAGE : (hovered ? BG_CANVAS : BG_SURFACE);
                    fg = TEXT_PRIMARY;
                    border = BORDER_HAIRLINE;
                    break;
            }

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }

            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(fg);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    private static final Map<String, BufferedImage> ASSET_CACHE = new HashMap<>();

    private static BufferedImage loadLogoImage(String fileName) {
        if (ASSET_CACHE.containsKey(fileName)) {
            return ASSET_CACHE.get(fileName);
        }
        BufferedImage loaded = null;
        try {
            String[] classpathCandidates = {
                    "/gui_smester3/asset/" + fileName,
                    "/gui_smester3/" + fileName
            };
            for (String cp : classpathCandidates) {
                URL url = KioskApp.class.getResource(cp);
                if (url != null) {
                    loaded = ImageIO.read(url);
                    break;
                }
            }
            if (loaded == null) {
                String[] fileCandidates = {
                        "assets/images/brand/" + fileName,
                        "assets/images/menu/" + fileName,
                        "assets/images/" + fileName,
                        fileName
                };
                for (String path : fileCandidates) {
                    File f = new File(path);
                    if (f.exists()) {
                        loaded = ImageIO.read(f);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        ASSET_CACHE.put(fileName, loaded);
        return loaded;
    }

    private static BufferedImage loadMenuPhoto(MenuItem item, int size, boolean grayscale) {
        String keyBase = (item.getImagePath() != null && !item.getImagePath().isBlank())
                ? item.getImagePath() : item.getId();
        String cacheKey = keyBase + "_" + size + "_" + grayscale;
        if (ASSET_CACHE.containsKey(cacheKey)) {
            return ASSET_CACHE.get(cacheKey);
        }

        BufferedImage raw = null;
        if (item.getImagePath() != null && !item.getImagePath().isBlank()) {
            raw = loadLogoImage(item.getImagePath());
        }
        if (raw == null) {
            String[] suffixes = { ".jpg", ".png", ".jpeg", ".png.jpg" };
            for (String ext : suffixes) {
                raw = loadLogoImage(item.getId() + ext);
                if (raw != null) {
                    break;
                }
            }
        }
        if (raw == null) {
            ASSET_CACHE.put(cacheKey, null);
            return null;
        }

        int srcSize = Math.min(raw.getWidth(), raw.getHeight());
        int sx = (raw.getWidth() - srcSize) / 2;
        int sy = (raw.getHeight() - srcSize) / 2;

        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new RoundRectangle2D.Double(0, 0, size, size, 12, 12));
        g2.drawImage(raw, 0, 0, size, size, sx, sy, sx + srcSize, sy + srcSize, null);
        g2.dispose();

        if (grayscale) {
            ColorConvertOp op = new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null);
            BufferedImage gray = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            op.filter(scaled, gray);
            Graphics2D gOverlay = gray.createGraphics();
            gOverlay.setClip(new RoundRectangle2D.Double(0, 0, size, size, 12, 12));
            gOverlay.setColor(new Color(242, 240, 235, 95));
            gOverlay.fillRect(0, 0, size, size);
            gOverlay.dispose();
            scaled = gray;
        }

        ASSET_CACHE.put(cacheKey, scaled);
        return scaled;
    }

    private static JLabel createScaledLogoLabel(String fileName, int targetHeight) {
        BufferedImage img = loadLogoImage(fileName);
        if (img == null || img.getHeight() <= 0) {
            return null;
        }
        int targetWidth = Math.max(1, (int) Math.round((double) img.getWidth() * targetHeight / img.getHeight()));
        BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(img, 0, 0, targetWidth, targetHeight, null);
        g2.dispose();
        return new JLabel(new ImageIcon(scaled));
    }

    private static class ForeBrandMark extends JComponent {

        private final BufferedImage markImage;

        public ForeBrandMark() {
            this.markImage = loadLogoImage("fore_mark.png");
            setPreferredSize(new Dimension(42, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            if (markImage != null) {
                g2.setColor(FORE_SAGE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                int pad = 5;
                int avail = Math.min(getWidth(), getHeight()) - pad * 2;
                int drawW = Math.max(1,
                        (int) Math.round((double) markImage.getWidth() * avail / markImage.getHeight()));
                int drawX = (getWidth() - drawW) / 2;
                g2.drawImage(markImage, drawX, pad, drawW, avail, null);
            } else {
                g2.setColor(FORE_GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(11, 13, 16, 15, 3, 3);
                g2.drawLine(9, 13, 29, 13);
            }
            g2.dispose();
        }
    }

    private static class MenuThumbnail extends JComponent {

        private final Category category;
        private final boolean muted;
        private final int size;
        private final BufferedImage photo;

        public MenuThumbnail(MenuItem item, boolean muted, int size) {
            this.category = item.getCategory();
            this.muted = muted;
            this.size = size;
            this.photo = loadMenuPhoto(item, size, muted);
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (photo != null) {
                g2.drawImage(photo, 0, 0, null);
                g2.setColor(BORDER_HAIRLINE);
                g2.draw(new RoundRectangle2D.Double(0, 0, size - 1, size - 1, 12, 12));
                g2.dispose();
                return;
            }

            g2.setColor(muted ? new Color(230, 228, 223) : FORE_SAGE);
            g2.fillRoundRect(0, 0, size, size, 12, 12);

            Color stroke = muted ? TEXT_SECONDARY : FORE_GREEN;
            g2.setColor(stroke);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int offset = (size - 54) / 2;
            g2.translate(offset, offset);
            if (category == Category.PASTRY) {
                g2.drawArc(12, 19, 30, 18, 0, 180);
                g2.drawLine(12, 28, 42, 28);
                g2.drawLine(21, 20, 23, 28);
                g2.drawLine(33, 20, 31, 28);
            } else {
                int[] xPts = { 17, 37, 34, 20 };
                int[] yPts = { 18, 18, 41, 41 };
                g2.drawPolygon(xPts, yPts, 4);
                g2.drawLine(15, 18, 39, 18);
                g2.drawLine(27, 11, 27, 18);
                if (category == Category.SIGNATURE) {
                    g2.fillOval(25, 26, 5, 7);
                }
            }
            g2.dispose();
        }
    }

    private static class OrderProgressTracker extends JComponent {

        private final OrderStatus status;

        public OrderProgressTracker(OrderStatus status) {
            this.status = status;
            setPreferredSize(new Dimension(320, 118));
            setMinimumSize(new Dimension(220, 118));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (status == OrderStatus.CANCELLED) {
                g2.setColor(CRIMSON_BG);
                g2.fillRoundRect(0, 26, getWidth(), 56, 10, 10);
                g2.setColor(CRIMSON_FG);
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
                String msg = "Pesanan ini telah dibatalkan. Stok menu sudah dikembalikan.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, Math.max(14, (getWidth() - fm.stringWidth(msg)) / 2), 59);
                g2.dispose();
                return;
            }

            String[] steps = { "UNPAID", "Diproses", "Siap Diambil", "Selesai" };
            int activeIdx = switch (status) {
                case UNPAID ->
                    0;
                case PAID ->
                    1;
                case READY ->
                    2;
                case COMPLETED ->
                    3;
                default ->
                    0;
            };

            int w = getWidth();
            int padX = Math.max(66, w / 8);
            double usableW = Math.max(140.0, w - padX * 2.0);
            int yCircle = 42;
            int radius = 20;

            int[] centers = new int[steps.length];
            for (int i = 0; i < steps.length; i++) {
                centers[i] = (int) Math.round(padX + (i * usableW) / (steps.length - 1));
            }

            for (int i = 0; i < steps.length - 1; i++) {
                g2.setColor(i < activeIdx ? FORE_GREEN : BORDER_HAIRLINE);
                g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(centers[i], yCircle, centers[i + 1], yCircle);
            }

            Font numFont = new Font(FONT_FAMILY, Font.BOLD, 15);
            Font lblFont = new Font(FONT_FAMILY, Font.BOLD, 13);
            FontMetrics fmNum = g2.getFontMetrics(numFont);
            FontMetrics fmLbl = g2.getFontMetrics(lblFont);

            for (int i = 0; i < steps.length; i++) {
                int cx = centers[i];
                boolean reached = i <= activeIdx;
                boolean isCurrent = (i == activeIdx);
                boolean isCurrentUnpaid = (i == 0 && activeIdx == 0);

                if (isCurrent) {
                    g2.setColor(isCurrentUnpaid ? AMBER_BG : FORE_SAGE);
                    g2.fillOval(cx - (radius + 7), yCircle - (radius + 7), (radius + 7) * 2, (radius + 7) * 2);
                }

                Color dotColor = isCurrentUnpaid ? AMBER_FG : (reached ? FORE_GREEN : BORDER_HAIRLINE);
                g2.setColor(dotColor);
                g2.fillOval(cx - radius, yCircle - radius, radius * 2, radius * 2);

                g2.setFont(numFont);
                g2.setColor(reached ? Color.WHITE : TEXT_SECONDARY);
                String num = String.valueOf(i + 1);
                g2.drawString(num, cx - fmNum.stringWidth(num) / 2,
                        yCircle + (fmNum.getAscent() - fmNum.getDescent()) / 2);

                g2.setFont(lblFont);
                g2.setColor(isCurrent ? (isCurrentUnpaid ? AMBER_FG : FORE_GREEN)
                        : (reached ? TEXT_PRIMARY : TEXT_SECONDARY));
                g2.drawString(steps[i], cx - fmLbl.stringWidth(steps[i]) / 2, yCircle + radius + 26);
            }
            g2.dispose();
        }
    }

    private static void applyModernScrollbars(Container root) {
        for (Component comp : root.getComponents()) {
            if (comp instanceof JScrollPane scroll) {
                styleModernScrollPane(scroll);
            }
            if (comp instanceof Container child) {
                applyModernScrollbars(child);
            }
        }
    }

    private static void styleModernScrollPane(JScrollPane scroll) {
        Color trackBg = scroll.getViewport() != null ? scroll.getViewport().getBackground() : BG_CANVAS;
        scroll.setBackground(trackBg);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JScrollBar vBar = scroll.getVerticalScrollBar();
        vBar.setUI(new ModernScrollBarUI());
        vBar.setBackground(trackBg);
        vBar.setUnitIncrement(16);

        JScrollBar hBar = scroll.getHorizontalScrollBar();
        hBar.setUI(new ModernScrollBarUI());
        hBar.setBackground(trackBg);
        hBar.setUnitIncrement(16);
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        private static final int THICKNESS = 9;
        private static final Color THUMB_IDLE = new Color(206, 203, 196);
        private static final Color THUMB_HOVER = new Color(146, 158, 143);

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return scrollbar.getOrientation() == JScrollBar.VERTICAL
                    ? new Dimension(THICKNESS, 0)
                    : new Dimension(0, THICKNESS);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(scrollbar.getBackground());
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color thumbColor = isDragging
                    ? FORE_GREEN
                    : (isThumbRollover() ? THUMB_HOVER : THUMB_IDLE);
            g2.setColor(thumbColor);

            int pad = 2;
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
                int w = Math.max(4, thumbBounds.width - pad * 2);
                g2.fillRoundRect(thumbBounds.x + pad, thumbBounds.y + 2, w, Math.max(16, thumbBounds.height - 4), w, w);
            } else {
                int h = Math.max(4, thumbBounds.height - pad * 2);
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + pad, Math.max(16, thumbBounds.width - 4), h, h, h);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        launch(true);
    }

    public static void launch(boolean exitOnClose) {
        POSTheme.setup();
        LocalDataStore.getInstance();
        SwingUtilities.invokeLater(() -> {
            KioskApp app = new KioskApp();
            app.setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
            app.setVisible(true);
        });
    }
}