# Dokumentasi API - POS Sherena

Base URL: `http://localhost:8080/api`
Swagger UI: `http://localhost:8080/swagger-ui/index.html`

---

## Ringkasan Endpoint

| No | Method | Endpoint | Deskripsi |
|----|--------|----------|-----------|
| 1 | `GET` | `/api/status` | Cek status server API dan total data |
| 2 | `GET` | `/api/products` | Mengambil seluruh daftar produk |
| 3 | `GET` | `/api/categories` | Mengambil seluruh daftar kategori |
| 4 | `GET` | `/api/transactions` | Mengambil seluruh riwayat transaksi |
| 5 | `GET` | `/api/dashboard/today` | Ringkasan penjualan & laba kotor hari ini |
| 6 | `POST` | `/api/checkout` | Memproses transaksi checkout dari Web Kasir |

---

## Detail Endpoint

### 1. Cek Status Server
* **Method & URL:** `GET /api/status`
* **Deskripsi:** Mengecek apakah server API aktif beserta jumlah produk dan transaksi.
* **Response (`200 OK`):**
```json
{
  "app": "POS Sherena API",
  "status": "ONLINE",
  "totalProduk": 15,
  "totalTransaksi": 7
}
```

### 2. Daftar Semua Produk
* **Method & URL:** `GET /api/products`
* **Deskripsi:** Mengembalikan list seluruh data produk dari database.
* **Response (`200 OK`):** Array objek `Product`.

### 3. Daftar Semua Kategori
* **Method & URL:** `GET /api/categories`
* **Deskripsi:** Mengembalikan list seluruh data kategori barang.
* **Response (`200 OK`):** Array objek `Category`.

### 4. Riwayat Semua Transaksi
* **Method & URL:** `GET /api/transactions`
* **Deskripsi:** Mengembalikan list seluruh riwayat transaksi beserta detailnya.
* **Response (`200 OK`):** Array objek `Transaction`.

### 5. Ringkasan Hari Ini
* **Method & URL:** `GET /api/dashboard/today`
* **Deskripsi:** Menghitung jumlah nota, omzet, dan laba kotor khusus tanggal hari ini.
* **Response (`200 OK`):**
```json
{
  "tanggal": "2026-12-22",
  "jumlahTransaksi": 7,
  "omzetHariIni": 33000,
  "labaHariIni": 12500
}
```

### 6. Proses Transaksi Checkout
* **Method & URL:** `POST /api/checkout`
* **Deskripsi:** Menyimpan transaksi baru, mengurangi stok produk, dan menghitung kembalian. Default `metodePembayaran` adalah `"TUNAI"` jika tidak diisi.
* **Request Body (`application/json`):**
```json
{
  "metodePembayaran": "TUNAI",
  "uangBayar": 50000,
  "items": [
    {
      "productId": 1,
      "qty": 2
    },
    {
      "productId": 3,
      "qty": 1
    }
  ]
}
```
* **Response (`200 OK`):**
```json
{
  "status": "SUCCESS",
  "noInvoice": "INV-20261222-001",
  "totalHarga": 15000,
  "kembalian": 35000
}
```
* **Error:** Jika `productId` tidak ditemukan, server mengembalikan pesan `"Produk tidak ditemukan"`.
