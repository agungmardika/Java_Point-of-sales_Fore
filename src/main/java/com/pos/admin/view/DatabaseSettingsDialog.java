package com.pos.admin.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.pos.core.config.DatabaseConfig;
import com.pos.ui.theme.POSTheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Dialog pengaturan & uji koneksi Database MySQL Terpadu (Integrasi modul DB Elfandy).
 */
public class DatabaseSettingsDialog extends JDialog {

    private final JTextField txtHost = new JTextField(18);
    private final JTextField txtPort = new JTextField(8);
    private final JTextField txtDbName = new JTextField(18);
    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JCheckBox chkUseMySql = new JCheckBox("Prioritaskan koneksi MySQL (Docker / XAMPP)");
    private final JLabel lblStatus = new JLabel();

    public DatabaseSettingsDialog(Window owner, Runnable onConnectionChanged) {
        super(owner, "Konfigurasi Koneksi Database POS", ModalityType.APPLICATION_MODAL);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, POSTheme.PRIMARY),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, POSTheme.BORDER_COLOR),
                        BorderFactory.createEmptyBorder(16, 20, 14, 20)
                )
        ));
        JLabel title = new JLabel("Pengaturan Koneksi Database");
        title.setFont(POSTheme.fontBold(16));
        title.setForeground(POSTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Hubungkan ke server MySQL bersama atau gunakan penyimpanan lokal");
        sub.setFont(POSTheme.fontRegular(12));
        sub.setForeground(POSTheme.TEXT_SECONDARY);
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));

        POSTheme.styleInput(txtHost, "localhost");
        POSTheme.styleInput(txtPort, "3306");
        POSTheme.styleInput(txtDbName, "db_pos_app");
        POSTheme.styleInput(txtUser, "root");
        POSTheme.styleInput(txtPass, "Masukkan password (Docker: root)");
        txtPass.putClientProperty(FlatClientProperties.STYLE,
                "showRevealButton:true; " + POSTheme.STYLE_INPUT);

        txtHost.setText(DatabaseConfig.getHost());
        txtPort.setText(DatabaseConfig.getPort());
        txtDbName.setText(DatabaseConfig.getDatabase());
        txtUser.setText(DatabaseConfig.getUsername());
        txtPass.setText(DatabaseConfig.getPassword());
        chkUseMySql.setSelected(DatabaseConfig.isPreferMySql());
        chkUseMySql.setOpaque(false);
        chkUseMySql.setFont(POSTheme.fontSemiBold(12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Host MySQL:", txtHost);
        addRow(form, gbc, 1, "Port:", txtPort);
        addRow(form, gbc, 2, "Nama Database:", txtDbName);
        addRow(form, gbc, 3, "Username DB:", txtUser);
        addRow(form, gbc, 4, "Password DB:", txtPass);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        form.add(chkUseMySql, gbc);

        lblStatus.setFont(POSTheme.fontSemiBold(12));
        updateStatusLabel();
        gbc.gridy = 6;
        form.add(lblStatus, gbc);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(new Color(248, 250, 252));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, POSTheme.BORDER_COLOR));

        JButton btnCancel = POSTheme.createSecondaryButton("Tutup");
        btnCancel.addActionListener(e -> dispose());

        JButton btnSaveTest = POSTheme.createPrimaryButton("Simpan & Uji Koneksi");
        btnSaveTest.addActionListener(e -> {
            DatabaseConfig.saveConfig(
                    txtHost.getText(),
                    txtPort.getText(),
                    txtDbName.getText(),
                    txtUser.getText(),
                    new String(txtPass.getPassword()),
                    chkUseMySql.isSelected()
            );
            updateStatusLabel();
            if (onConnectionChanged != null) {
                onConnectionChanged.run();
            }
            JOptionPane.showMessageDialog(this,
                    DatabaseConfig.getLastStatusMessage(),
                    "Status Koneksi Database",
                    DatabaseConfig.isUsingMySql()
                            ? JOptionPane.INFORMATION_MESSAGE
                            : JOptionPane.WARNING_MESSAGE);
        });

        footer.add(btnCancel);
        footer.add(btnSaveTest);

        add(header, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(500, Math.max(460, getHeight())));
        setSize(Math.max(500, getWidth()), Math.max(460, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.32;
        JLabel lbl = new JLabel(label);
        lbl.setFont(POSTheme.fontSemiBold(12));
        lbl.setForeground(POSTheme.TEXT_PRIMARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.68;
        panel.add(comp, gbc);
    }

    private void updateStatusLabel() {
        lblStatus.setText("Status: " + DatabaseConfig.getLastStatusMessage());
        lblStatus.setForeground(DatabaseConfig.isUsingMySql() ? POSTheme.SUCCESS : POSTheme.WARNING);
    }
}
