/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.entity;

import jakarta.persistence.*;
import lombok.Data;
/**
 *
 * @author Aksara
 */
@Data
@Entity
@Table(name = "store")
public class StoreSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_store;

    @Column(name = "nama_toko", nullable = false, length = 100)
    private String namaToko;

    @Column(columnDefinition = "TEXT")
    private String alamat;

    @Column(name = "no_telp", length = 20)
    private String noTelp;

    @Column(name = "catatan_nota")
    private String catatanNota;
}
