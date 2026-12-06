package com.pos.ui.output;

import com.pos.core.config.AppConfig;
import com.pos.core.model.Order;
import com.pos.core.model.OrderItem;
import java.awt.Component;
import java.awt.print.PrinterException;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

/**
 * Layanan pembuatan teks & pencetakan struk transaksi thermal berbasis snapshot ORDER_ITEMS.
 * Bagian dari modul Output bersama (Jobdesk Agung — UI/UX, Output & QA).
 */
public final class ReceiptService {

    private ReceiptService() {
    }

    public static String buildReceiptText(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("              FORE COFFEE               \n");
        sb.append("        Grind The Essentials POS        \n");
        sb.append("========================================\n");
        sb.append(String.format("No Order  : %s\n", order.getKodeOrder()));
        sb.append(String.format("Waktu     : %s\n", AppConfig.formatDateTime(
                order.getPaidAt() != null ? order.getPaidAt() : order.getCreatedAt())));
        String sumberText = Order.SUMBER_KIOSK.equalsIgnoreCase(order.getSumberOrder())
                ? "Self-Order Kiosk" : "Kasir POS";
        sb.append(String.format("Sumber    : %s\n", sumberText));
        sb.append(String.format("Pelanggan : %s\n", order.getNamaPelanggan()));
        sb.append(String.format("Kasir     : %s\n",
                (order.getNamaKasir() != null && !order.getNamaKasir().isBlank()) ? order.getNamaKasir() : "-"));
        sb.append("----------------------------------------\n");
        for (OrderItem it : order.getItems()) {
            sb.append(String.format("%s (%s)\n", it.getNamaProdukSnapshot(), it.getUkuranSnapshot()));
            sb.append(String.format("  %dx %-14s %15s\n",
                    it.getQty(),
                    AppConfig.formatRupiah(it.getHargaSatuan()),
                    AppConfig.formatRupiah(it.getSubtotal())));
            if (it.getCatatanKustom() != null && !it.getCatatanKustom().isBlank()) {
                sb.append(String.format("  * %s\n", it.getCatatanKustom()));
            }
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-20s %19s\n", "TOTAL", AppConfig.formatRupiah(order.getTotalHarga())));
        if (order.getMetodeBayar() != null && !order.getMetodeBayar().isBlank()) {
            sb.append(String.format("%-20s %19s\n", "Metode Bayar", order.getMetodeBayar()));
            sb.append(String.format("%-20s %19s\n", "Dibayar", AppConfig.formatRupiah(order.getUangBayar())));
            sb.append(String.format("%-20s %19s\n", "Kembalian", AppConfig.formatRupiah(order.getUangKembalian())));
        }
        sb.append("========================================\n");
        sb.append("     Terima kasih telah memesan!        \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    public static void printTextArea(Component parent, JTextArea receiptArea) {
        try {
            boolean done = receiptArea.print();
            if (done) {
                JOptionPane.showMessageDialog(parent,
                        "Struk berhasil dikirim ke printer / Print to PDF.",
                        "Cetak Struk", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal mencetak struk: " + ex.getMessage(),
                    "Cetak Struk", JOptionPane.ERROR_MESSAGE);
        }
    }
}
