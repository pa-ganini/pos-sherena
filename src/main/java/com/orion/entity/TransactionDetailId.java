/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
/**
 *
 * @author Aksara
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class TransactionDetailId implements Serializable {

    @Column(name = "id_transaksi")
    private Integer idTransaksi;

    @Column(name = "id_product")
    private Integer idProduct;
}
