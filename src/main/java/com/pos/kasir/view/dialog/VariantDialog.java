package com.pos.kasir.view.dialog;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.model.Product;
import com.pos.core.model.ProductVariant;
import com.pos.ui.theme.POSTheme;
import com.pos.core.config.AppConfig;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Dialog pemilihan varian ukuran (SMALL / REGULAR / LARGE), qty, dan catatan kustom
 * dengan animasi hover & seleksi yang seragam pada semua pilihan ukuran.
 */
public class VariantDialog extends JDialog {
    private boolean confirmed = false;
    private ProductVariant selectedVariant;
    private int qty = 1;
    private String customNote = "";

    private final List<VariantOptionCard> variantCards = new ArrayList<>();
    private JLabel lblQty;
    private JLabel lblBtnTotal;
    private JTextField txtNote;

    public VariantDialog(Window owner, Product product) {
        super(owner, "Pilih Varian Menu", ModalityType.APPLICATION_MODAL);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // Header: Product Name & Description
        JPanel pnlHeader = new JPanel();
        pnlHeader.setLayout(new BoxLayout(pnlHeader, BoxLayout.Y_AXIS));
        pnlHeader.setOpaque(false);

        JLabel lblCat = new JLabel(product.getNamaKategori().toUpperCase());
        lblCat.setFont(POSTheme.fontBold(11));
        lblCat.setForeground(POSTheme.GREEN_BOTANICAL);

        JLabel lblName = new JLabel(product.getNamaProduk());
        lblName.setFont(POSTheme.fontTitle(20));
        lblName.setForeground(POSTheme.TEXT_TITLE);

        JLabel lblDesc = new JLabel("<html><body style='width:350px'>"
                + (product.getDeskripsi() != null ? product.getDeskripsi() : "")
                + "</body></html>");
        lblDesc.setFont(POSTheme.fontRegular(12));
        lblDesc.setForeground(POSTheme.TEXT_MUTED);

        pnlHeader.add(lblCat);
        pnlHeader.add(Box.createRigidArea(new Dimension(0, 4)));
        pnlHeader.add(lblName);
        pnlHeader.add(Box.createRigidArea(new Dimension(0, 6)));
        pnlHeader.add(lblDesc);
        root.add(pnlHeader, BorderLayout.NORTH);

        // Center: Size options + Quick Note + Qty
        JPanel pnlBody = new JPanel();
        pnlBody.setLayout(new BoxLayout(pnlBody, BoxLayout.Y_AXIS));
        pnlBody.setOpaque(false);

        String catLower = product.getNamaKategori() != null ? product.getNamaKategori().toLowerCase() : "";
        boolean isFood = catLower.contains("deli") || catLower.contains("food")
                || catLower.contains("makan") || catLower.contains("pastry") || catLower.contains("snack");
        boolean isNonCoffee = catLower.contains("non-coffee") || catLower.contains("tea");

        JLabel lblSizeTitle = new JLabel(isFood ? "Ukuran Porsi" : "Ukuran Cup");
        lblSizeTitle.setFont(POSTheme.fontBold(13));
        lblSizeTitle.setForeground(POSTheme.TEXT_TITLE);
        lblSizeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlBody.add(lblSizeTitle);
        pnlBody.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel pnlSizes = new JPanel(new GridLayout(1, Math.max(1, product.getVariants().size()), 10, 0));
        pnlSizes.setOpaque(false);
        pnlSizes.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlSizes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        pnlSizes.setPreferredSize(new Dimension(370, 68));

        for (ProductVariant v : product.getVariants()) {
            VariantOptionCard card = new VariantOptionCard(v, () -> {
                selectedVariant = v;
                updateStyles();
                updateTotalLabel();
            });
            variantCards.add(card);
            pnlSizes.add(card);

            if (selectedVariant == null && v.isAvailable()) {
                selectedVariant = v;
                card.setSelected(true, false);
            }
        }
        pnlBody.add(pnlSizes);
        pnlBody.add(Box.createRigidArea(new Dimension(0, 16)));

        // Custom Note
        JLabel lblNoteTitle = new JLabel("Catatan Kustom (Opsional)");
        lblNoteTitle.setFont(POSTheme.fontBold(13));
        lblNoteTitle.setForeground(POSTheme.TEXT_TITLE);
        lblNoteTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlBody.add(lblNoteTitle);
        pnlBody.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel pnlChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pnlChips.setOpaque(false);
        pnlChips.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] presets = isFood
                ? new String[]{"Hangatkan", "Potong 2", "Pisah Saus", "Tanpa Sendok"}
                : (isNonCoffee
                ? new String[]{"Less Sugar", "Normal Ice", "Less Ice", "No Ice"}
                : new String[]{"Less Sugar", "Normal Ice", "Less Ice", "Extra Shot"});
        for (String preset : presets) {
            JButton chip = new JButton(preset);
            chip.setFont(POSTheme.fontRegular(11));
            chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
            chip.putClientProperty(FlatClientProperties.STYLE,
                    "background:#F1F3EF; foreground:#2D2424; hoverBackground:#EBF3ED; hoverForeground:#135428; pressedBackground:#DCEADF; borderWidth:0; arc:14; margin:4,10,4,10");
            chip.addActionListener(e -> appendPresetNote(preset));
            pnlChips.add(chip);
        }
        pnlBody.add(pnlChips);
        pnlBody.add(Box.createRigidArea(new Dimension(0, 8)));

        txtNote = new JTextField();
        String notePlaceholder = isFood
                ? "Contoh: Tolong dihangatkan, potong 2..."
                : (isNonCoffee ? "Contoh: Less sugar, pisah es..." : "Contoh: Less sugar, extra shot...");
        txtNote.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, notePlaceholder);
        txtNote.putClientProperty(FlatClientProperties.STYLE, "arc:10; margin:6,12,6,12");
        txtNote.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlBody.add(txtNote);
        pnlBody.add(Box.createRigidArea(new Dimension(0, 16)));

        // Qty Row
        JPanel pnlQtyRow = new JPanel(new BorderLayout());
        pnlQtyRow.setOpaque(false);
        pnlQtyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlQtyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel lblQtyTitle = new JLabel("Jumlah");
        lblQtyTitle.setFont(POSTheme.fontBold(13));

        JPanel pnlStepper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlStepper.setOpaque(false);
        JButton btnMin = createStepperBtn("-");
        lblQty = new JLabel("1", SwingConstants.CENTER);
        lblQty.setFont(POSTheme.fontBold(16));
        lblQty.setPreferredSize(new Dimension(28, 30));
        JButton btnPlus = createStepperBtn("+");

        btnMin.addActionListener(e -> {
            if (qty > 1) {
                qty--;
                lblQty.setText(String.valueOf(qty));
                updateTotalLabel();
            }
        });
        btnPlus.addActionListener(e -> {
            if (qty < product.getStok()) {
                qty++;
                lblQty.setText(String.valueOf(qty));
                updateTotalLabel();
            }
        });

        pnlStepper.add(btnMin);
        pnlStepper.add(lblQty);
        pnlStepper.add(btnPlus);
        pnlQtyRow.add(lblQtyTitle, BorderLayout.WEST);
        pnlQtyRow.add(pnlStepper, BorderLayout.EAST);
        pnlBody.add(pnlQtyRow);

        root.add(pnlBody, BorderLayout.CENTER);

        // Footer buttons
        JPanel pnlFooter = new JPanel(new BorderLayout(10, 0));
        pnlFooter.setOpaque(false);

        JButton btnCancel = new JButton("Batal");
        btnCancel.setPreferredSize(new Dimension(95, 44));
        btnCancel.setFont(POSTheme.fontBold(13));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.putClientProperty(FlatClientProperties.STYLE,
                "background:#F1F3EF; foreground:#2D2424; hoverBackground:#E2E6DF; pressedBackground:#D5DBD1; borderWidth:0; arc:12");
        btnCancel.addActionListener(e -> dispose());

        lblBtnTotal = new JLabel("", SwingConstants.CENTER);
        JButton btnAdd = new JButton();
        btnAdd.setLayout(new BorderLayout());
        btnAdd.setPreferredSize(new Dimension(240, 44));
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.putClientProperty(FlatClientProperties.STYLE,
                "background:#135428; foreground:#FFFFFF; hoverBackground:#1D6A36; pressedBackground:#0E401E; borderWidth:0; arc:12");
        lblBtnTotal.setFont(POSTheme.fontBold(14));
        lblBtnTotal.setForeground(Color.WHITE);
        btnAdd.add(lblBtnTotal, BorderLayout.CENTER);
        btnAdd.addActionListener(e -> {
            if (selectedVariant == null) return;
            customNote = txtNote.getText().trim();
            confirmed = true;
            dispose();
        });

        pnlFooter.add(btnCancel, BorderLayout.WEST);
        pnlFooter.add(btnAdd, BorderLayout.CENTER);
        root.add(pnlFooter, BorderLayout.SOUTH);

        setContentPane(root);
        updateStyles();
        updateTotalLabel();
        pack();
        setLocationRelativeTo(owner);
    }

    private JButton createStepperBtn(String txt) {
        JButton b = new JButton(txt);
        b.setPreferredSize(new Dimension(34, 34));
        b.setFont(POSTheme.fontBold(15));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "background:#F1F3EF; foreground:#2D2424; hoverBackground:#E2E6DF; pressedBackground:#D5DBD1; borderWidth:0; arc:10");
        return b;
    }

    private void appendPresetNote(String preset) {
        String curr = txtNote.getText().trim();
        if (curr.isEmpty()) {
            txtNote.setText(preset);
        } else if (!curr.toLowerCase().contains(preset.toLowerCase())) {
            txtNote.setText(curr + ", " + preset);
        }
    }

    private void updateStyles() {
        for (VariantOptionCard card : variantCards) {
            card.setSelected(card.getVariant() == selectedVariant, true);
        }
    }

    private void updateTotalLabel() {
        int price = selectedVariant != null ? selectedVariant.getHarga() : 0;
        lblBtnTotal.setText("Tambah • " + AppConfig.formatRupiah(price * qty));
    }

    public boolean isConfirmed() { return confirmed; }
    public ProductVariant getSelectedVariant() { return selectedVariant; }
    public int getQty() { return qty; }
    public String getCustomNote() { return customNote; }

    /**
     * Kartu pilihan ukuran kustom dengan animasi transisi warna, border, dan hover yang halus.
     */
    private static class VariantOptionCard extends JPanel {
        private final ProductVariant variant;
        private final JLabel lblSize;
        private final JLabel lblPrice;

        private boolean selected = false;
        private boolean hovered = false;
        private float selectProgress = 0f; // 0.0 -> 1.0
        private float hoverProgress = 0f;  // 0.0 -> 1.0
        private final Timer animTimer;

        VariantOptionCard(ProductVariant variant, Runnable onSelect) {
            this.variant = variant;
            setOpaque(false);
            setLayout(new GridBagLayout());
            if (variant.isAvailable()) {
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

            lblSize = new JLabel(variant.getSizeLabel(), SwingConstants.CENTER);
            lblSize.setFont(POSTheme.fontBold(13));
            lblSize.setAlignmentX(Component.CENTER_ALIGNMENT);

            lblPrice = new JLabel(AppConfig.formatRupiah(variant.getHarga()), SwingConstants.CENTER);
            lblPrice.setFont(POSTheme.fontRegular(12));
            lblPrice.setAlignmentX(Component.CENTER_ALIGNMENT);

            content.add(lblSize);
            content.add(Box.createRigidArea(new Dimension(0, 2)));
            content.add(lblPrice);
            add(content);

            animTimer = new Timer(16, e -> stepAnimation());

            if (variant.isAvailable()) {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        startAnim();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        startAnim();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        onSelect.run();
                    }
                });
            }
            applyTextColors();
        }

        ProductVariant getVariant() {
            return variant;
        }

        void setSelected(boolean selected, boolean animate) {
            this.selected = selected;
            if (!animate) {
                selectProgress = selected ? 1f : 0f;
                applyTextColors();
                repaint();
            } else {
                startAnim();
            }
        }

        private void startAnim() {
            if (!animTimer.isRunning()) {
                animTimer.start();
            }
        }

        private void stepAnimation() {
            float targetSel = selected ? 1f : 0f;
            float targetHov = hovered ? 1f : 0f;
            float speed = 0.22f;

            selectProgress = approach(selectProgress, targetSel, speed);
            hoverProgress = approach(hoverProgress, targetHov, speed);

            applyTextColors();
            repaint();

            if (Math.abs(selectProgress - targetSel) < 0.01f
                    && Math.abs(hoverProgress - targetHov) < 0.01f) {
                selectProgress = targetSel;
                hoverProgress = targetHov;
                animTimer.stop();
                applyTextColors();
                repaint();
            }
        }

        private float approach(float current, float target, float step) {
            if (current < target) return Math.min(target, current + step);
            if (current > target) return Math.max(target, current - step);
            return current;
        }

        private void applyTextColors() {
            if (!variant.isAvailable()) {
                lblSize.setForeground(POSTheme.TEXT_MUTED);
                lblPrice.setForeground(POSTheme.TEXT_MUTED);
            } else if (selected || selectProgress > 0.5f) {
                lblSize.setForeground(POSTheme.GREEN_PRIMARY);
                lblPrice.setForeground(POSTheme.GREEN_PRIMARY);
            } else if (hovered) {
                lblSize.setForeground(POSTheme.GREEN_BOTANICAL);
                lblPrice.setForeground(POSTheme.ESPRESSO_DARK);
            } else {
                lblSize.setForeground(POSTheme.ESPRESSO_DARK);
                lblPrice.setForeground(POSTheme.TEXT_MUTED);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color bg;
            Color border;
            float strokeWidth;

            if (!variant.isAvailable()) {
                bg = new Color(244, 245, 242);
                border = POSTheme.BORDER;
                strokeWidth = 1f;
            } else {
                // Blend hover tint -> selected tint (#FFFFFF -> #F5F9F6 -> #EBF3ED)
                Color baseHover = blend(Color.WHITE, new Color(244, 248, 245), hoverProgress);
                bg = blend(baseHover, POSTheme.GREEN_SOFT, selectProgress);

                Color borderHover = blend(POSTheme.BORDER, POSTheme.GREEN_BOTANICAL, hoverProgress);
                border = blend(borderHover, POSTheme.GREEN_PRIMARY, selectProgress);
                strokeWidth = 1.2f + (0.4f * hoverProgress) + (1.0f * selectProgress);
            }

            float pad = strokeWidth / 2f + 0.5f;
            RoundRectangle2D.Float rect = new RoundRectangle2D.Float(pad, pad, w - pad * 2, h - pad * 2, 12, 12);

            g2.setColor(bg);
            g2.fill(rect);

            g2.setColor(border);
            g2.setStroke(new BasicStroke(strokeWidth));
            g2.draw(rect);

            g2.dispose();
            super.paintComponent(g);
        }

        private Color blend(Color c1, Color c2, float t) {
            float clamped = Math.max(0f, Math.min(1f, t));
            int r = Math.round(c1.getRed() + (c2.getRed() - c1.getRed()) * clamped);
            int g = Math.round(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * clamped);
            int b = Math.round(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * clamped);
            return new Color(r, g, b);
        }
    }
}
