package com.pos.admin.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.config.AppConfig;
import com.pos.core.dao.CategoryDAO;
import com.pos.core.dao.ProductDAO;
import com.pos.core.model.Category;
import com.pos.core.model.Product;
import com.pos.core.model.ProductVariant;
import com.pos.ui.components.LiveSearchHelper;
import com.pos.ui.components.ModernToggleSwitch;
import com.pos.ui.components.RoundedCardPanel;
import com.pos.ui.components.ToastBanner;
import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Modul Kontrol Stok & Toggle Ketersediaan Real-Time.
 * Seluruh operasi database berjalan asinkron (SwingWorker) dilengkapi loading bar FlatLaf
 * dan cache in-memory untuk filter/pencarian instan tanpa membekukan UI.
 */
public class StockRealtimePanel extends JPanel implements RefreshablePanel {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Runnable onStockBadgeChange;
    private final BiConsumer<String, ToastBanner.Type> onToast;
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final JComboBox<CategoryOpt> cmbCategory = new JComboBox<>();
    private final JComboBox<String> cmbStockState = new JComboBox<>(new String[]{
        "Semua Status Stok", "Hanya Bisa Dipesan", "Hanya Habis / Nonaktif"
    });
    private final JTextField txtSearch = new JTextField(18);
    private final JCheckBox chkAutoSync = new JCheckBox("Auto-Refresh (5 dtk)", true);
    private final JLabel lblCounterSummary = new JLabel("Memuat data stok...");
    private final JLabel lblLoadingText = new JLabel();
    private final JProgressBar loadingBar = new JProgressBar();
    private final JPanel loadingStrip = new JPanel(new BorderLayout(10, 0));

    private final GridLayout cardsGridLayout = new GridLayout(0, 3, 14, 14);
    private final JPanel cardsGrid = new JPanel(cardsGridLayout);
    private final DefaultListModel<String> activityLogModel = new DefaultListModel<>();
    private final Timer autoSyncTimer;

    private List<Product> cachedProducts = new ArrayList<>();
    private boolean suppressEvents = false;
    private final AtomicBoolean busy = new AtomicBoolean(false);

    public StockRealtimePanel(Runnable onStockBadgeChange, BiConsumer<String, ToastBanner.Type> onToast) {
        this.onStockBadgeChange = onStockBadgeChange;
        this.onToast = onToast;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        add(buildControlHeader(), BorderLayout.NORTH);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        cardsGrid.setOpaque(false);
        gridWrapper.add(cardsGrid, BorderLayout.NORTH);

        JScrollPane scrollCards = new JScrollPane(gridWrapper);
        scrollCards.setBorder(BorderFactory.createEmptyBorder());
        scrollCards.setOpaque(false);
        scrollCards.getViewport().setOpaque(false);
        scrollCards.getVerticalScrollBar().setUnitIncrement(16);

        scrollCards.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = scrollCards.getViewport().getWidth();
                int cols = w < 740 ? 2 : (w > 1180 ? 4 : 3);
                if (cardsGridLayout.getColumns() != cols) {
                    cardsGridLayout.setColumns(cols);
                    cardsGrid.revalidate();
                }
            }
        });

        add(scrollCards, BorderLayout.CENTER);
        add(buildActivityLogFooter(), BorderLayout.SOUTH);

        // Filter & pencarian langsung ke cachedProducts (instan 0ms tanpa query DB berulang)
        LiveSearchHelper.attachDocumentListener(txtSearch, this::renderFromCache);

        autoSyncTimer = new Timer(5000, e -> {
            if (isShowing() && chkAutoSync.isSelected() && !busy.get()) {
                reloadProductsAsync(false, null);
            }
        });
        autoSyncTimer.start();

        logActivity("Kontrol stok real-time aktif.");
        refreshData();
    }

    private RoundedCardPanel buildControlHeader() {
        RoundedCardPanel bar = new RoundedCardPanel(new BorderLayout(8, 8), 12, null);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JPanel leftFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftFilters.setOpaque(false);

        cmbCategory.setFont(POSTheme.fontRegular(12));
        cmbCategory.addActionListener(e -> {
            if (!suppressEvents) {
                renderFromCache();
            }
        });

        cmbStockState.setFont(POSTheme.fontRegular(12));
        cmbStockState.addActionListener(e -> renderFromCache());

        POSTheme.styleSearchField(txtSearch, "Cari produk atau kategori...");

        leftFilters.add(new JLabel("Kategori:"));
        leftFilters.add(cmbCategory);
        leftFilters.add(cmbStockState);
        leftFilters.add(txtSearch);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        chkAutoSync.setOpaque(false);
        chkAutoSync.setFont(POSTheme.fontSemiBold(12));
        chkAutoSync.setForeground(POSTheme.PRIMARY);

        JButton btnAllReady = POSTheme.createSuccessButton("Set Semua Tersedia");
        btnAllReady.addActionListener(e -> handleBulkStockUpdate(true));

        rightActions.add(chkAutoSync);
        rightActions.add(btnAllReady);

        topRow.add(leftFilters, BorderLayout.WEST);
        topRow.add(rightActions, BorderLayout.EAST);

        // Bottom summary + FlatLaf Loading Indicator Strip
        JPanel bottomRow = new JPanel(new BorderLayout(12, 6));
        bottomRow.setOpaque(false);

        lblCounterSummary.setFont(POSTheme.fontSemiBold(12));
        lblCounterSummary.setForeground(POSTheme.TEXT_SECONDARY);
        lblCounterSummary.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));

        loadingStrip.setOpaque(false);
        lblLoadingText.setFont(POSTheme.fontSemiBold(11));
        lblLoadingText.setForeground(POSTheme.PRIMARY);

        loadingBar.setIndeterminate(true);
        loadingBar.setPreferredSize(new Dimension(130, 6));
        loadingBar.setForeground(POSTheme.PRIMARY);
        loadingBar.putClientProperty(FlatClientProperties.STYLE, "arc:999");

        JPanel barWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 5));
        barWrap.setOpaque(false);
        barWrap.add(loadingBar);

        loadingStrip.add(lblLoadingText, BorderLayout.WEST);
        loadingStrip.add(barWrap, BorderLayout.EAST);
        loadingStrip.setVisible(false);

        bottomRow.add(lblCounterSummary, BorderLayout.WEST);
        bottomRow.add(loadingStrip, BorderLayout.EAST);

        bar.add(topRow, BorderLayout.NORTH);
        bar.add(bottomRow, BorderLayout.SOUTH);
        return bar;
    }

    private RoundedCardPanel buildActivityLogFooter() {
        RoundedCardPanel logCard = new RoundedCardPanel(new BorderLayout(0, 6), 12, null);
        logCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        logCard.setPreferredSize(new Dimension(0, 102));

        JLabel title = new JLabel("Log Perubahan Stok Real-Time");
        title.setFont(POSTheme.fontBold(12));
        title.setForeground(POSTheme.TEXT_PRIMARY);

        JList<String> logList = new JList<>(activityLogModel);
        logList.setFont(POSTheme.fontRegular(12));
        logList.setForeground(POSTheme.TEXT_SECONDARY);
        JScrollPane sp = new JScrollPane(logList);
        sp.setBorder(BorderFactory.createLineBorder(POSTheme.BORDER_COLOR));

        logCard.add(title, BorderLayout.NORTH);
        logCard.add(sp, BorderLayout.CENTER);
        return logCard;
    }

    private void setLoading(boolean active, String message) {
        loadingStrip.setVisible(active);
        if (active) {
            lblLoadingText.setText(message != null ? message : "Memproses...");
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
        }
        loadingStrip.revalidate();
        loadingStrip.repaint();
    }

    @Override
    public void refreshData() {
        reloadProductsAsync(true, "Memuat data stok...");
    }

    private void reloadProductsAsync(boolean includeCategories, String loadingMsg) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        if (loadingMsg != null) {
            setLoading(true, loadingMsg);
        }

        new SwingWorker<FetchPayload, Void>() {
            @Override
            protected FetchPayload doInBackground() {
                List<Category> cats = includeCategories ? categoryDAO.findAll() : null;
                List<Product> prods = productDAO.findAll();
                return new FetchPayload(cats, prods);
            }

            @Override
            protected void done() {
                try {
                    FetchPayload payload = get();
                    if (payload.categories != null) {
                        updateCategoryCombo(payload.categories);
                    }
                    cachedProducts = payload.products != null ? payload.products : new ArrayList<>();
                    renderFromCache();
                } catch (Exception ignored) {
                } finally {
                    busy.set(false);
                    setLoading(false, null);
                }
            }
        }.execute();
    }

    private void updateCategoryCombo(List<Category> categories) {
        suppressEvents = true;
        CategoryOpt prev = (CategoryOpt) cmbCategory.getSelectedItem();
        Integer prevId = prev != null ? prev.id : null;

        cmbCategory.removeAllItems();
        cmbCategory.addItem(new CategoryOpt(null, "Semua Kategori"));
        for (Category c : categories) {
            cmbCategory.addItem(new CategoryOpt(c.getIdCategory(), c.getNamaKategori()));
        }
        if (prevId != null) {
            for (int i = 0; i < cmbCategory.getItemCount(); i++) {
                if (prevId.equals(cmbCategory.getItemAt(i).id)) {
                    cmbCategory.setSelectedIndex(i);
                    break;
                }
            }
        }
        suppressEvents = false;
    }

    private void runAsyncMutation(String loadingMessage, BooleanSupplier dbTask,
                                  Runnable onLocalCacheUpdate, Runnable onSuccessUi, Runnable onFailureUi) {
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        setLoading(true, loadingMessage);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return dbTask.getAsBoolean();
            }

            @Override
            protected void done() {
                boolean ok = false;
                try {
                    ok = Boolean.TRUE.equals(get());
                } catch (Exception ignored) {
                } finally {
                    busy.set(false);
                    setLoading(false, null);
                }

                if (ok) {
                    if (onLocalCacheUpdate != null) {
                        onLocalCacheUpdate.run();
                    }
                    renderFromCache();
                    if (onSuccessUi != null) {
                        onSuccessUi.run();
                    }
                    if (onStockBadgeChange != null) {
                        onStockBadgeChange.run();
                    }
                } else if (onFailureUi != null) {
                    onFailureUi.run();
                }
            }
        }.execute();
    }

    private void renderFromCache() {
        CategoryOpt catOpt = (CategoryOpt) cmbCategory.getSelectedItem();
        Integer catId = catOpt != null ? catOpt.id : null;
        int stateIdx = cmbStockState.getSelectedIndex();
        String kw = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        int orderableTotal = 0;
        int outTotal = 0;
        for (Product p : cachedProducts) {
            if (p.isBisaDipesan()) {
                orderableTotal++;
            } else {
                outTotal++;
            }
        }

        cardsGrid.removeAll();
        int shown = 0;
        for (Product p : cachedProducts) {
            if (catId != null && p.getIdCategory() != catId) {
                continue;
            }
            if (stateIdx == 1 && !p.isBisaDipesan()) {
                continue;
            }
            if (stateIdx == 2 && p.isBisaDipesan()) {
                continue;
            }
            if (!kw.isEmpty()) {
                boolean matchName = p.getNamaProduk().toLowerCase().contains(kw);
                boolean matchCat = p.getNamaKategori() != null && p.getNamaKategori().toLowerCase().contains(kw);
                if (!matchName && !matchCat) {
                    continue;
                }
            }
            cardsGrid.add(createProductStockCard(p));
            shown++;
        }

        if (shown == 0) {
            JLabel empty = new JLabel("Tidak ada produk yang cocok dengan filter saat ini.");
            empty.setFont(POSTheme.fontSemiBold(13));
            empty.setForeground(POSTheme.TEXT_SECONDARY);
            empty.setBorder(BorderFactory.createEmptyBorder(28, 12, 28, 12));
            cardsGrid.add(empty);
        }

        lblCounterSummary.setText(String.format(
                "Menampilkan %d dari %d Produk  •  Tersedia: %d  •  Habis / Nonaktif: %d",
                shown, cachedProducts.size(), orderableTotal, outTotal));

        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private RoundedCardPanel createProductStockCard(Product product) {
        boolean orderable = product.isBisaDipesan();
        Color topAccent = orderable ? POSTheme.PALETTE_LEAF : POSTheme.DANGER;
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(10, 8), 12, topAccent);
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 12, 14));

        JLabel thumb = new JLabel(POSTheme.loadRoundedThumbnail(product.getGambarPath(), 72, 62));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel catTag = new JLabel(product.getNamaKategori());
        catTag.setFont(POSTheme.fontSemiBold(11));
        catTag.setForeground(POSTheme.TEXT_SECONDARY);

        JLabel nameLbl = new JLabel(product.getNamaProduk());
        nameLbl.setFont(POSTheme.fontBold(14));
        nameLbl.setForeground(POSTheme.TEXT_PRIMARY);

        JLabel priceLbl = new JLabel("Mulai " + AppConfig.formatRupiah(product.getHargaMulai()));
        priceLbl.setFont(POSTheme.fontBold(12));
        priceLbl.setForeground(POSTheme.PALETTE_TEAL);

        info.add(catTag);
        info.add(Box.createVerticalStrut(2));
        info.add(nameLbl);
        info.add(Box.createVerticalStrut(3));
        info.add(priceLbl);

        JPanel topContent = new JPanel(new BorderLayout(10, 0));
        topContent.setOpaque(false);
        topContent.add(thumb, BorderLayout.WEST);
        topContent.add(info, BorderLayout.CENTER);

        JPanel middleControls = new JPanel(new BorderLayout(6, 4));
        middleControls.setOpaque(false);

        JPanel stockStepper = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        stockStepper.setOpaque(false);
        JLabel lblStokTitle = new JLabel("Stok:");
        lblStokTitle.setFont(POSTheme.fontSemiBold(11));

        JButton btnMinus = createTinyButton("-1");
        JLabel lblStokVal = new JLabel(String.valueOf(product.getStok()));
        lblStokVal.setFont(POSTheme.fontBold(12));
        lblStokVal.setForeground(product.getStok() > 0 ? POSTheme.PRIMARY : POSTheme.DANGER);
        lblStokVal.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        JButton btnPlus = createTinyButton("+1");

        btnMinus.addActionListener(e -> {
            int next = Math.max(0, product.getStok() - 1);
            runAsyncMutation(
                    "Memperbarui stok " + product.getNamaProduk() + "...",
                    () -> productDAO.updateStockCount(product.getIdProduct(), next),
                    () -> {
                        product.setStok(next);
                        product.setUpdatedAt(LocalDateTime.now());
                    },
                    () -> {
                        logActivity("Stok '" + product.getNamaProduk() + "' dikurangi menjadi " + next + ".");
                        notifyToast("Stok " + product.getNamaProduk() + " -> " + next, ToastBanner.Type.INFO);
                    },
                    () -> notifyToast("Gagal memperbarui stok.", ToastBanner.Type.ERROR)
            );
        });
        btnPlus.addActionListener(e -> {
            int next = product.getStok() + 1;
            runAsyncMutation(
                    "Memperbarui stok " + product.getNamaProduk() + "...",
                    () -> productDAO.updateStockCount(product.getIdProduct(), next),
                    () -> {
                        product.setStok(next);
                        product.setUpdatedAt(LocalDateTime.now());
                    },
                    () -> {
                        logActivity("Stok '" + product.getNamaProduk() + "' ditambah menjadi " + next + ".");
                        notifyToast("Stok " + product.getNamaProduk() + " -> " + next, ToastBanner.Type.SUCCESS);
                    },
                    () -> notifyToast("Gagal memperbarui stok.", ToastBanner.Type.ERROR)
            );
        });

        stockStepper.add(lblStokTitle);
        stockStepper.add(btnMinus);
        stockStepper.add(lblStokVal);
        stockStepper.add(btnPlus);

        JPanel variantChips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        variantChips.setOpaque(false);
        for (ProductVariant v : product.getVariants()) {
            JButton chip = new JButton(v.getShortCode());
            chip.setToolTipText("Klik untuk ubah ukuran " + v.getUkuran() + " (" + AppConfig.formatRupiah(v.getHarga()) + ")");
            chip.setFont(POSTheme.fontBold(10));
            chip.setFocusPainted(false);
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (v.isAvailable()) {
                chip.putClientProperty(FlatClientProperties.STYLE,
                        "background:#E5F5E3; foreground:#135621; borderWidth:0; arc:8; margin:2,8,2,8");
            } else {
                chip.putClientProperty(FlatClientProperties.STYLE,
                        "background:#FDF0F0; foreground:#C82832; borderWidth:0; arc:8; margin:2,8,2,8");
            }
            chip.addActionListener(e -> {
                boolean nextVarState = !v.isAvailable();
                runAsyncMutation(
                        "Menyimpan status varian " + v.getShortCode() + "...",
                        () -> productDAO.updateVariantAvailability(v.getIdVariant(), nextVarState),
                        () -> {
                            v.setAvailable(nextVarState);
                            product.setUpdatedAt(LocalDateTime.now());
                        },
                        () -> {
                            logActivity("Ukuran " + v.getUkuran() + " pada '" + product.getNamaProduk() + "' -> "
                                    + (nextVarState ? "TERSEDIA" : "HABIS") + ".");
                            notifyToast(product.getNamaProduk() + " (" + v.getUkuran() + ") "
                                    + (nextVarState ? "TERSEDIA" : "HABIS"),
                                    nextVarState ? ToastBanner.Type.SUCCESS : ToastBanner.Type.WARNING);
                        },
                        () -> notifyToast("Gagal memperbarui varian.", ToastBanner.Type.ERROR)
                );
            });
            variantChips.add(chip);
        }

        middleControls.add(stockStepper, BorderLayout.WEST);
        middleControls.add(variantChips, BorderLayout.EAST);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, POSTheme.BORDER_COLOR));

        JLabel updatedLbl = new JLabel(product.getUpdatedAt() != null
                ? "Update: " + product.getUpdatedAt().format(DateTimeFormatter.ofPattern("HH:mm"))
                : "Real-Time");
        updatedLbl.setFont(POSTheme.fontRegular(11));
        updatedLbl.setForeground(POSTheme.TEXT_SECONDARY);

        ModernToggleSwitch toggle = new ModernToggleSwitch(product.isAvailable(), null);
        toggle.setOnToggle(newState -> runAsyncMutation(
                "Menyimpan status " + product.getNamaProduk() + "...",
                () -> productDAO.updateStockAvailability(product.getIdProduct(), newState),
                () -> {
                    product.setAvailable(newState);
                    product.setUpdatedAt(LocalDateTime.now());
                },
                () -> {
                    logActivity("Status '" + product.getNamaProduk() + "' diubah menjadi "
                            + (newState ? "TERSEDIA" : "STOK HABIS") + ".");
                    notifyToast(product.getNamaProduk() + " -> " + (newState ? "TERSEDIA" : "STOK HABIS"),
                            newState ? ToastBanner.Type.SUCCESS : ToastBanner.Type.WARNING);
                },
                () -> {
                    toggle.setSelectedQuietly(!newState);
                    JOptionPane.showMessageDialog(this, "Gagal memperbarui status stok ke database.",
                            "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
        ));

        JPanel toggleWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        toggleWrap.setOpaque(false);
        toggleWrap.add(toggle);

        bottomBar.add(updatedLbl, BorderLayout.WEST);
        bottomBar.add(toggleWrap, BorderLayout.EAST);

        JPanel bodyStack = new JPanel(new BorderLayout(0, 8));
        bodyStack.setOpaque(false);
        bodyStack.add(topContent, BorderLayout.NORTH);
        bodyStack.add(middleControls, BorderLayout.SOUTH);

        card.add(bodyStack, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);
        return card;
    }

    private JButton createTinyButton(String text) {
        JButton b = new JButton(text);
        b.setFont(POSTheme.fontBold(10));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "background:#F1F3EF; foreground:#24201F; hoverBackground:#EAF3EC; borderWidth:0; arc:8; margin:2,7,2,7");
        return b;
    }

    private void handleBulkStockUpdate(boolean available) {
        CategoryOpt catOpt = (CategoryOpt) cmbCategory.getSelectedItem();
        Integer catId = catOpt != null ? catOpt.id : null;
        String scope = catOpt != null ? catOpt.label : "Semua Kategori";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Tandai seluruh menu pada '" + scope + "' menjadi TERSEDIA?",
                "Konfirmasi Restock Massal", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        if (!busy.compareAndSet(false, true)) {
            return;
        }
        setLoading(true, "Memperbarui stok massal...");

        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                int count = productDAO.setAllStockByCategory(catId, available);
                cachedProducts = productDAO.findAll();
                return count;
            }

            @Override
            protected void done() {
                try {
                    int count = get();
                    renderFromCache();
                    logActivity("Restock massal berhasil: " + count + " produk pada '" + scope + "' diset TERSEDIA.");
                    notifyToast("Restock massal berhasil (" + count + " produk tersedia).", ToastBanner.Type.SUCCESS);
                    if (onStockBadgeChange != null) {
                        onStockBadgeChange.run();
                    }
                } catch (Exception ignored) {
                    notifyToast("Gagal memperbarui stok massal.", ToastBanner.Type.ERROR);
                } finally {
                    busy.set(false);
                    setLoading(false, null);
                }
            }
        }.execute();
    }

    private void logActivity(String message) {
        String entry = "[" + LocalTime.now().format(TIME_FMT) + "]  " + message;
        activityLogModel.add(0, entry);
        if (activityLogModel.size() > 50) {
            activityLogModel.removeElementAt(activityLogModel.size() - 1);
        }
    }

    private void notifyToast(String msg, ToastBanner.Type type) {
        if (onToast != null) {
            onToast.accept(msg, type);
        }
    }

    private static class FetchPayload {
        final List<Category> categories;
        final List<Product> products;

        FetchPayload(List<Category> categories, List<Product> products) {
            this.categories = categories;
            this.products = products;
        }
    }

    private static class CategoryOpt {
        final Integer id;
        final String label;

        CategoryOpt(Integer id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
