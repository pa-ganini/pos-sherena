/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.repository;

import com.orion.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
/**
 *
 * @author Aksara
 */
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    List<Transaction> findAllByOrderByTanggalWaktuDesc();
    List<Transaction> findByTanggalWaktuBetweenOrderByTanggalWaktuDesc(LocalDateTime start, LocalDateTime end);
}
