package com.rsmithcoding.stock_api;

import org.springframework.stereotype.Service;

@Service
public class HistoryService {

    private final HistoryRepository historyRepository;

    public HistoryService(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void record(String status, String name, double price, int quantity) {
        HistoryItem history = new HistoryItem(status, name, price, quantity);
        historyRepository.save(history);
    }
}
