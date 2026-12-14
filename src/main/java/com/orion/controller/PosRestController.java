package com.orion.controller;

import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.entity.Transaction;
import com.orion.repository.CategoryRepository;
import com.orion.service.ProductService;
import com.orion.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PosRestController {

    private final ProductService productService;
    private final TransactionService transactionService;
    private final CategoryRepository categoryRepository;

    // Endpoint 1: Cek Status Server API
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
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Endpoint 3: Daftar Semua Kategori
    @GetMapping("/categories")
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Endpoint 4: Riwayat Semua Transaksi
    @GetMapping("/transactions")
    public List<Transaction> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    // Endpoint 5: Ringkasan Penjualan Hari Ini
    @GetMapping("/dashboard/today")
    public Map<String, Object> getTodaySummary() {
        LocalDate today = LocalDate.now();
        List<Transaction> allTrx = transactionService.getAllTransactions();

        BigDecimal omzetHariIni = BigDecimal.ZERO;
        int jumlahNota = 0;

        for (Transaction t : allTrx) {
            if (t.getTanggalWaktu() != null && t.getTanggalWaktu().toLocalDate().equals(today)) {
                omzetHariIni = omzetHariIni.add(t.getTotalHarga());
                jumlahNota++;
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("tanggal", today.toString());
        summary.put("jumlahTransaksi", jumlahNota);
        summary.put("omzetHariIni", omzetHariIni);
        return summary;
    }
}