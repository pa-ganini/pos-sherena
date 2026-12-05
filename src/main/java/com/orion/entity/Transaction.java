/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Aksara
 */
@Data
@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (name = "id_transaksi")
    private Integer id;

    @Column(name = "no_invoice", unique = true, nullable = false, length = 50)
    private String noInvoice;

    @Column(name = "tanggal_waktu", nullable = false)
    private LocalDateTime tanggalWaktu;

    @Column(name = "total_harga", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalHarga;

    @Column(name = "uang_bayar", nullable = false, precision = 12, scale = 2)
    private BigDecimal uangBayar;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal kembalian;
    
    @Column(name = "metode_pembayaran", nullable = false, length = 20)
    private String metodePembayaran;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true, 
                fetch = FetchType.EAGER)
    private List<TransactionDetail> details = new ArrayList<>();
}
