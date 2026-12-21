package com.orion.repository;

import com.orion.entity.StockInHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface StockInHistoryRepository extends JpaRepository<StockInHistory, Integer> {
    List<StockInHistory> findByTanggalWaktuBetweenOrderByTanggalWaktuDesc(LocalDateTime start, LocalDateTime end);
}