package com.rsmithcoding.stock_api;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoryRepository extends JpaRepository<HistoryItem, Long> {

    public List<HistoryItem> findByStatus(String status);
}
