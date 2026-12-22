package com.orion.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_in_history")
@Getter
@Setter
public class StockInHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private LocalDateTime tanggalWaktu;

    @Column(nullable = false)
    private String satuanBeli;

    @Column(nullable = false)
    private Integer jumlahBeli;

    @Column(nullable = false)
    private Integer isiPerSatuan;

    @Column(nullable = false)
    private Integer totalStokMasuk;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaBeliPerSatuan;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalBiaya;
}