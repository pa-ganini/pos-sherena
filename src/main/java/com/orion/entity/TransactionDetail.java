package com.orion.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;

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
    @JsonIgnore
    private Transaction transaction;

    @ManyToOne
    @MapsId("idProduct")
    @JoinColumn(name = "id_product", nullable = false)
    private Product product;

    @Column(name = "nama_barang_snapshot", nullable = false, length = 150)
    private String namaBarangSnapshot;

    // Kunci harga beli (HPP) per Pcs saat transaksi terjadi
    @Column(name = "harga_beli_saat_transaksi", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaBeliSaatTransaksi = BigDecimal.ZERO;

    @Column(name = "harga_satuan", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaSatuan;

    @Column(name = "qty", nullable = false)
    private Integer qty;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
}