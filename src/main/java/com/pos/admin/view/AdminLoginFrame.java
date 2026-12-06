package com.pos.admin.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.config.AppConfig;
import com.pos.core.config.DatabaseConfig;
import com.pos.core.dao.UserDAO;
import com.pos.core.dao.UserDAO.AuthResult;
import com.pos.ui.components.RoundedCardPanel;
import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Halaman Login Admin Back-Office — desain FlatLaf minimalis seragam dengan Login Kasir.
 */
public class AdminLoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");
    private final JLabel lblDbBadge = new JLabel();
    private final boolean exitOnClose;

    public AdminLoginFrame() {
        this(true);
    }

    public AdminLoginFrame(boolean exitOnClose) {
        this.exitOnClose = exitOnClose;
        setTitle(AppConfig.BRAND_NAME + " — Admin Back-Office");
        setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 600);
        setMinimumSize(new Dimension(840, 520));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildLeftBrandPanel());
        root.add(buildRightLoginForm());
        setContentPane(root);

        refreshDbStatusBadge();
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private JPanel buildLeftBrandPanel() {
        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(POSTheme.PRIMARY);
        hero.setBorder(BorderFactory.createEmptyBorder(44, 48, 36, 48));

        JPanel topBadgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topBadgeWrap.setOpaque(false);
        JLabel rolePill = new JLabel("ADMIN BACK-OFFICE");
        rolePill.setOpaque(true);
        rolePill.setBackground(new Color(255, 255, 255, 28));
        rolePill.setForeground(new Color(230, 245, 234));
        rolePill.setFont(POSTheme.fontBold(11));
        rolePill.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        rolePill.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        topBadgeWrap.add(rolePill);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel brandTitle = new JLabel("FORE COFFEE");
        brandTitle.setFont(POSTheme.fontTitle(34));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel(AppConfig.BRAND_TAGLINE);
        tagline.setFont(POSTheme.fontSemiBold(15));
        tagline.setForeground(new Color(195, 228, 204));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html><body style='width:310px; line-height:1.5;'>Kelola katalog menu, kontrol ketersediaan stok secara real-time, akun kasir, serta laporan omzet harian.</body></html>");
        subtitle.setFont(POSTheme.fontRegular(14));
        subtitle.setForeground(new Color(228, 240, 232));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        center.add(Box.createVerticalGlue());
        center.add(brandTitle);
        center.add(Box.createVerticalStrut(4));
        center.add(tagline);
        center.add(Box.createVerticalStrut(16));
        center.add(subtitle);
        center.add(Box.createVerticalGlue());

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        lblDbBadge.setFont(POSTheme.fontSemiBold(12));

        JButton btnConfigDb = new JButton("Pengaturan Database");
        btnConfigDb.setFont(POSTheme.fontSemiBold(12));
        btnConfigDb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConfigDb.putClientProperty(FlatClientProperties.STYLE,
                "background:#FFFFFF; foreground:#135621; hoverBackground:#EAF3EC; borderWidth:0; arc:10; margin:7,14,7,14");
        btnConfigDb.addActionListener(e -> {
            new DatabaseSettingsDialog(this, this::refreshDbStatusBadge).setVisible(true);
        });

        JPanel dbRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dbRow.setOpaque(false);
        dbRow.add(btnConfigDb);

        bottom.add(lblDbBadge, BorderLayout.NORTH);
        bottom.add(dbRow, BorderLayout.SOUTH);

        hero.add(topBadgeWrap, BorderLayout.NORTH);
        hero.add(center, BorderLayout.CENTER);
        hero.add(bottom, BorderLayout.SOUTH);
        return hero;
    }

    private JPanel buildRightLoginForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(POSTheme.BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(), 14, null);
        card.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));
        card.setPreferredSize(new Dimension(390, 385));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel pill = new JLabel("ADMINISTRATOR");
        pill.setFont(POSTheme.fontBold(10));
        pill.setForeground(POSTheme.PRIMARY);
        pill.setOpaque(true);
        pill.setBackground(POSTheme.PRIMARY_SOFT);
        pill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        pill.putClientProperty(FlatClientProperties.STYLE, "arc:8");
        pill.setAlignmentX(LEFT_ALIGNMENT);

        JLabel welcome = new JLabel("Masuk ke Admin");
        welcome.setFont(POSTheme.fontTitle(24));
        welcome.setForeground(POSTheme.TEXT_PRIMARY);
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Masukkan akun administrator Anda untuk melanjutkan");
        hint.setFont(POSTheme.fontRegular(13));
        hint.setForeground(POSTheme.TEXT_SECONDARY);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(POSTheme.fontBold(12));
        lblUser.setForeground(POSTheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(LEFT_ALIGNMENT);

        POSTheme.styleTextField(txtUsername, "Masukkan username");
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtUsername.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(POSTheme.fontBold(12));
        lblPass.setForeground(POSTheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(LEFT_ALIGNMENT);

        txtPassword.setFont(POSTheme.fontRegular(13));
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
                "showRevealButton:true; arc:10; margin:7,12,7,12; background:#FAFBF9; borderColor:#DCE0D9; focusedBorderColor:#135621");
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);

        lblError.setFont(POSTheme.fontSemiBold(12));
        lblError.setForeground(POSTheme.DANGER);
        lblError.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnLogin = POSTheme.createPrimaryButton("Masuk");
        btnLogin.setFont(POSTheme.fontBold(14));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> attemptLogin());

        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> attemptLogin());

        box.add(pill);
        box.add(Box.createVerticalStrut(12));
        box.add(welcome);
        box.add(Box.createVerticalStrut(4));
        box.add(hint);
        box.add(Box.createVerticalStrut(24));
        box.add(lblUser);
        box.add(Box.createVerticalStrut(6));
        box.add(txtUsername);
        box.add(Box.createVerticalStrut(16));
        box.add(lblPass);
        box.add(Box.createVerticalStrut(6));
        box.add(txtPassword);
        box.add(Box.createVerticalStrut(10));
        box.add(lblError);
        box.add(Box.createVerticalStrut(12));
        box.add(btnLogin);

        card.add(box, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        wrapper.add(card, gbc);
        return wrapper;
    }

    private void attemptLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        AuthResult result = userDAO.authenticateAdmin(username, password);
        if (!result.isSuccess()) {
            lblError.setText("<html>" + result.getMessage() + "</html>");
            txtUsername.putClientProperty(FlatClientProperties.OUTLINE, "error");
            txtPassword.putClientProperty(FlatClientProperties.OUTLINE, "error");
            return;
        }

        lblError.setText(" ");
        txtUsername.putClientProperty(FlatClientProperties.OUTLINE, null);
        txtPassword.putClientProperty(FlatClientProperties.OUTLINE, null);
        AdminMainFrame mainFrame = new AdminMainFrame(result.getUser(), exitOnClose);
        mainFrame.setVisible(true);
        dispose();
    }

    private void refreshDbStatusBadge() {
        if (DatabaseConfig.isUsingMySql()) {
            lblDbBadge.setText("\u25CF Terhubung ke MySQL");
            lblDbBadge.setForeground(new Color(187, 247, 208));
        } else {
            lblDbBadge.setText("\u25CF Penyimpanan Lokal Aktif");
            lblDbBadge.setForeground(new Color(254, 240, 138));
        }
    }
}
