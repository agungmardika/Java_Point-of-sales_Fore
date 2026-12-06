package com.pos.kasir.service;

import com.pos.core.dao.CategoryDAO;
import com.pos.core.dao.LocalDataStore;
import com.pos.core.dao.OrderDAO;
import com.pos.core.dao.ProductDAO;
import com.pos.core.dao.UserDAO;
import com.pos.core.model.Category;
import com.pos.core.model.Order;
import com.pos.core.model.OrderItem;
import com.pos.core.model.Product;
import com.pos.core.model.User;
import java.util.List;

/**
 * Service facade untuk App Kasir (POS) — Jobdesk Haikal.
 * Tidak lagi menyimpan data dummy terpisah; langsung terhubung ke shared DAO
 * (`UserDAO`, `CategoryDAO`, `ProductDAO`, `OrderDAO`) untuk sinkronisasi real-time
 * dengan App Kiosk (Habi) dan App Admin (Giffa).
 */
public class KasirService {
    private static final KasirService INSTANCE = new KasirService();

    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    private User currentUser;

    private KasirService() {
    }

    public static KasirService getInstance() {
        return INSTANCE;
    }

    public void addDataChangeListener(Runnable listener) {
        LocalDataStore.addChangeListener(listener);
    }

    public UserDAO.AuthResult authenticateKasir(String username, String password) {
        UserDAO.AuthResult result = userDAO.authenticateKasir(username, password);
        if (result.isSuccess()) {
            this.currentUser = result.getUser();
        }
        return result;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<Category> getActiveCategories() {
        return categoryDAO.findActive();
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }

    public long getUnpaidKioskCount() {
        return orderDAO.countUnpaid();
    }

    public Order createKasirOrderAndPay(String namaPelanggan, List<OrderItem> cartItems,
                                        String metodeBayar, int uangBayar) {
        return orderDAO.createKasirOrderAndPay(namaPelanggan, currentUser, cartItems, metodeBayar, uangBayar);
    }

    public Order payExistingOrder(Order order, String metodeBayar, int uangBayar) {
        if (order == null) {
            return null;
        }
        return orderDAO.payExistingOrder(order.getIdOrder(), currentUser, metodeBayar, uangBayar);
    }

    public void updateOrderStatus(Order order, String newStatus) {
        if (order == null || newStatus == null) {
            return;
        }
        orderDAO.updateStatus(order.getIdOrder(), newStatus);
    }
}
