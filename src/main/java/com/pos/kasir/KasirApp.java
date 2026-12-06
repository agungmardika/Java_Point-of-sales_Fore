package com.pos.kasir;

import com.pos.core.dao.LocalDataStore;
import com.pos.kasir.view.KasirMainFrame;
import com.pos.ui.theme.POSTheme;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point utama Aplikasi Kasir (POS) Fore Coffee — Jobdesk Haikal.
 * Terintegrasi langsung dengan layer Core DAO (`db_pos_app` + fallback lokal) & Tema FlatLaf terpadu.
 */
public class KasirApp {

    public static void main(String[] args) {
        launch(true);
    }

    public static void launch(boolean exitOnClose) {
        POSTheme.setup();
        LocalDataStore.getInstance();
        SwingUtilities.invokeLater(() -> {
            KasirMainFrame frame = new KasirMainFrame();
            frame.setDefaultCloseOperation(exitOnClose ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
