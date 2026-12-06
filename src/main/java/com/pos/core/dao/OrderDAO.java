package com.pos.core.dao;

import com.pos.core.config.DatabaseConfig;
import com.pos.core.model.Order;
import com.pos.core.model.OrderItem;
import com.pos.core.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO terpusat untuk tabel `orders` & `order_items` (db_pos_app).
 * Digunakan bersama oleh App Kiosk (Habi), App Kasir (Haikal), dan App Admin (Giffa).
 * Mendukung JDBC MySQL transaksional (commit/rollback) serta fallback otomatis ke LocalDataStore.
 */
public class OrderDAO {

    private final ProductDAO productDAO = new ProductDAO();

    public List<Order> findAll() {
        if (DatabaseConfig.isUsingMySql()) {
            List<Order> dbOrders = queryAllMySql();
            if (dbOrders != null) {
                return dbOrders;
            }
        }

        LocalDataStore store = LocalDataStore.getInstance();
        List<Order> result = new ArrayList<>();
        for (Order o : store.getOrders()) {
            result.add(copyOrder(o));
        }
        result.sort(Comparator.comparing(
                (Order o) -> o.getCreatedAt() != null ? o.getCreatedAt() : LocalDateTime.MIN
        ).reversed());
        return result;
    }

    public Order findByCode(String kodeOrder) {
        if (kodeOrder == null || kodeOrder.isBlank()) {
            return null;
        }
        String target = kodeOrder.trim();
        for (Order o : findAll()) {
            if (o.getKodeOrder() != null && o.getKodeOrder().equalsIgnoreCase(target)) {
                return o;
            }
        }
        return null;
    }

    public long countUnpaid() {
        if (DatabaseConfig.isUsingMySql()) {
            String sql = "SELECT COUNT(*) FROM orders WHERE status = 'UNPAID'";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            } catch (SQLException e) {
                DatabaseConfig.refreshConnectionState();
            }
        }
        long count = 0;
        for (Order o : LocalDataStore.getInstance().getOrders()) {
            if (Order.STATUS_UNPAID.equalsIgnoreCase(o.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public String generateOrderCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = "ORD-" + datePart + "-";
        int maxSeq = 0;
        for (Order o : findAll()) {
            String code = o.getKodeOrder();
            if (code != null && code.startsWith(prefix)) {
                try {
                    int n = Integer.parseInt(code.substring(prefix.length()));
                    if (n > maxSeq) {
                        maxSeq = n;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s%03d", prefix, maxSeq + 1);
    }

    /**
     * Membuat order baru dari App Kiosk (sumber_order = KIOSK, status = UNPAID, id_kasir = NULL)
     * sekaligus memotong stok produk sebagai reservasi agar tidak oversell.
     */
    public Order createKioskOrder(String namaPelanggan, List<OrderItem> items) {
        return createOrderInternal(namaPelanggan, Order.SUMBER_KIOSK, null, items, null, 0, Order.STATUS_UNPAID);
    }

    /**
     * Membuat order langsung dari App Kasir (sumber_order = KASIR, status = PAID)
     * beserta metadata pembayaran & pemotongan stok.
     */
    public Order createKasirOrderAndPay(String namaPelanggan, User kasir, List<OrderItem> items,
                                        String metodeBayar, int uangBayar) {
        return createOrderInternal(namaPelanggan, Order.SUMBER_KASIR, kasir, items, metodeBayar, uangBayar, Order.STATUS_PAID);
    }

    private Order createOrderInternal(String namaPelanggan, String sumber, User kasir, List<OrderItem> items,
                                      String metodeBayar, int uangBayar, String initialStatus) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        int totalHarga = 0;
        for (OrderItem it : items) {
            it.recalculateSubtotal();
            totalHarga += it.getSubtotal();
        }
        boolean isPaid = Order.STATUS_PAID.equalsIgnoreCase(initialStatus);
        int bayar = isPaid ? (Order.METODE_TUNAI.equalsIgnoreCase(metodeBayar) ? uangBayar : totalHarga) : 0;
        int kembalian = isPaid ? Math.max(0, bayar - totalHarga) : 0;
        LocalDateTime now = LocalDateTime.now();
        String kodeOrder = generateOrderCode();
        String customer = (namaPelanggan == null || namaPelanggan.isBlank()) ? "Pelanggan" : namaPelanggan.trim();

        if (DatabaseConfig.isUsingMySql()) {
            String insertOrder = "INSERT INTO orders (kode_order, nama_pelanggan, sumber_order, id_kasir, "
                    + "total_harga, metode_bayar, uang_bayar, uang_kembalian, status, created_at, paid_at) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            String insertItem = "INSERT INTO order_items (id_order, id_product, id_variant, nama_produk_snapshot, "
                    + "ukuran_snapshot, harga_satuan, qty, catatan_kustom, subtotal) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            String deductStock = "UPDATE products SET stok = GREATEST(0, stok - ?) WHERE id_product = ?";

            try (Connection conn = DatabaseConfig.getConnection()) {
                conn.setAutoCommit(false);
                try (PreparedStatement psO = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    psO.setString(1, kodeOrder);
                    psO.setString(2, customer);
                    psO.setString(3, sumber);
                    if (kasir != null) {
                        psO.setInt(4, kasir.getIdUser());
                    } else {
                        psO.setNull(4, Types.INTEGER);
                    }
                    psO.setInt(5, totalHarga);
                    if (metodeBayar != null) {
                        psO.setString(6, metodeBayar);
                    } else {
                        psO.setNull(6, Types.VARCHAR);
                    }
                    psO.setInt(7, bayar);
                    psO.setInt(8, kembalian);
                    psO.setString(9, initialStatus);
                    psO.setTimestamp(10, Timestamp.valueOf(now));
                    if (isPaid) {
                        psO.setTimestamp(11, Timestamp.valueOf(now));
                    } else {
                        psO.setNull(11, Types.TIMESTAMP);
                    }
                    psO.executeUpdate();

                    int newOrderId;
                    try (ResultSet keys = psO.getGeneratedKeys()) {
                        if (!keys.next()) {
                            conn.rollback();
                            return null;
                        }
                        newOrderId = keys.getInt(1);
                    }

                    try (PreparedStatement psI = conn.prepareStatement(insertItem);
                         PreparedStatement psS = conn.prepareStatement(deductStock)) {
                        for (OrderItem it : items) {
                            psI.setInt(1, newOrderId);
                            if (it.getIdProduct() != null) {
                                psI.setInt(2, it.getIdProduct());
                            } else {
                                psI.setNull(2, Types.INTEGER);
                            }
                            if (it.getIdVariant() != null) {
                                psI.setInt(3, it.getIdVariant());
                            } else {
                                psI.setNull(3, Types.INTEGER);
                            }
                            psI.setString(4, it.getNamaProdukSnapshot());
                            psI.setString(5, it.getUkuranSnapshot());
                            psI.setInt(6, it.getHargaSatuan());
                            psI.setInt(7, it.getQty());
                            psI.setString(8, it.getCatatanKustom().isBlank() ? null : it.getCatatanKustom());
                            psI.setInt(9, it.getSubtotal());
                            psI.addBatch();

                            if (it.getIdProduct() != null) {
                                psS.setInt(1, it.getQty());
                                psS.setInt(2, it.getIdProduct());
                                psS.addBatch();
                            }
                        }
                        psI.executeBatch();
                        psS.executeBatch();
                    }

                    conn.commit();
                    LocalDataStore.notifyExternalChange();
                    return findByCode(kodeOrder);
                } catch (SQLException ex) {
                    conn.rollback();
                    return null;
                }
            } catch (SQLException e) {
                DatabaseConfig.refreshConnectionState();
            }
        }

        // Fallback LocalDataStore
        LocalDataStore store = LocalDataStore.getInstance();
        int orderId = store.nextOrderId();
        Order order = new Order();
        order.setIdOrder(orderId);
        order.setKodeOrder(kodeOrder);
        order.setNamaPelanggan(customer);
        order.setSumberOrder(sumber);
        order.setIdKasir(kasir != null ? kasir.getIdUser() : null);
        order.setNamaKasir(kasir != null ? kasir.getNamaLengkap() : "-");
        order.setMetodeBayar(metodeBayar);
        order.setUangBayar(bayar);
        order.setUangKembalian(kembalian);
        order.setStatus(initialStatus);
        order.setCreatedAt(now);
        order.setPaidAt(isPaid ? now : null);
        order.setUpdatedAt(now);

        List<OrderItem> copiedItems = new ArrayList<>();
        for (OrderItem it : items) {
            OrderItem copy = new OrderItem(
                    store.nextOrderItemId(), orderId, it.getIdProduct(), it.getIdVariant(),
                    it.getNamaProdukSnapshot(), it.getUkuranSnapshot(),
                    it.getHargaSatuan(), it.getQty(), it.getCatatanKustom()
            );
            copiedItems.add(copy);
            if (it.getIdProduct() != null) {
                productDAO.deductStock(it.getIdProduct(), it.getQty());
            }
        }
        order.setItems(copiedItems);
        order.setTotalHarga(totalHarga);

        store.getOrders().add(0, order);
        store.save();
        return copyOrder(order);
    }

    /**
     * Memproses pembayaran pesanan UNPAID dari Kiosk -> PAID (stok sudah direservasi saat checkout Kiosk).
     */
    public Order payExistingOrder(int idOrder, User kasir, String metodeBayar, int uangBayar) {
        Order current = findById(idOrder);
        if (current == null || !Order.STATUS_UNPAID.equalsIgnoreCase(current.getStatus())) {
            return current;
        }
        int totalHarga = current.getTotalHarga();
        int bayar = Order.METODE_TUNAI.equalsIgnoreCase(metodeBayar) ? uangBayar : totalHarga;
        int kembalian = Math.max(0, bayar - totalHarga);
        LocalDateTime now = LocalDateTime.now();

        if (DatabaseConfig.isUsingMySql()) {
            String sql = "UPDATE orders SET id_kasir = ?, metode_bayar = ?, uang_bayar = ?, "
                    + "uang_kembalian = ?, status = 'PAID', paid_at = ? WHERE id_order = ? AND status = 'UNPAID'";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                if (kasir != null) {
                    ps.setInt(1, kasir.getIdUser());
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setString(2, metodeBayar);
                ps.setInt(3, bayar);
                ps.setInt(4, kembalian);
                ps.setTimestamp(5, Timestamp.valueOf(now));
                ps.setInt(6, idOrder);
                ps.executeUpdate();
                LocalDataStore.notifyExternalChange();
                return findById(idOrder);
            } catch (SQLException e) {
                DatabaseConfig.refreshConnectionState();
            }
        }

        LocalDataStore store = LocalDataStore.getInstance();
        for (Order o : store.getOrders()) {
            if (o.getIdOrder() == idOrder && Order.STATUS_UNPAID.equalsIgnoreCase(o.getStatus())) {
                if (kasir != null) {
                    o.setIdKasir(kasir.getIdUser());
                    o.setNamaKasir(kasir.getNamaLengkap());
                }
                o.setMetodeBayar(metodeBayar);
                o.setUangBayar(bayar);
                o.setUangKembalian(kembalian);
                o.setStatus(Order.STATUS_PAID);
                o.setPaidAt(now);
                store.save();
                return copyOrder(o);
            }
        }
        return current;
    }

    /**
     * Memperbarui status pesanan (misal PAID -> PREPARING -> READY -> COMPLETED).
     * Jika status baru adalah CANCELLED dari UNPAID, otomatis mengembalikan stok produk.
     */
    public boolean updateStatus(int idOrder, String newStatus) {
        if (Order.STATUS_CANCELLED.equalsIgnoreCase(newStatus)) {
            return cancelUnpaidOrder(idOrder);
        }
        if (DatabaseConfig.isUsingMySql()) {
            String sql = "UPDATE orders SET status = ? WHERE id_order = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newStatus.toUpperCase());
                ps.setInt(2, idOrder);
                boolean ok = ps.executeUpdate() > 0;
                if (ok) {
                    LocalDataStore.notifyExternalChange();
                }
                return ok;
            } catch (SQLException e) {
                DatabaseConfig.refreshConnectionState();
            }
        }

        LocalDataStore store = LocalDataStore.getInstance();
        for (Order o : store.getOrders()) {
            if (o.getIdOrder() == idOrder) {
                o.setStatus(newStatus.toUpperCase());
                store.save();
                return true;
            }
        }
        return false;
    }

    /**
     * Membatalkan pesanan UNPAID dan mengembalikan stok produk ke katalog.
     */
    public boolean cancelUnpaidOrder(int idOrder) {
        Order target = findById(idOrder);
        if (target == null || !Order.STATUS_UNPAID.equalsIgnoreCase(target.getStatus())) {
            return false;
        }

        if (DatabaseConfig.isUsingMySql()) {
            String sqlCancel = "UPDATE orders SET status = 'CANCELLED' WHERE id_order = ? AND status = 'UNPAID'";
            String sqlRestore = "UPDATE products SET stok = stok + ? WHERE id_product = ?";
            try (Connection conn = DatabaseConfig.getConnection()) {
                conn.setAutoCommit(false);
                try (PreparedStatement psC = conn.prepareStatement(sqlCancel)) {
                    psC.setInt(1, idOrder);
                    if (psC.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }
                try (PreparedStatement psR = conn.prepareStatement(sqlRestore)) {
                    for (OrderItem it : target.getItems()) {
                        if (it.getIdProduct() != null) {
                            psR.setInt(1, it.getQty());
                            psR.setInt(2, it.getIdProduct());
                            psR.addBatch();
                        }
                    }
                    psR.executeBatch();
                }
                conn.commit();
                LocalDataStore.notifyExternalChange();
                return true;
            } catch (SQLException e) {
                DatabaseConfig.refreshConnectionState();
            }
        }

        LocalDataStore store = LocalDataStore.getInstance();
        for (Order o : store.getOrders()) {
            if (o.getIdOrder() == idOrder && Order.STATUS_UNPAID.equalsIgnoreCase(o.getStatus())) {
                o.setStatus(Order.STATUS_CANCELLED);
                for (OrderItem it : o.getItems()) {
                    if (it.getIdProduct() != null) {
                        productDAO.restoreStock(it.getIdProduct(), it.getQty());
                    }
                }
                store.save();
                return true;
            }
        }
        return false;
    }

    public Order findById(int idOrder) {
        for (Order o : findAll()) {
            if (o.getIdOrder() == idOrder) {
                return o;
            }
        }
        return null;
    }

    private List<Order> queryAllMySql() {
        String sqlOrders = "SELECT o.id_order, o.kode_order, o.nama_pelanggan, o.sumber_order, o.id_kasir, "
                + "COALESCE(u.nama_lengkap, '-') AS nama_kasir, o.total_harga, o.metode_bayar, "
                + "o.uang_bayar, o.uang_kembalian, o.status, o.created_at, o.paid_at, o.updated_at "
                + "FROM orders o LEFT JOIN users u ON u.id_user = o.id_kasir "
                + "ORDER BY o.created_at DESC, o.id_order DESC";
        String sqlItems = "SELECT id_item, id_order, id_product, id_variant, nama_produk_snapshot, "
                + "ukuran_snapshot, harga_satuan, qty, catatan_kustom, subtotal "
                + "FROM order_items ORDER BY id_item ASC";

        Map<Integer, Order> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement psO = conn.prepareStatement(sqlOrders);
             ResultSet rsO = psO.executeQuery()) {
            while (rsO.next()) {
                Order o = new Order();
                o.setIdOrder(rsO.getInt("id_order"));
                o.setKodeOrder(rsO.getString("kode_order"));
                o.setNamaPelanggan(rsO.getString("nama_pelanggan"));
                o.setSumberOrder(rsO.getString("sumber_order"));
                int kasirId = rsO.getInt("id_kasir");
                o.setIdKasir(rsO.wasNull() ? null : kasirId);
                o.setNamaKasir(rsO.getString("nama_kasir"));
                o.setTotalHarga(rsO.getInt("total_harga"));
                o.setMetodeBayar(rsO.getString("metode_bayar"));
                o.setUangBayar(rsO.getInt("uang_bayar"));
                o.setUangKembalian(rsO.getInt("uang_kembalian"));
                o.setStatus(rsO.getString("status"));
                Timestamp cTs = rsO.getTimestamp("created_at");
                if (cTs != null) {
                    o.setCreatedAt(cTs.toLocalDateTime());
                }
                Timestamp pTs = rsO.getTimestamp("paid_at");
                if (pTs != null) {
                    o.setPaidAt(pTs.toLocalDateTime());
                }
                Timestamp uTs = rsO.getTimestamp("updated_at");
                if (uTs != null) {
                    o.setUpdatedAt(uTs.toLocalDateTime());
                }
                map.put(o.getIdOrder(), o);
            }
            if (!map.isEmpty()) {
                try (PreparedStatement psI = conn.prepareStatement(sqlItems);
                     ResultSet rsI = psI.executeQuery()) {
                    while (rsI.next()) {
                        Order parent = map.get(rsI.getInt("id_order"));
                        if (parent != null) {
                            int pId = rsI.getInt("id_product");
                            Integer prodId = rsI.wasNull() ? null : pId;
                            int vId = rsI.getInt("id_variant");
                            Integer varId = rsI.wasNull() ? null : vId;
                            OrderItem item = new OrderItem(
                                    rsI.getInt("id_item"),
                                    rsI.getInt("id_order"),
                                    prodId,
                                    varId,
                                    rsI.getString("nama_produk_snapshot"),
                                    rsI.getString("ukuran_snapshot"),
                                    rsI.getInt("harga_satuan"),
                                    rsI.getInt("qty"),
                                    rsI.getString("catatan_kustom")
                            );
                            item.setSubtotal(rsI.getInt("subtotal"));
                            parent.getItems().add(item);
                        }
                    }
                }
            }
            return new ArrayList<>(map.values());
        } catch (SQLException e) {
            DatabaseConfig.refreshConnectionState();
            return null;
        }
    }

    private Order copyOrder(Order src) {
        Order copy = new Order();
        copy.setIdOrder(src.getIdOrder());
        copy.setKodeOrder(src.getKodeOrder());
        copy.setNamaPelanggan(src.getNamaPelanggan());
        copy.setSumberOrder(src.getSumberOrder());
        copy.setIdKasir(src.getIdKasir());
        copy.setNamaKasir(src.getNamaKasir());
        copy.setTotalHarga(src.getTotalHarga());
        copy.setMetodeBayar(src.getMetodeBayar());
        copy.setUangBayar(src.getUangBayar());
        copy.setUangKembalian(src.getUangKembalian());
        copy.setStatus(src.getStatus());
        copy.setCreatedAt(src.getCreatedAt());
        copy.setPaidAt(src.getPaidAt());
        copy.setUpdatedAt(src.getUpdatedAt());
        List<OrderItem> itemCopies = new ArrayList<>();
        for (OrderItem it : src.getItems()) {
            OrderItem ic = new OrderItem(
                    it.getIdItem(), it.getIdOrder(), it.getIdProduct(), it.getIdVariant(),
                    it.getNamaProdukSnapshot(), it.getUkuranSnapshot(),
                    it.getHargaSatuan(), it.getQty(), it.getCatatanKustom()
            );
            ic.setSubtotal(it.getSubtotal());
            itemCopies.add(ic);
        }
        copy.setItems(itemCopies);
        return copy;
    }
}
