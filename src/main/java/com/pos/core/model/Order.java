package com.pos.core.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model entitas tabel `orders` (db_pos_app).
 * Mendukung 6 tahap status resmi: UNPAID -> PAID -> PREPARING -> READY -> COMPLETED / CANCELLED.
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 2L;

    public static final String SUMBER_KIOSK = "KIOSK";
    public static final String SUMBER_KASIR = "KASIR";

    public static final String METODE_TUNAI = "TUNAI";
    public static final String METODE_QRIS = "QRIS";
    public static final String METODE_DEBIT = "DEBIT";

    public static final String STATUS_UNPAID = "UNPAID";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_PREPARING = "PREPARING";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private int idOrder;
    private String kodeOrder;
    private String namaPelanggan;
    private String sumberOrder;  // KIOSK | KASIR
    private Integer idKasir;     // NULL saat UNPAID dari Kiosk
    private String namaKasir;
    private int totalHarga;
    private String metodeBayar;  // NULL | TUNAI | QRIS | DEBIT
    private int uangBayar;
    private int uangKembalian;
    private String status;       // UNPAID | PAID | PREPARING | READY | COMPLETED | CANCELLED
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime updatedAt;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
        this.namaPelanggan = "Pelanggan";
        this.sumberOrder = SUMBER_KIOSK;
        this.status = STATUS_UNPAID;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            return;
        }
        item.setIdOrder(this.idOrder);
        this.items.add(item);
        recalculateTotal();
    }

    public void recalculateTotal() {
        int sum = 0;
        for (OrderItem it : items) {
            sum += it.getSubtotal();
        }
        this.totalHarga = sum;
    }

    public int getTotalQty() {
        int qty = 0;
        for (OrderItem it : items) {
            qty += it.getQty();
        }
        return qty;
    }

    /**
     * Sesuai aturan view v_laporan_penjualan: UNPAID dan CANCELLED tidak dihitung ke omzet.
     */
    public boolean isRevenueCounted() {
        return status != null
                && !STATUS_UNPAID.equalsIgnoreCase(status)
                && !STATUS_CANCELLED.equalsIgnoreCase(status);
    }

    public String getStatusDisplayLabel() {
        if (status == null) {
            return "-";
        }
        return switch (status.toUpperCase()) {
            case STATUS_UNPAID -> "Menunggu Bayar";
            case STATUS_PAID -> "Lunas";
            case STATUS_PREPARING -> "Sedang Disiapkan";
            case STATUS_READY -> "Siap Diambil";
            case STATUS_COMPLETED -> "Selesai";
            case STATUS_CANCELLED -> "Dibatalkan";
            default -> status;
        };
    }

    public LocalDateTime getEffectiveReportTime() {
        return paidAt != null ? paidAt : createdAt;
    }

    public int getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(int idOrder) {
        this.idOrder = idOrder;
    }

    public String getKodeOrder() {
        return kodeOrder;
    }

    public void setKodeOrder(String kodeOrder) {
        this.kodeOrder = kodeOrder;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = (namaPelanggan == null || namaPelanggan.isBlank()) ? "Pelanggan" : namaPelanggan.trim();
    }

    public String getSumberOrder() {
        return sumberOrder;
    }

    public void setSumberOrder(String sumberOrder) {
        this.sumberOrder = sumberOrder;
    }

    public Integer getIdKasir() {
        return idKasir;
    }

    public void setIdKasir(Integer idKasir) {
        this.idKasir = idKasir;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public int getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(int totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public int getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(int uangBayar) {
        this.uangBayar = uangBayar;
    }

    public int getUangKembalian() {
        return uangKembalian;
    }

    public void setUangKembalian(int uangKembalian) {
        this.uangKembalian = uangKembalian;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items == null ? new ArrayList<>() : items;
    }
}
