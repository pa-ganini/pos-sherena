package com.orion.service;

import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.entity.StockInHistory;
import com.orion.event.DataChangedEvent;
import com.orion.repository.ProductRepository;
import com.orion.repository.StockInHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final StockInHistoryRepository stockInHistoryRepository;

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

    public Product saveProduct(Integer id, String kodeBarang, String namaBarang, Category category,
                               String satuan, BigDecimal hargaJual, BigDecimal hargaJualPack,
                               Integer stok, Integer stokMinimum) {

        if (kodeBarang == null || kodeBarang.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang wajib diisi!");
        }
        if (namaBarang == null || namaBarang.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang wajib diisi!");
        }
        if (category == null) {
            throw new IllegalArgumentException("Pilih kategori barang terlebih dahulu!");
        }
        if (satuan == null || satuan.trim().isEmpty()) {
            throw new IllegalArgumentException("Satuan barang wajib diisi!");
        }
        if (hargaJual == null || hargaJual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga jual harus bernilai positif!");
        }
        if (stok == null || stok < 0 || stokMinimum == null || stokMinimum < 0) {
            throw new IllegalArgumentException("Stok dan stok minimum tidak boleh negatif!");
        }

        String cleanKode = kodeBarang.trim();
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

        if (product.getHargaBeli() != null && product.getHargaBeli().compareTo(BigDecimal.ZERO) > 0
                && hargaJual.compareTo(product.getHargaBeli()) < 0) {
            throw new IllegalArgumentException("Harga jual tidak boleh lebih rendah dari harga beli (HPP)!");
        }

        product.setKodeBarang(cleanKode);
        product.setNamaBarang(namaBarang.trim());
        product.setCategory(category);
        product.setSatuan(satuan.trim());
        product.setHargaJual(hargaJual);
        product.setHargaJualPack(
                (hargaJualPack != null && hargaJualPack.compareTo(BigDecimal.ZERO) > 0)
                        ? hargaJualPack : null
        );
        product.setStok(stok);
        product.setStokMinimum(stokMinimum);

        if (product.getHargaBeli() == null) {
            product.setHargaBeli(BigDecimal.ZERO);
        }
        if (product.getSatuanBeli() == null || product.getSatuanBeli().trim().isEmpty()) {
            product.setSatuanBeli(satuan.trim());
        }
        if (product.getIsiPerSatuanBeli() == null || product.getIsiPerSatuanBeli() <= 0) {
            product.setIsiPerSatuanBeli(1);
        }

        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.PRODUCT));
        return saved;
    }

    @Transactional
    public Product restockProduk(Integer productId, int jumlahBeli, BigDecimal hargaBeliPerSatuan,
                                 String satuanBeli, int isiPerSatuan) {
        if (jumlahBeli <= 0 || isiPerSatuan <= 0) {
            throw new IllegalArgumentException("Jumlah beli dan isi per satuan harus lebih dari 0!");
        }
        if (hargaBeliPerSatuan == null || hargaBeliPerSatuan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga beli harus lebih dari 0!");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan."));

        int stokLama = product.getStok() != null ? product.getStok() : 0;
        int stokMasukPcs = jumlahBeli * isiPerSatuan;
        BigDecimal hppBaruPerPcs = hargaBeliPerSatuan.divide(
                BigDecimal.valueOf(isiPerSatuan), 2, RoundingMode.HALF_UP
        );

        product.setStok(stokLama + stokMasukPcs);
        product.setHargaBeli(hppBaruPerPcs);
        product.setSatuanBeli((satuanBeli == null || satuanBeli.trim().isEmpty())
                ? product.getSatuan() : satuanBeli.trim());
        product.setIsiPerSatuanBeli(isiPerSatuan);

        Product saved = productRepository.save(product);

        StockInHistory history = new StockInHistory();
        history.setProduct(saved);
        history.setTanggalWaktu(java.time.LocalDateTime.now());
        history.setSatuanBeli(saved.getSatuanBeli());
        history.setJumlahBeli(jumlahBeli);
        history.setIsiPerSatuan(isiPerSatuan);
        history.setTotalStokMasuk(stokMasukPcs);
        history.setHargaBeliPerSatuan(hargaBeliPerSatuan);
        history.setTotalBiaya(hargaBeliPerSatuan.multiply(BigDecimal.valueOf(jumlahBeli)));
        stockInHistoryRepository.save(history);

        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.PRODUCT));
        return saved;
    }

    @Transactional
    public void batalkanRestock(Integer historyId) {
        StockInHistory history = stockInHistoryRepository.findById(historyId)
                .orElseThrow(() -> new IllegalArgumentException("Data riwayat barang masuk tidak ditemukan!"));

        Product product = history.getProduct();
        if (product.getStok() < history.getTotalStokMasuk()) {
            throw new IllegalStateException(
                    "Tidak bisa membatalkan! Stok saat ini (" + product.getStok()
                    + ") lebih kecil dari stok yang pernah masuk (" + history.getTotalStokMasuk()
                    + "). Sebagian barang sudah terjual di kasir."
            );
        }

        product.setStok(product.getStok() - history.getTotalStokMasuk());
        productRepository.save(product);
        stockInHistoryRepository.delete(history);
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.PRODUCT));
    }
}