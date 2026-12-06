package com.pos.ui.theme;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Design System & Tema FlatLaf terpadu untuk seluruh aplikasi Fore Coffee POS
 * (MainLauncher, App Kiosk, App Kasir, dan App Admin).
 *
 * Prinsip visual: Minimalis, bersih, terang, konsisten menggunakan FlatLightLaf,
 * sudut membulat seragam (arc = 10), tipografi Segoe UI, dan palet warna brand Fore Coffee.
 */
public final class POSTheme {

    // 5 Warna Resmi Palet Brand Fore Coffee
    public static final Color PALETTE_OLIVE = new Color(0x30, 0x56, 0x1D);    // #30561D
    public static final Color PALETTE_LEAF = new Color(0x2F, 0x70, 0x20);     // #2F7020
    public static final Color PALETTE_EMERALD = new Color(0x13, 0x56, 0x21);  // #135621
    public static final Color PALETTE_ESPRESSO = new Color(0x24, 0x20, 0x1F); // #24201F
    public static final Color PALETTE_TEAL = new Color(0x0D, 0x45, 0x5C);     // #0D455C

    // Surface & Canvas Minimalis (Seragam di 4 Aplikasi)
    public static final Color BG_MAIN = new Color(0xF7, 0xF8, 0xF6);          // #F7F8F6
    public static final Color BG_APP = BG_MAIN;
    public static final Color BG_CARD = Color.WHITE;
    public static final Color CARD_BG = Color.WHITE;
    public static final Color ROW_ALT = new Color(0xFA, 0xFB, 0xFA);          // #FAFBFA
    public static final Color ROW_SELECT = new Color(0xE8, 0xF3, 0xEA);       // #E8F3EA

    // Sidebar Terang Minimalis (Seragam antara Kasir & Admin)
    public static final Color SIDEBAR_BG = Color.WHITE;
    public static final Color SIDEBAR_HOVER = new Color(0xEA, 0xF3, 0xEC);    // #EAF3EC
    public static final Color SIDEBAR_ACTIVE = PALETTE_EMERALD;

    // Semantic Accent Tokens
    public static final Color PRIMARY = PALETTE_EMERALD;
    public static final Color PRIMARY_DARK = PALETTE_OLIVE;
    public static final Color PRIMARY_SOFT = new Color(0xEA, 0xF3, 0xEC);     // #EAF3EC

    public static final Color SUCCESS = PALETTE_LEAF;
    public static final Color SUCCESS_SOFT = new Color(0xE5, 0xF5, 0xE3);     // #E5F5E3

    public static final Color INFO = PALETTE_TEAL;
    public static final Color INFO_SOFT = new Color(0xE6, 0xF0, 0xF4);        // #E6F0F4

    public static final Color DANGER = new Color(0xC8, 0x28, 0x32);           // #C82832
    public static final Color DANGER_SOFT = new Color(0xFD, 0xF0, 0xF0);      // #FDF0F0

    public static final Color WARNING = new Color(0xB8, 0x6B, 0x11);          // #B86B11
    public static final Color WARNING_SOFT = new Color(0xFE, 0xF6, 0xE6);     // #FEF6E6

    // Typography & Hairline Borders
    public static final Color TEXT_PRIMARY = PALETTE_ESPRESSO;
    public static final Color TEXT_TITLE = PALETTE_ESPRESSO;
    public static final Color TEXT_SECONDARY = new Color(0x6B, 0x72, 0x6D);   // #6B726D
    public static final Color TEXT_MUTED = TEXT_SECONDARY;
    public static final Color BORDER_COLOR = new Color(0xE4, 0xE7, 0xE2);     // #E4E7E2
    public static final Color BORDER = BORDER_COLOR;

    // Alias Semantik Terpadu untuk Modul POS Kasir & Kiosk
    public static final Color GREEN_OLIVE = PALETTE_OLIVE;
    public static final Color GREEN_BOTANICAL = PALETTE_LEAF;
    public static final Color GREEN_PRIMARY = PALETTE_EMERALD;
    public static final Color ESPRESSO_DARK = PALETTE_ESPRESSO;
    public static final Color SLATE_TEAL = PALETTE_TEAL;

    public static final Color GREEN_SOFT = PRIMARY_SOFT;
    public static final Color TEAL_SOFT = INFO_SOFT;
    public static final Color OLIVE_SOFT = new Color(0xEE, 0xF2, 0xE9);
    public static final Color AMBER_WARM = WARNING;
    public static final Color AMBER_SOFT = WARNING_SOFT;

    // FlatLaf Style Tokens
    public static final String STYLE_BTN_PRIMARY =
            "background:#135621; foreground:#FFFFFF; hoverBackground:#1B6B2C; pressedBackground:#0F451A; "
            + "disabledBackground:#E4E7E2; disabledText:#949B96; borderWidth:0; arc:10; margin:8,16,8,16";
    public static final String STYLE_BTN_SUCCESS =
            "background:#2F7020; foreground:#FFFFFF; hoverBackground:#255B19; pressedBackground:#1D4814; "
            + "borderWidth:0; arc:10; margin:8,16,8,16";
    public static final String STYLE_BTN_TEAL =
            "background:#0D455C; foreground:#FFFFFF; hoverBackground:#125975; pressedBackground:#093345; "
            + "borderWidth:0; arc:10; margin:8,16,8,16";
    public static final String STYLE_BTN_SECONDARY =
            "background:#FFFFFF; foreground:#24201F; hoverBackground:#EAF3EC; hoverForeground:#135621; "
            + "pressedBackground:#DCECE0; borderWidth:1; borderColor:#E4E7E2; arc:10; margin:8,16,8,16";
    public static final String STYLE_BTN_DANGER =
            "background:#FDF0F0; foreground:#C82832; hoverBackground:#F9DCDC; pressedBackground:#F4C7C9; "
            + "borderWidth:0; arc:10; margin:8,14,8,14";
    public static final String STYLE_INPUT =
            "arc:10; margin:7,12,7,12; background:#FAFBF9; borderColor:#DCE0D9; focusedBorderColor:#135621";

    private POSTheme() {
    }

    public static void setup() {
        try {
            UIManager.put("defaultFont", fontRegular(13));
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("CheckBox.arc", 6);
            UIManager.put("ProgressBar.arc", 10);

            UIManager.put("TextComponent.margin", new Insets(7, 11, 7, 11));
            UIManager.put("Button.margin", new Insets(7, 15, 7, 15));
            UIManager.put("Table.cellMargins", new Insets(6, 10, 6, 10));
            UIManager.put("Table.rowHeight", 42);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", new Color(0xEB, 0xEE, 0xEA));
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("Table.selectionBackground", ROW_SELECT);
            UIManager.put("Table.selectionForeground", TEXT_PRIMARY);

            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("Component.accentColor", PRIMARY);
            UIManager.put("Component.focusColor", PRIMARY);
            UIManager.put("Panel.background", BG_MAIN);

            UIManager.put("ScrollBar.trackArc", 999);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollBar.thumb", new Color(0xCA, 0xD0, 0xCB));
            UIManager.put("ScrollBar.hoverThumbColor", new Color(0x9A, 0xA6, 0x9C));

            UIManager.put("TabbedPane.underlineColor", PRIMARY);
            UIManager.put("TabbedPane.tabHeight", 38);
            UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
            UIManager.put("TitlePane.unifiedBackground", true);

            FlatLightLaf.setup();
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignoredAgain) {
            }
        }
    }

    public static Font fontTitle(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    public static Font fontBold(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    public static Font fontSemiBold(int size) {
        return new Font("Segoe UI Semibold", Font.PLAIN, size);
    }

    public static Font fontRegular(int size) {
        return new Font("Segoe UI", Font.PLAIN, size);
    }

    public static JButton createPrimaryButton(String text) {
        return createFlatButton(text, fontBold(13), STYLE_BTN_PRIMARY);
    }

    public static JButton createSuccessButton(String text) {
        return createFlatButton(text, fontBold(13), STYLE_BTN_SUCCESS);
    }

    public static JButton createTealButton(String text) {
        return createFlatButton(text, fontBold(13), STYLE_BTN_TEAL);
    }

    public static JButton createDangerButton(String text) {
        return createFlatButton(text, fontBold(12), STYLE_BTN_DANGER);
    }

    public static JButton createSecondaryButton(String text) {
        return createFlatButton(text, fontSemiBold(13), STYLE_BTN_SECONDARY);
    }

    public static void styleNavButton(AbstractButton button, boolean active, int align, String margin) {
        button.setHorizontalAlignment(align);
        button.setFont(active ? fontBold(13) : fontSemiBold(13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (active) {
            button.putClientProperty(FlatClientProperties.STYLE,
                    "borderWidth:0; background:#135621; foreground:#FFFFFF; "
                    + "hoverBackground:#1B6B2C; pressedBackground:#0F451A; arc:10; margin:" + margin);
        } else {
            button.putClientProperty(FlatClientProperties.STYLE,
                    "borderWidth:0; background:#FFFFFF; foreground:#24201F; "
                    + "hoverBackground:#EAF3EC; hoverForeground:#135621; pressedBackground:#DCECE0; "
                    + "arc:10; margin:" + margin);
        }
    }

    private static JButton createFlatButton(String text, Font font, String flatStyle) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, flatStyle);
        return btn;
    }

    public static void styleTextField(JTextField field, String placeholder) {
        styleInput(field, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    }

    public static void styleInput(JTextComponent field, String placeholder) {
        field.setFont(fontRegular(13));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE, STYLE_INPUT);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 38));
    }

    public static void styleSearchField(JTextField field, String placeholder) {
        styleTextField(field, placeholder);
        field.setToolTipText("Ketik untuk memfilter data secara langsung");
    }

    public static void styleTable(JTable table, int rowHeight) {
        table.setRowHeight(Math.max(40, rowHeight));
        table.setFont(fontRegular(13));
        table.setGridColor(new Color(0xEB, 0xEE, 0xEA));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(ROW_SELECT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.setDefaultRenderer(Object.class, createZebraRenderer(SwingConstants.LEFT));
        table.setDefaultRenderer(Integer.class, createZebraRenderer(SwingConstants.CENTER));

        JTableHeader header = table.getTableHeader();
        header.setFont(fontBold(12));
        header.setBackground(new Color(0xF7, 0xF8, 0xF6));
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
    }

    public static DefaultTableCellRenderer createZebraRenderer(int horizontalAlignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(horizontalAlignment);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(ROW_SELECT);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        };
    }

    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            private Color pillBg = PRIMARY_SOFT;
            private Color pillFg = PRIMARY;
            private String badgeText = "";

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
                badgeText = value == null ? "" : value.toString();
                String upper = badgeText.toUpperCase();

                if (upper.contains("TERSEDIA") || upper.contains("COMPLETED")
                        || upper.contains("PAID") || upper.equals("AKTIF")) {
                    pillBg = SUCCESS_SOFT;
                    pillFg = PALETTE_EMERALD;
                } else if (upper.contains("READY")) {
                    pillBg = INFO_SOFT;
                    pillFg = PALETTE_TEAL;
                } else if (upper.contains("UNPAID") || upper.contains("PREPARING")) {
                    pillBg = WARNING_SOFT;
                    pillFg = WARNING;
                } else if (upper.contains("HABIS") || upper.contains("CANCEL") || upper.contains("NONAKTIF")) {
                    pillBg = DANGER_SOFT;
                    pillFg = DANGER;
                } else {
                    pillBg = new Color(0xEE, 0xF1, 0xEE);
                    pillFg = TEXT_SECONDARY;
                }

                setBackground(isSelected ? ROW_SELECT : (row % 2 == 0 ? Color.WHITE : ROW_ALT));
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (badgeText.isEmpty()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                g2.setFont(fontBold(11));
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(badgeText);
                int pillW = Math.min(getWidth() - 10, textW + 18);
                int pillH = 22;
                int x = (getWidth() - pillW) / 2;
                int y = (getHeight() - pillH) / 2;

                g2.setColor(pillBg);
                g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);

                g2.setColor(pillFg);
                int tx = x + (pillW - textW) / 2;
                int ty = y + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(badgeText, tx, ty);
                g2.dispose();
            }
        };
    }

    private static final Map<String, ImageIcon> THUMBNAIL_CACHE = new ConcurrentHashMap<>();

    public static ImageIcon loadRoundedThumbnail(String imagePath, int width, int height) {
        String normalizedPath = imagePath == null ? "" : imagePath.trim();
        File file = normalizedPath.isEmpty() ? null : new File(normalizedPath);
        long mod = (file != null && file.exists()) ? file.lastModified() : -1L;
        String cacheKey = normalizedPath + "|" + mod + "|" + width + "x" + height;
        ImageIcon cached = THUMBNAIL_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        BufferedImage src = null;
        if (file != null && file.exists()) {
            try {
                src = ImageIO.read(file);
            } catch (Exception ignored) {
            }
        }
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, 10, 10));
        g2.setComposite(AlphaComposite.SrcIn);

        if (src != null) {
            g2.drawImage(src, 0, 0, width, height, null);
        } else {
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(new Color(0xEB, 0xEE, 0xEA));
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, 10, 10));
            g2.setColor(TEXT_SECONDARY);
            g2.setFont(fontBold(10));
            String noImg = "NO IMG";
            int sw = g2.getFontMetrics().stringWidth(noImg);
            g2.drawString(noImg, (width - sw) / 2, height / 2 + 4);
        }
        g2.dispose();
        ImageIcon icon = new ImageIcon(out);
        THUMBNAIL_CACHE.put(cacheKey, icon);
        return icon;
    }
}
