package com.orion.controller;

import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.entity.Transaction;
import com.orion.repository.CategoryRepository;
import com.orion.repository.TransactionRepository;
import com.orion.service.PdfService;
import com.orion.service.ProductService;
import com.orion.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "POS Sherena API", description = "Endpoint REST API untuk manajemen produk, kategori, dan transaksi kasir")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PosRestController {

    private final ProductService productService;
    private final TransactionService transactionService;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final PdfService pdfService;

    // Endpoint 1: Cek Status Server API
    @Operation(summary = "Cek status server", description = "Mengembalikan status server beserta total produk dan transaksi")
    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("app", "POS Sherena API");
        res.put("status", "ONLINE");
        res.put("totalProduk", productService.getAllProducts().size());
        res.put("totalTransaksi", transactionService.getAllTransactions().size());
        return res;
    }

    // Endpoint 2: Daftar Semua Produk
    @Operation(summary = "Ambil semua produk", description = "Menampilkan seluruh daftar produk ATK di database")
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Endpoint 3: Daftar Semua Kategori
    @Operation(summary = "Ambil semua kategori")
    @GetMapping("/categories")
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Endpoint 4: Riwayat Semua Transaksi
    @Operation(summary = "Riwayat transaksi", description = "Menampilkan seluruh riwayat nota transaksi")
    @GetMapping("/transactions")
    public List<TransactionDto> getAllTransactions() {
        List<TransactionDto> result = new ArrayList<>();
        for (Transaction t : transactionService.getAllTransactions()) {
            TransactionDto dto = new TransactionDto();
            dto.id = t.getId();
            dto.noInvoice = t.getNoInvoice();
            dto.tanggalWaktu = t.getTanggalWaktu() != null ? t.getTanggalWaktu().toString() : null;
            dto.metodePembayaran = t.getMetodePembayaran();
            dto.totalHarga = t.getTotalHarga();
            dto.uangBayar = t.getUangBayar();
            dto.kembalian = t.getKembalian();
            result.add(dto);
        }
        return result;
    }

    // Endpoint 5: Download Nota PDF (GET http://localhost:8080/api/transactions/{id}/nota)
    @Operation(summary = "Download nota PDF", description = "Mengunduh struk/nota transaksi dalam format PDF")
    @GetMapping("/transactions/{id}/nota")
    public ResponseEntity<byte[]> downloadNota(@PathVariable Integer id) throws Exception {
        Transaction trx = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaksi tidak ditemukan"));

        File tempFile = File.createTempFile("nota-" + trx.getNoInvoice() + "-", ".pdf");
        try {
            pdfService.generateStrukPdf(trx, tempFile);
            byte[] pdfBytes = Files.readAllBytes(tempFile.toPath());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Nota-" + trx.getNoInvoice() + ".pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } finally {
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    // Class DTO pembantu untuk Riwayat Transaksi
    public static class TransactionDto {
        public Integer id;
        public String noInvoice;
        public String tanggalWaktu;
        public String metodePembayaran;
        public BigDecimal totalHarga;
        public BigDecimal uangBayar;
        public BigDecimal kembalian;
    }

    // Endpoint 6: Ringkasan Penjualan & Laba Kotor Hari Ini
    @Operation(summary = "Ringkasan hari ini", description = "Menghitung jumlah nota, omzet, dan laba kotor hari ini")
    @GetMapping("/dashboard/today")
    public Map<String, Object> getTodaySummary() {
        LocalDate today = LocalDate.now();
        List<Transaction> allTrx = transactionService.getAllTransactions();

        BigDecimal omzetHariIni = BigDecimal.ZERO;
        BigDecimal labaHariIni = BigDecimal.ZERO;
        int jumlahNota = 0;

        for (Transaction t : allTrx) {
            if (t.getTanggalWaktu() != null && t.getTanggalWaktu().toLocalDate().equals(today)) {
                omzetHariIni = omzetHariIni.add(t.getTotalHarga());
                jumlahNota++;

                if (t.getDetails() != null) {
                    for (com.orion.entity.TransactionDetail d : t.getDetails()) {
                        BigDecimal hpp = d.getHargaBeliSaatTransaksi() != null ? d.getHargaBeliSaatTransaksi() : BigDecimal.ZERO;
                        BigDecimal labaItem = d.getHargaSatuan().subtract(hpp).multiply(BigDecimal.valueOf(d.getQty()));
                        labaHariIni = labaHariIni.add(labaItem);
                    }
                }
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("tanggal", today.toString());
        summary.put("jumlahTransaksi", jumlahNota);
        summary.put("omzetHariIni", omzetHariIni);
        summary.put("labaHariIni", labaHariIni);
        return summary;
    }

    // Endpoint 7: Proses Transaksi dari Web Kasir (POST http://localhost:8080/api/checkout)
    @Operation(summary = "Proses checkout", description = "Menyimpan transaksi baru dari kasir web dan mengurangi stok produk (mendukung Pcs & Pack)")
    @PostMapping("/checkout")
    public Map<String, Object> checkoutFromWeb(@RequestBody CheckoutRequest payload) {
        String metode = payload.metodePembayaran != null ? payload.metodePembayaran : "TUNAI";
        BigDecimal uangBayar = payload.uangBayar;

        List<Product> allProducts = productService.getAllProducts();
        List<TransactionService.CartItem> cartList = new ArrayList<>();

        for (CheckoutItemRequest item : payload.items) {
            Product prod = allProducts.stream()
                    .filter(p -> p.getId().equals(item.productId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan"));

            boolean isPack = "PACK".equalsIgnoreCase(item.tipeSatuan)
                    && prod.getHargaJualPack() != null
                    && prod.getHargaJualPack().compareTo(BigDecimal.ZERO) > 0
                    && prod.getIsiPerSatuanBeli() != null
                    && prod.getIsiPerSatuanBeli() > 1;

            if (isPack) {
                String namaPack = (prod.getSatuanBeli() != null && !prod.getSatuanBeli().trim().isEmpty())
                        ? prod.getSatuanBeli() : "Pack";
                cartList.add(new TransactionService.CartItem(
                        prod, item.qty, namaPack, prod.getIsiPerSatuanBeli(), prod.getHargaJualPack()));
            } else {
                String namaPcs = prod.getSatuan() != null ? prod.getSatuan() : "Pcs";
                cartList.add(new TransactionService.CartItem(
                        prod, item.qty, namaPcs, 1, prod.getHargaJual()));
            }
        }

        Transaction saved = transactionService.checkout(cartList, uangBayar, metode, null);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "SUCCESS");
        res.put("id", saved.getId());
        res.put("noInvoice", saved.getNoInvoice());
        res.put("totalHarga", saved.getTotalHarga());
        res.put("kembalian", saved.getKembalian());
        return res;
    }

    public static class CheckoutRequest {

        public String metodePembayaran;
        public BigDecimal uangBayar;
        public List<CheckoutItemRequest> items;
    }

    public static class CheckoutItemRequest {

        public Integer productId;
        public int qty;
        public String tipeSatuan; // "PCS" atau "PACK"
    }
}