/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.repository;

import com.orion.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 *
 * @author Aksara
 */
public interface ProductRepository extends JpaRepository<Product, Integer> {
    List<Product> findByNamaBarangContainingIgnoreCaseOrKodeBarangContainingIgnoreCase(String nama, String kode);
    List<Product> findByCategory(Integer idcategories);
}
