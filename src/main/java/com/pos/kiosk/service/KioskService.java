package com.pos.kiosk.service;

import com.pos.core.config.AppConfig;
import com.pos.core.dao.LocalDataStore;
import com.pos.core.dao.OrderDAO;
import com.pos.core.dao.ProductDAO;
import com.pos.core.model.OrderItem;
import com.pos.core.model.Product;
import com.pos.core.model.ProductVariant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Service layer App Pembeli / Self-Order Kiosk — Jobdesk Habi.
 * Terintegrasi langsung dengan `ProductDAO` & `OrderDAO` (`com.pos.core.dao`)
 * sehingga stok, katalog menu, dan pesanan UNPAID langsung sinkron dengan
 * App Kasir (Haikal) dan App Admin (Giffa).
 */
public class KioskService {

    public enum Category {
        SEMUA("Semua"),
        SIGNATURE("Signature Coffee"),
        NON_COFFEE("Non-Coffee & Tea"),
        MAIN_COURSE("Main Course"),
        PASTRY("Pastry & Snack");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public static Category fromCategoryName(String namaKategori) {
            if (namaKategori == null) {
                return SIGNATURE;
            }
            String lower = namaKategori.toLowerCase();
            if (lower.contains("non-coffee") || lower.contains("non-kopi") || lower.contains("tea")) {
                return NON_COFFEE;
            }
            if (lower.contains("main") || lower.contains("nasi") || lower.contains("makanan berat")) {
                return MAIN_COURSE;
            }
            if (lower.contains("pastry") || lower.contains("snack") || lower.contains("deli") || lower.contains("ringan")) {
                return PASTRY;
            }
            return SIGNATURE;
        }
    }

    public enum OrderType {
        DINE_IN("Dine In"),
        TAKE_AWAY("Take Away");

        private final String label;

        OrderType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public enum OrderStatus {
        UNPAID("UNPAID", "Menunggu pembayaran di Kasir — tunjukkan kode order Anda."),
        PAID("DIPROSES", "Pembayaran diterima! Barista sedang meracik pesanan Anda."),
        READY("SIAP DIAMBIL", "Pesanan Anda sudah siap! Silakan ambil di meja pengambilan."),
        COMPLETED("SELESAI", "Pesanan telah selesai diambil. Terima kasih!"),
        CANCELLED("DIBATALKAN", "Pesanan ini telah dibatalkan dan stok menu telah dikembalikan.");

        private final String badgeText;
        private final String description;

        OrderStatus(String badgeText, String description) {
            this.badgeText = badgeText;
            this.description = description;
        }

        public String getBadgeText() {
            return badgeText;
        }

        public String getDescription() {
            return description;
        }

        public static OrderStatus fromCoreStatus(String status) {
            if (status == null) {
                return UNPAID;
            }
            return switch (status.toUpperCase()) {
                case com.pos.core.model.Order.STATUS_PAID,
                     com.pos.core.model.Order.STATUS_PREPARING -> PAID;
                case com.pos.core.model.Order.STATUS_READY -> READY;
                case com.pos.core.model.Order.STATUS_COMPLETED -> COMPLETED;
                case com.pos.core.model.Order.STATUS_CANCELLED -> CANCELLED;
                default -> UNPAID;
            };
        }
    }

    public static class MenuItem {
        private final int productId;
        private final String id;
        private final String name;
        private final String description;
        private final Category category;
        private final int basePrice;
        private final int largePrice;
        private final int stock;
        private final boolean beverage;
        private final String imagePath;
        private final Product coreProduct;

        public MenuItem(int productId, String id, String name, String description, Category category,
                        int basePrice, int largePrice, int stock, boolean beverage,
                        String imagePath, Product coreProduct) {
            this.productId = productId;
            this.id = id;
            this.name = name;
            this.description = description == null ? "" : description;
            this.category = category;
            this.basePrice = basePrice;
            this.largePrice = largePrice;
            this.stock = Math.max(0, stock);
            this.beverage = beverage;
            this.imagePath = imagePath == null ? "" : imagePath;
            this.coreProduct = coreProduct;
        }

        public int getProductId() {
            return productId;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public Category getCategory() {
            return category;
        }

        public int getBasePrice() {
            return basePrice;
        }

        public int getLargePrice() {
            return largePrice;
        }

        public int getStock() {
            return stock;
        }

        public boolean isBeverage() {
            return beverage;
        }

        public String getImagePath() {
            return imagePath;
        }

        public Product getCoreProduct() {
            return coreProduct;
        }
    }

    public static class ItemCustomization {
        private final String size;
        private final String temperature;
        private final String iceLevel;
        private final String sugarLevel;
        private final boolean extraEspresso;
        private final boolean oatMilk;
        private final String servingOption;
        private final String note;

        public ItemCustomization(String size, String temperature, String iceLevel, String sugarLevel,
                                 boolean extraEspresso, boolean oatMilk, String servingOption, String note) {
            this.size = (size == null || size.isBlank()) ? "Regular" : size;
            this.temperature = (temperature == null || temperature.isBlank()) ? "Iced" : temperature;
            this.iceLevel = (iceLevel == null || iceLevel.isBlank()) ? "Normal Ice" : iceLevel;
            this.sugarLevel = (sugarLevel == null || sugarLevel.isBlank()) ? "Normal Sugar" : sugarLevel;
            this.extraEspresso = extraEspresso;
            this.oatMilk = oatMilk;
            this.servingOption = (servingOption == null || servingOption.isBlank()) ? "Dihangatkan" : servingOption;
            String trimmedNote = note == null ? "" : note.trim();
            this.note = trimmedNote.length() > 60 ? trimmedNote.substring(0, 60) : trimmedNote;
        }

        public int calculateUnitPrice(MenuItem item) {
            if (!item.isBeverage()) {
                return item.getBasePrice();
            }
            int price = "Large".equalsIgnoreCase(size) ? item.getLargePrice() : item.getBasePrice();
            if (extraEspresso) {
                price += 5000;
            }
            if (oatMilk) {
                price += 7000;
            }
            return price;
        }

        public String getSize() {
            return size;
        }

        public String getNote() {
            return note;
        }

        public String getSummary(MenuItem item) {
            if (!item.isBeverage()) {
                return servingOption;
            }
            List<String> parts = new ArrayList<>();
            parts.add(size);
            parts.add(temperature);
            if ("Iced".equalsIgnoreCase(temperature) && !"N/A".equalsIgnoreCase(iceLevel)) {
                parts.add(iceLevel);
            }
            parts.add(sugarLevel);
            if (extraEspresso) {
                parts.add("Extra Shot");
            }
            if (oatMilk) {
                parts.add("Oat Milk");
            }
            return String.join(" • ", parts);
        }

        public String toCoreNote(MenuItem item) {
            String summary = getSummary(item);
            if (note.isEmpty()) {
                return summary;
            }
            return summary + " | " + note;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof ItemCustomization other)) return false;
            return extraEspresso == other.extraEspresso
                    && oatMilk == other.oatMilk
                    && Objects.equals(size, other.size)
                    && Objects.equals(temperature, other.temperature)
                    && Objects.equals(iceLevel, other.iceLevel)
                    && Objects.equals(sugarLevel, other.sugarLevel)
                    && Objects.equals(servingOption, other.servingOption)
                    && Objects.equals(note, other.note);
        }

        @Override
        public int hashCode() {
            return Objects.hash(size, temperature, iceLevel, sugarLevel, extraEspresso, oatMilk, servingOption, note);
        }
    }

    public static class CartItem {
        private final MenuItem menuItem;
        private final ItemCustomization customization;
        private int quantity;
        private final int unitPriceOverride;

        public CartItem(MenuItem menuItem, ItemCustomization customization, int quantity) {
            this(menuItem, customization, quantity, customization.calculateUnitPrice(menuItem));
        }

        public CartItem(MenuItem menuItem, ItemCustomization customization, int quantity, int unitPrice) {
            this.menuItem = menuItem;
            this.customization = customization;
            this.quantity = Math.max(1, quantity);
            this.unitPriceOverride = unitPrice;
        }

        public MenuItem getMenuItem() {
            return menuItem;
        }

        public ItemCustomization getCustomization() {
            return customization;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = Math.max(1, quantity);
        }

        public int getUnitPrice() {
            return unitPriceOverride;
        }

        public int getSubtotal() {
            return unitPriceOverride * quantity;
        }
    }

    public static class Order {
        private final int coreOrderId;
        private final String orderCode;
        private final String customerName;
        private final OrderType orderType;
        private final String tableNumber;
        private final List<CartItem> items;
        private final int subtotal;
        private final int tax;
        private final int total;
        private final OrderStatus status;
        private final LocalDateTime createdAt;

        public Order(int coreOrderId, String orderCode, String customerName, OrderType orderType,
                     String tableNumber, List<CartItem> items, int subtotal, int tax, int total,
                     OrderStatus status, LocalDateTime createdAt) {
            this.coreOrderId = coreOrderId;
            this.orderCode = orderCode;
            this.customerName = customerName;
            this.orderType = orderType;
            this.tableNumber = tableNumber == null ? "" : tableNumber;
            this.items = items;
            this.subtotal = subtotal;
            this.tax = tax;
            this.total = total;
            this.status = status;
            this.createdAt = createdAt;
        }

        public int getCoreOrderId() {
            return coreOrderId;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public String getCustomerName() {
            return customerName;
        }

        public OrderType getOrderType() {
            return orderType;
        }

        public String getTableNumber() {
            return tableNumber;
        }

        public List<CartItem> getItems() {
            return items;
        }

        public int getSubtotal() {
            return subtotal;
        }

        public int getTax() {
            return tax;
        }

        public int getTotal() {
            return total;
        }

        public OrderStatus getStatus() {
            return status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }

    public static class ValidationResult<T> {
        private final boolean valid;
        private final String message;
        private final T data;

        private ValidationResult(boolean valid, String message, T data) {
            this.valid = valid;
            this.message = message;
            this.data = data;
        }

        public static <T> ValidationResult<T> ok(T data) {
            return new ValidationResult<>(true, "OK", data);
        }

        public static <T> ValidationResult<T> error(String message) {
            return new ValidationResult<>(false, message, null);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public T getData() {
            return data;
        }
    }

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final List<CartItem> cart = new ArrayList<>();

    public void addDataChangeListener(Runnable listener) {
        LocalDataStore.addChangeListener(listener);
    }

    public static String formatRupiah(int amount) {
        return AppConfig.formatRupiah(amount);
    }

    public static String formatTimestamp(LocalDateTime dt) {
        return AppConfig.formatDateTime(dt);
    }

    public List<MenuItem> filterMenu(Category category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<MenuItem> result = new ArrayList<>();
        for (Product p : productDAO.findAll()) {
            MenuItem mi = toMenuItem(p);
            boolean catMatch = (category == null || category == Category.SEMUA || mi.getCategory() == category);
            boolean queryMatch = q.isEmpty()
                    || mi.getName().toLowerCase().contains(q)
                    || mi.getDescription().toLowerCase().contains(q)
                    || mi.getCategory().getLabel().toLowerCase().contains(q);
            if (catMatch && queryMatch) {
                result.add(mi);
            }
        }
        return result;
    }

    public int getRemainingAvailableStock(MenuItem item) {
        if (item == null) {
            return 0;
        }
        int inCart = 0;
        for (CartItem ci : cart) {
            if (ci.getMenuItem().getProductId() == item.getProductId()) {
                inCart += ci.getQuantity();
            }
        }
        return Math.max(0, item.getStock() - inCart);
    }

    public List<CartItem> getCart() {
        return cart;
    }

    public void clearCart() {
        cart.clear();
    }

    public int getTotalCartCount() {
        int total = 0;
        for (CartItem ci : cart) {
            total += ci.getQuantity();
        }
        return total;
    }

    public int getCartSubtotal() {
        int sum = 0;
        for (CartItem ci : cart) {
            sum += ci.getSubtotal();
        }
        return sum;
    }

    public int getCartTax() {
        return Math.round(getCartSubtotal() * 0.10f);
    }

    public int getCartTotal() {
        return getCartSubtotal() + getCartTax();
    }

    public ValidationResult<CartItem> addToCart(MenuItem item, ItemCustomization customization, int qty) {
        if (item == null) {
            return ValidationResult.error("Menu tidak valid.");
        }
        if (qty <= 0) {
            return ValidationResult.error("Jumlah pesanan minimal 1.");
        }
        int remaining = getRemainingAvailableStock(item);
        if (qty > remaining) {
            return ValidationResult.error("Stok \"" + item.getName() + "\" tersisa " + remaining + " porsi.");
        }

        for (CartItem existing : cart) {
            if (existing.getMenuItem().getProductId() == item.getProductId()
                    && existing.getCustomization().equals(customization)) {
                existing.setQuantity(existing.getQuantity() + qty);
                return ValidationResult.ok(existing);
            }
        }

        CartItem added = new CartItem(item, customization, qty);
        cart.add(added);
        return ValidationResult.ok(added);
    }

    public ValidationResult<Void> updateCartItemQuantity(int index, int newQty) {
        if (index < 0 || index >= cart.size()) {
            return ValidationResult.error("Item keranjang tidak ditemukan.");
        }
        if (newQty <= 0) {
            cart.remove(index);
            return ValidationResult.ok(null);
        }
        CartItem target = cart.get(index);
        int delta = newQty - target.getQuantity();
        if (delta > 0 && delta > getRemainingAvailableStock(target.getMenuItem())) {
            return ValidationResult.error("Stok \"" + target.getMenuItem().getName() + "\" tidak mencukupi.");
        }
        target.setQuantity(newQty);
        return ValidationResult.ok(null);
    }

    public void removeCartItem(int index) {
        if (index >= 0 && index < cart.size()) {
            cart.remove(index);
        }
    }

    public ValidationResult<Order> checkout(String customerName, OrderType orderType, String tableNumber) {
        if (cart.isEmpty()) {
            return ValidationResult.error("Keranjang masih kosong. Pilih menu terlebih dahulu.");
        }
        String cleanName = customerName == null ? "" : customerName.trim();
        if (cleanName.isEmpty()) {
            return ValidationResult.error("Nama pelanggan wajib diisi sebelum checkout.");
        }
        String cleanTable = tableNumber == null ? "" : tableNumber.trim();
        if (orderType == OrderType.DINE_IN && cleanTable.isEmpty()) {
            return ValidationResult.error("Nomor meja wajib diisi untuk pesanan Dine In.");
        }

        // Validasi stok terbaru terhadap database
        List<Product> freshProducts = productDAO.findAll();
        for (CartItem ci : cart) {
            Product live = findProductById(freshProducts, ci.getMenuItem().getProductId());
            if (live == null || !live.isBisaDipesan() || live.getStok() < ci.getQuantity()) {
                return ValidationResult.error("Stok \"" + ci.getMenuItem().getName() + "\" tidak mencukupi.");
            }
        }

        List<OrderItem> coreItems = new ArrayList<>();
        for (CartItem ci : cart) {
            Product coreProd = ci.getMenuItem().getCoreProduct();
            String ukuran = "Large".equalsIgnoreCase(ci.getCustomization().getSize())
                    ? ProductVariant.SIZE_LARGE : ProductVariant.SIZE_REGULAR;
            ProductVariant matchedVar = coreProd != null ? coreProd.findVariantByUkuran(ukuran) : null;
            if (matchedVar == null && coreProd != null && !coreProd.getVariants().isEmpty()) {
                matchedVar = coreProd.getVariants().get(0);
                ukuran = matchedVar.getUkuran();
            }
            coreItems.add(new OrderItem(
                    0, 0,
                    ci.getMenuItem().getProductId(),
                    matchedVar != null ? matchedVar.getIdVariant() : null,
                    ci.getMenuItem().getName(),
                    ukuran,
                    ci.getUnitPrice(),
                    ci.getQuantity(),
                    ci.getCustomization().toCoreNote(ci.getMenuItem())
            ));
        }

        String storedCustomer = orderType == OrderType.DINE_IN
                ? cleanName + " (Meja " + cleanTable + ")"
                : cleanName + " (Take Away)";

        com.pos.core.model.Order created = orderDAO.createKioskOrder(storedCustomer, coreItems);
        if (created == null) {
            return ValidationResult.error("Gagal menyimpan pesanan ke database.");
        }
        cart.clear();
        return ValidationResult.ok(toKioskOrder(created));
    }

    public List<Order> getOrders() {
        List<Order> list = new ArrayList<>();
        for (com.pos.core.model.Order o : orderDAO.findAll()) {
            list.add(toKioskOrder(o));
        }
        return list;
    }

    public ValidationResult<Order> findOrderByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return ValidationResult.error("Masukkan kode order yang ingin dicari.");
        }
        com.pos.core.model.Order found = orderDAO.findByCode(code.trim());
        if (found == null) {
            return ValidationResult.error("Pesanan dengan kode \"" + code.trim() + "\" tidak ditemukan.");
        }
        return ValidationResult.ok(toKioskOrder(found));
    }

    public ValidationResult<Order> cancelUnpaidOrder(String orderCode) {
        com.pos.core.model.Order found = orderDAO.findByCode(orderCode);
        if (found == null) {
            return ValidationResult.error("Pesanan tidak ditemukan.");
        }
        if (!com.pos.core.model.Order.STATUS_UNPAID.equalsIgnoreCase(found.getStatus())) {
            return ValidationResult.error("Hanya pesanan berstatus UNPAID yang dapat dibatalkan.");
        }
        boolean ok = orderDAO.cancelUnpaidOrder(found.getIdOrder());
        if (!ok) {
            return ValidationResult.error("Gagal membatalkan pesanan.");
        }
        return ValidationResult.ok(toKioskOrder(orderDAO.findByCode(orderCode)));
    }

    public ValidationResult<Order> advanceOrderStatus(String orderCode) {
        com.pos.core.model.Order found = orderDAO.findByCode(orderCode);
        if (found == null) {
            return ValidationResult.error("Pesanan tidak ditemukan.");
        }
        String st = found.getStatus() == null ? "" : found.getStatus().toUpperCase();
        if (com.pos.core.model.Order.STATUS_UNPAID.equals(st)) {
            com.pos.core.model.Order paid = orderDAO.payExistingOrder(
                    found.getIdOrder(), null, com.pos.core.model.Order.METODE_QRIS, found.getTotalHarga());
            return ValidationResult.ok(toKioskOrder(paid));
        } else if (com.pos.core.model.Order.STATUS_PAID.equals(st)
                || com.pos.core.model.Order.STATUS_PREPARING.equals(st)) {
            orderDAO.updateStatus(found.getIdOrder(), com.pos.core.model.Order.STATUS_READY);
            return ValidationResult.ok(toKioskOrder(orderDAO.findByCode(orderCode)));
        } else if (com.pos.core.model.Order.STATUS_READY.equals(st)) {
            orderDAO.updateStatus(found.getIdOrder(), com.pos.core.model.Order.STATUS_COMPLETED);
            return ValidationResult.ok(toKioskOrder(orderDAO.findByCode(orderCode)));
        }
        return ValidationResult.error("Status pesanan sudah final.");
    }

    private MenuItem toMenuItem(Product p) {
        Category cat = Category.fromCategoryName(p.getNamaKategori());
        boolean isBev = (cat == Category.SIGNATURE || cat == Category.NON_COFFEE);

        ProductVariant regVar = p.findVariantByUkuran(ProductVariant.SIZE_REGULAR);
        int basePrice = regVar != null ? regVar.getHarga() : p.getHargaMulai();

        ProductVariant largeVar = p.findVariantByUkuran(ProductVariant.SIZE_LARGE);
        int largePrice = largeVar != null ? largeVar.getHarga() : (basePrice + 6000);

        int effectiveStock = p.isBisaDipesan() ? p.getStok() : 0;
        String codeId = String.format("FR-%02d", p.getIdProduct());

        return new MenuItem(
                p.getIdProduct(), codeId, p.getNamaProduk(), p.getDeskripsi(),
                cat, basePrice, largePrice, effectiveStock, isBev, p.getGambarPath(), p
        );
    }

    private Order toKioskOrder(com.pos.core.model.Order core) {
        String rawName = core.getNamaPelanggan() == null ? "Pelanggan" : core.getNamaPelanggan();
        OrderType type = OrderType.TAKE_AWAY;
        String table = "";
        String cleanName = rawName;

        int mejaIdx = rawName.indexOf("(Meja ");
        if (mejaIdx >= 0) {
            type = OrderType.DINE_IN;
            cleanName = rawName.substring(0, mejaIdx).trim();
            int closeIdx = rawName.indexOf(')', mejaIdx);
            table = closeIdx > mejaIdx ? rawName.substring(mejaIdx + 6, closeIdx).trim() : "-";
        } else if (rawName.endsWith("(Take Away)")) {
            cleanName = rawName.substring(0, rawName.length() - "(Take Away)".length()).trim();
        }

        List<CartItem> kioskItems = new ArrayList<>();
        int subtotal = 0;
        for (OrderItem oi : core.getItems()) {
            MenuItem mi = new MenuItem(
                    oi.getIdProduct() != null ? oi.getIdProduct() : 0,
                    String.format("FR-%02d", oi.getIdProduct() != null ? oi.getIdProduct() : 0),
                    oi.getNamaProdukSnapshot(), "", Category.SIGNATURE,
                    oi.getHargaSatuan(), oi.getHargaSatuan(), 99, true, "", null
            );
            String sizeLabel = ProductVariant.SIZE_LARGE.equalsIgnoreCase(oi.getUkuranSnapshot()) ? "Large" : "Regular";
            ItemCustomization cust = new ItemCustomization(
                    sizeLabel, "Iced", "Normal Ice", "Normal Sugar",
                    false, false, "Dihangatkan", oi.getCatatanKustom()
            );
            CartItem ci = new CartItem(mi, cust, oi.getQty(), oi.getHargaSatuan());
            kioskItems.add(ci);
            subtotal += ci.getSubtotal();
        }
        int total = core.getTotalHarga() > 0 ? core.getTotalHarga() : subtotal;
        int tax = Math.max(0, total - subtotal);

        return new Order(
                core.getIdOrder(),
                core.getKodeOrder(),
                cleanName,
                type,
                table,
                kioskItems,
                subtotal,
                tax,
                total,
                OrderStatus.fromCoreStatus(core.getStatus()),
                core.getCreatedAt()
        );
    }

    private Product findProductById(List<Product> list, int idProduct) {
        for (Product p : list) {
            if (p.getIdProduct() == idProduct) {
                return p;
            }
        }
        return null;
    }
}
