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
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categories")
    private Integer id;

    @Column(name = "nama_kategori", unique = true, nullable = false, length = 100)
    private String namaKategori;

    @Override
    public String toString() {
        return namaKategori; // Agar otomatis tampil rapi di JComboBox
    }
}
