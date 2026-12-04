/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.service;

import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
/**
 *
 * @author Aksara
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }
        String q = keyword.trim().toLowerCase();
        return productRepository.findAll().stream()
                .filter(p -> (p.getNamaBarang() != null && p.getNamaBarang().toLowerCase().contains(q))
                        || (p.getKodeBarang() != null && p.getKodeBarang().toLowerCase().contains(q)))
                .toList();
    }

    public Product saveProduct(Integer id, String kodeBarang, String namaBarang, Category category, String satuan,
                               BigDecimal hargaBeli, BigDecimal hargaJual, Integer stok, Integer stokMinimum) {

        if (kodeBarang == null || kodeBarang.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang wajib diisi!");
        }
        if (namaBarang == null || namaBarang.trim().isEmpty()) {
        }
        if (category == null) {
            throw new IllegalArgumentException("Pilih kategori barang terlebih dahulu!");
        }
        if (satuan == null || satuan.trim().isEmpty()) {
            throw new IllegalArgumentException("Satuan Barang Wajib diisi!");
        }
        if (hargaBeli == null || hargaJual == null || hargaBeli.compareTo(BigDecimal.ZERO) < 0 || hargaJual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga beli dan harga jual harus bernilai positif!");
        }
        if (hargaJual.compareTo(hargaBeli) < 0) {
            throw new IllegalArgumentException("Harga jual tidak boleh lebih rendah dari harga beli!");
        }
        if (stok == null || stok < 0 || stokMinimum == null || stokMinimum < 0) {
            throw new IllegalArgumentException("Stok dan stok minimum tidak boleh negatif!");
        }

        String cleanKode = kodeBarang.trim();
        // Cek duplikasi kode barang
        boolean kodeSudahAda = productRepository.findAll().stream()
                .anyMatch(p -> p.getKodeBarang().equalsIgnoreCase(cleanKode)
                        && (id == null || !p.getId().equals(id)));
        if (kodeSudahAda) {
            throw new IllegalArgumentException("Kode barang '" + cleanKode + "' sudah digunakan produk lain!");
        }

        Product product = (id == null)
                ? new Product()
                : productRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan."));

        product.setKodeBarang(cleanKode);
        product.setNamaBarang(namaBarang.trim());
        product.setCategory(category);
        product.setSatuan(satuan);
        product.setHargaBeli(hargaBeli);
        product.setHargaJual(hargaJual);
        product.setStok(stok);
        product.setStokMinimum(stokMinimum);

        return productRepository.save(product);
    }

    public void deleteProduct(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Pilih produk yang ingin dihapus terlebih dahulu.");
        }
        productRepository.deleteById(id);
    }
}
