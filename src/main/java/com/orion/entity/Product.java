/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
/**
 *
 * @author Aksara
 */
@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product")
    private Integer id;

    @Column(name = "kode_barang", unique = true, nullable = false, length = 50)
    private String kodeBarang;

    @ManyToOne
    @JoinColumn(name = "id_categories")
    private Category category;

    @Column(name = "nama_barang", nullable = false, length = 150)
    private String namaBarang;

    @Column(name = "satuan", nullable = false, length = 30)
    private String satuan;

    @Column(name = "harga_beli", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaBeli;

    @Column(name = "harga_jual", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaJual;

    @Column(nullable = false)
    private Integer stok = 0;

    @Column(name = "stok_minimum", nullable = false)
    private Integer stokMinimum = 5;
}
