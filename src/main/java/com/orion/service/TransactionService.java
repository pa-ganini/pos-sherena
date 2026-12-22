package com.orion.service;

import com.orion.entity.*;
import com.orion.repository.ProductRepository;
import com.orion.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.orion.event.DataChangedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;

    public static class CartItem {

        public final Product product;
        public int qty;
        public String satuan;
        public int isiKonversi;
        public BigDecimal hargaSatuan;

        // Constructor baru (dipakai KasirPanel untuk Pcs / Pack)
        public CartItem(Product product, int qty, String satuan, int isiKonversi, BigDecimal hargaSatuan) {
            this.product = product;
            this.qty = qty;
            this.satuan = satuan;
            this.isiKonversi = isiKonversi > 0 ? isiKonversi : 1;
            this.hargaSatuan = hargaSatuan;
        }

        // Tambahkan ini: Constructor lama (dipakai PosRestController, default satuan terkecil)
        public CartItem(Product product, int qty) {
            this(
                    product,
                    qty,
                    product.getSatuan() != null ? product.getSatuan() : "Pcs",
                    1,
                    product.getHargaJual()
            );
        }

        public BigDecimal getSubtotal() {
            return hargaSatuan.multiply(BigDecimal.valueOf(qty));
        }

        public int getTotalPcs() {
            return qty * isiKonversi;
        }
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public String generateKodeTransaksi() {
        String tgl = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long urutan = transactionRepository.count() + 1;
        return "SHR-" + tgl + "-" + urutan;
    }

    @Transactional
    public Transaction checkout(List<CartItem> cartItems, BigDecimal uangBayar, String metodePembayaran, Integer userId) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Keranjang belanja masih kosong!");
        }

        BigDecimal totalHarga = cartItems.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (uangBayar == null || uangBayar.compareTo(totalHarga) < 0) {
            throw new IllegalArgumentException("Uang bayar kurang dari total belanja!");
        }

        Transaction trx = new Transaction();
        trx.setNoInvoice(generateKodeTransaksi());
        trx.setTanggalWaktu(LocalDateTime.now());
        trx.setTotalHarga(totalHarga);
        trx.setUangBayar(uangBayar);
        trx.setKembalian(uangBayar.subtract(totalHarga));
        trx.setMetodePembayaran(metodePembayaran != null ? metodePembayaran : "TUNAI");

        List<TransactionDetail> detailList = new ArrayList<>();

        for (CartItem item : cartItems) {
            Product dbProduct = productRepository.findById(item.product.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Produk tidak ditemukan: " + item.product.getNamaBarang()));

            int pcsTerpotong = item.getTotalPcs();
            if (dbProduct.getStok() < pcsTerpotong) {
                throw new IllegalArgumentException("Stok tidak mencukupi untuk: " + dbProduct.getNamaBarang()
                        + " (Butuh: " + pcsTerpotong + " " + dbProduct.getSatuan()
                        + ", Sisa: " + dbProduct.getStok() + ")");
            }

            dbProduct.setStok(dbProduct.getStok() - pcsTerpotong);
            productRepository.save(dbProduct);

            TransactionDetail detail = new TransactionDetail();
            detail.setId(new TransactionDetailId());
            detail.setTransaction(trx);
            detail.setProduct(dbProduct);
            detail.setNamaBarangSnapshot(dbProduct.getNamaBarang() + " (" + item.satuan + ")");
            detail.setQty(item.qty);
            BigDecimal hppPerPcs = dbProduct.getHargaBeli() != null ? dbProduct.getHargaBeli() : BigDecimal.ZERO;
            detail.setHargaBeliSaatTransaksi(hppPerPcs.multiply(BigDecimal.valueOf(item.isiKonversi)));
            detail.setHargaSatuan(item.hargaSatuan);
            detail.setSubtotal(item.getSubtotal());

            detailList.add(detail);
        }

        trx.setDetails(detailList);
        Transaction saved = transactionRepository.save(trx);
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.TRANSACTION));
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.PRODUCT));
        return saved;
    }
}