/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import java.util.concurrent.ThreadLocalRandom;
/**
 *
 * @author Aksara
 */
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;

    public static class CartItem {
        public final Product product;
        public int qty;

        public CartItem(Product product, int qty) {
            this.product = product;
            this.qty = qty;
        }

        public BigDecimal getSubtotal() {
            return product.getHargaJual().multiply(BigDecimal.valueOf(qty));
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

            if (dbProduct.getStok() < item.qty) {
                throw new IllegalArgumentException("Stok tidak mencukupi untuk: " + dbProduct.getNamaBarang()
                        + " (Sisa stok: " + dbProduct.getStok() + ")");
            }

            // Potong stok produk
            dbProduct.setStok(dbProduct.getStok() - item.qty);
            productRepository.save(dbProduct);

            // Buat detail transaksi dengan composite key
            TransactionDetail detail = new TransactionDetail();
            detail.setId(new TransactionDetailId());
            detail.setTransaction(trx);
            detail.setProduct(dbProduct);
            detail.setNamaBarangSnapshot(dbProduct.getNamaBarang());
            detail.setQty(item.qty);
            detail.setHargaBeliSaatTransaksi(
                    dbProduct.getHargaBeli() != null ? dbProduct.getHargaBeli() : BigDecimal.ZERO);
            detail.setHargaSatuan(dbProduct.getHargaJual());
            detail.setSubtotal(dbProduct.getHargaJual().multiply(BigDecimal.valueOf(item.qty)));

            detailList.add(detail);
        }

        trx.setDetails(detailList);
        Transaction saved = transactionRepository.save(trx);
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.TRANSACTION));
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.PRODUCT));
        return saved;
    }
}
