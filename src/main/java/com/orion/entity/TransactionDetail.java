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
@Table(name = "transaction_details")
public class TransactionDetail {

    @EmbeddedId
    private TransactionDetailId id = new TransactionDetailId();

    @ManyToOne
    @MapsId("idTransaksi")
    @JoinColumn(name = "id_transaksi", nullable = false)
    private Transaction transaction;

    @ManyToOne
    @MapsId("idProduct")
    @JoinColumn(name = "id_product", nullable = false)
    private Product product;

    @Column(name = "nama_barang_snapshot", nullable = false, length = 150)
    private String namaBarangSnapshot;

    @Column(name = "harga_satuan", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaSatuan;

    @Column(name = "qty", nullable = false)
    private Integer qty;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
}
