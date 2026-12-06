# Fore Coffee — Java Swing Point of Sale (3-Role Unified Suite)

Aplikasi **Point of Sale (POS)** terpadu berbasis **Java Swing + FlatLaf 3.6.1 + MySQL (`db_pos_app`)** yang menyatukan **3 aplikasi terpisah** (**Kiosk Pembeli**, **Kasir POS**, **Admin Back-Office**) dalam **satu arsitektur Maven bersih tanpa redudansi**.

---

## Pembagian Tugas Tim

| Anggota | Peran | Paket Utama |
| :--- | :--- | :--- |
| **Elfandy** | Database & Core (ERD, SQL, Docker, Config, Model, DAO) | `database/`, `docker-compose.yml`, `com.pos.core.*` |
| **Habi** | App Pembeli (Self-Order Kiosk, Katalog, Kustomisasi, Checkout UNPAID, Status Order) | `com.pos.kiosk.*` |
| **Haikal** | App Kasir (Login Kasir, Antrean Auto-Refresh, Input Order, Pembayaran & Kembalian) | `com.pos.kasir.*` |
| **Giffa** | App Admin (Login Admin, CRUD Menu/Kategori/Foto, Toggle Stok Real-Time, Akun Kasir, Dashboard Omzet) | `com.pos.admin.*` |
| **Agung** | UI/UX FlatLaf, Komponen Reusable, Cetak Struk, Export CSV/PDF & Integrasi QA 3 App | `com.pos.ui.*`, `com.pos.MainLauncher` |

---

## Arsitektur Proyek (Zero Redundancy)

```text
Java_Point-of-sales_Fore/
├── pom.xml                                  # Single Maven build (Java 17, FlatLaf 3.6.1, MySQL Connector/J 8.3.0)
├── docker-compose.yml                       # Auto-setup MySQL 8.4 + import database/db_pos_app.sql
├── database/
│   └── db_pos_app.sql                       # Skrip SQL tunggal (6 tabel + 4 index + 3 SQL view + seed SHA-256)
├── docs/
│   ├── Brief_Database_ERD_POS_3Role.docx    # Dokumentasi ERD & kontrak tabel
│   └── ERD_KAFE.png                         # Diagram ERD
├── assets/images/
│   ├── brand/                               # Logo Fore Coffee (fore_logo.png, fore_mark.png)
│   └── menu/                                # Foto menu produk (FR-01..FR-10.jpg, sample_*.png)
└── src/main/java/com/pos/
    ├── MainLauncher.java                    # Launcher terpadu & mode uji integrasi 3 aplikasi sekaligus
    ├── core/                                # Single Source of Truth (Config, Model, DAO, LocalDataStore)
    │   ├── config/                          # AppConfig, DatabaseConfig, PasswordUtil (SHA-256)
    │   ├── model/                           # Category, Product, ProductVariant, Order, OrderItem, User, ReportModels
    │   └── dao/                             # CategoryDAO, ProductDAO, UserDAO, OrderDAO, ReportDAO, LocalDataStore
    ├── ui/                                  # Shared UI & Output Services (Agung)
    │   ├── theme/POSTheme.java              # Tema FlatLaf 3.6.1 + Palet 5 Warna Fore Coffee
    │   ├── components/                      # RoundedCardPanel, ModernToggleSwitch, RevenueChartPanel, WrapLayout, dll.
    │   └── output/                          # ReceiptService (Struk Kasir) & ReportExportService (CSV/PDF Admin)
    ├── kiosk/                               # App Pembeli / Self-Order Kiosk (Habi)
    ├── kasir/                               # App Kasir / POS (Haikal)
    └── admin/                               # App Admin / Back-Office (Giffa)
```

---

## Setup Database (`db_pos_app`)

### Opsi 1: Docker Compose (Otomatis)
```bash
docker compose up -d
```
Container `database-fore-coffe` otomatis menjalankan `database/db_pos_app.sql` di `localhost:3306` (`root` / `root`).

### Opsi 2: XAMPP / Laragon
1. Jalankan service **MySQL**.
2. Import file `database/db_pos_app.sql` lewat phpMyAdmin atau DBeaver.
3. Sesuaikan koneksi melalui tombol **Pengaturan Database** di `MainLauncher` atau `AdminApp`.

> **Mode Lokal Otomatis:** Jika MySQL belum dinyalakan, seluruh aplikasi (Kiosk, Kasir, Admin) otomatis memakai `LocalDataStore` bersama sehingga tetap bisa langsung dijalankan dan diuji integrasinya.

---

## Cara Build & Menjalankan

Pastikan **JDK 17+** dan **Apache Maven** sudah terpasang.

### 1. Compile proyek
```bash
mvn compile
```

### 2. Jalankan Launcher Terpadu (Disarankan untuk Demo & QA 3 App)
```bash
mvn exec:java
```

### 3. Jalankan Masing-Masing Aplikasi Secara Terpisah
```bash
# App Pembeli (Kiosk - Habi)
mvn exec:java -Dexec.mainClass="com.pos.kiosk.KioskApp"

# App Kasir (POS - Haikal)
mvn exec:java -Dexec.mainClass="com.pos.kasir.KasirApp"

# App Admin (Back-Office - Giffa)
mvn exec:java -Dexec.mainClass="com.pos.admin.AdminApp"
```

---

## Akun Demo Siap Pakai (SHA-256)

| Role | Username | Password | Aplikasi |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `admin123` | App Admin (Back-Office) |
| **KASIR** | `haikal` | `kasir123` | App Kasir (POS) |
| **KASIR** | `nadia` | `kasir123` | App Kasir (POS) |
| **KASIR (Nonaktif)** | `reza` | `kasir123` | Contoh akun soft-delete (`is_active = 0`) |

---

## Pengelolaan Remote Tim (Git)

Repositori lokal ini mendukung sinkronisasi lintas repo teman menggunakan multi-remote:
- `origin` → `https://github.com/agungmardika/Java_Point-of-sales_Fore.git`
- `elfandy` → `https://github.com/Kurousagi28/POS-JAVA-SWING-FORE-COFFE.git`
- `habi` → `https://github.com/Muhammad-Habiburrahman/POS_Project_PBO.git`
- `haikal` → `https://github.com/haikaln286-blip/Foree-Coffee-GUI-Java-Swing.git`
- `giffa` → `https://github.com/rfgffaa/Cafe-Fore-Admin-POS.git`
