package com.orion.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.math.RoundingMode;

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

    // Harga beli per satuan terkecil (HPP per Pcs)
    @Column(name = "harga_beli", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaBeli = BigDecimal.ZERO;

    @Column(name = "harga_jual", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaJual;

    // Harga jual per satuan pack/dus/lusin (opsional, boleh null jika hanya jual eceran)
    @Column(name = "harga_jual_pack", precision = 12, scale = 2)
    private BigDecimal hargaJualPack;

    @Column(nullable = false)
    private Integer stok = 0;

    @Column(name = "stok_minimum", nullable = false)
    private Integer stokMinimum = 5;

    // Informasi satuan beli dari supplier (misal: Pack, Dus, Lusin)
    @Column(name = "satuan_beli", nullable = false, length = 30)
    private String satuanBeli = "Pcs";

    @Column(name = "isi_per_satuan_beli", nullable = false)
    private Integer isiPerSatuanBeli = 1;

    // Helper: Laba kotor per Pcs
    public BigDecimal getLabaPerPcs() {
        if (hargaJual == null || hargaBeli == null) {
            return BigDecimal.ZERO;
        }
        return hargaJual.subtract(hargaBeli);
    }

    // Helper: Persentase Margin (%)
    public BigDecimal getMarginPersen() {
        if (hargaJual == null || hargaBeli == null || hargaJual.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return hargaJual.subtract(hargaBeli)
                .divide(hargaJual, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
